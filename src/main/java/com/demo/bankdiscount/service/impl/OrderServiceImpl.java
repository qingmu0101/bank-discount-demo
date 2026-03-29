package com.demo.bankdiscount.service.impl;

import com.demo.bankdiscount.common.exception.BusinessException;
import com.demo.bankdiscount.dto.RefundOrderRequest;
import com.demo.bankdiscount.dto.SubmitOrderRequest;
import com.demo.bankdiscount.entity.OrderInfo;
import com.demo.bankdiscount.entity.UserDiscount;
import com.demo.bankdiscount.enums.DiscountStatus;
import com.demo.bankdiscount.enums.OrderStatus;
import com.demo.bankdiscount.mapper.OrderMapper;
import com.demo.bankdiscount.mapper.UserDiscountMapper;
import com.demo.bankdiscount.service.OrderService;
import com.demo.bankdiscount.util.OrderNoGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final UserDiscountMapper userDiscountMapper;
    private final OrderMapper orderMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderInfo submitOrder(SubmitOrderRequest request, String userId) {
        LocalDateTime now = LocalDateTime.now();
        userDiscountMapper.expireCoupons(userId, now, now);

        Long couponId = request.getEffectiveCouponId();
        BigDecimal discountAmount = BigDecimal.ZERO;
        String payBankName = StringUtils.hasText(request.getPayBankName()) ? request.getPayBankName().trim() : null;

        if (couponId != null) {
            UserDiscount coupon = userDiscountMapper.selectDetailByCouponIdAndUserId(couponId, userId);
            if (coupon == null) {
                throw new BusinessException("Coupon does not exist");
            }
            if (!DiscountStatus.UNUSED.name().equals(coupon.getStatus())) {
                throw new BusinessException("Coupon is not available");
            }
            if (now.isAfter(coupon.getExpireTime())) {
                userDiscountMapper.updateStatus(couponId, userId, DiscountStatus.UNUSED.name(), DiscountStatus.EXPIRED.name(), now);
                throw new BusinessException("Coupon has expired");
            }
            if (request.getOriginAmount().compareTo(coupon.getThresholdAmount()) < 0) {
                throw new BusinessException("Order amount does not meet the threshold");
            }
            if (!StringUtils.hasText(payBankName)) {
                payBankName = coupon.getBankName();
            }
            if (!coupon.getBankName().equals(payBankName)) {
                throw new BusinessException("Selected bank card does not match the coupon bank");
            }
            discountAmount = coupon.getDiscountAmount();
        }

        BigDecimal payAmount = request.getOriginAmount().subtract(discountAmount);
        if (payAmount.compareTo(BigDecimal.ZERO) < 0) {
            payAmount = BigDecimal.ZERO;
        }

        OrderInfo orderInfo = new OrderInfo();
        orderInfo.setOrderNo(OrderNoGenerator.generate());
        orderInfo.setUserId(userId);
        orderInfo.setOriginAmount(request.getOriginAmount());
        orderInfo.setCouponId(couponId);
        orderInfo.setPayBankName(payBankName);
        orderInfo.setDiscountAmount(discountAmount);
        orderInfo.setPayAmount(payAmount);
        orderInfo.setStatus(OrderStatus.PENDING_PAY.name());
        orderInfo.setCreatedAt(now);
        orderInfo.setUpdatedAt(now);
        orderMapper.insert(orderInfo);
        return orderMapper.selectByOrderNo(orderInfo.getOrderNo());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderInfo payOrder(String orderNo, String userId) {
        LocalDateTime now = LocalDateTime.now();
        OrderInfo orderInfo = getOrder(orderNo, userId);
        if (OrderStatus.PAID.name().equals(orderInfo.getStatus())) {
            return orderInfo;
        }
        if (!OrderStatus.PENDING_PAY.name().equals(orderInfo.getStatus())) {
            throw new BusinessException("Order status does not allow payment");
        }

        if (orderInfo.getCouponId() != null) {
            userDiscountMapper.expireCoupons(userId, now, now);
            UserDiscount coupon = userDiscountMapper.selectDetailByCouponIdAndUserId(orderInfo.getCouponId(), userId);
            if (coupon == null) {
                throw new BusinessException("Coupon linked to order does not exist");
            }
            if (!DiscountStatus.UNUSED.name().equals(coupon.getStatus())) {
                throw new BusinessException("Coupon is not available");
            }
            if (now.isAfter(coupon.getExpireTime())) {
                userDiscountMapper.updateStatus(coupon.getCouponId(), userId, DiscountStatus.UNUSED.name(), DiscountStatus.EXPIRED.name(), now);
                throw new BusinessException("Coupon has expired");
            }
            int discountRows = userDiscountMapper.updateStatus(coupon.getCouponId(), userId, DiscountStatus.UNUSED.name(), DiscountStatus.USED.name(), now);
            if (discountRows == 0) {
                throw new BusinessException("Failed to mark coupon as used");
            }
        }

        int orderRows = orderMapper.markPaid(orderNo, userId, now, now);
        if (orderRows == 0) {
            throw new BusinessException("Failed to pay order");
        }
        return orderMapper.selectByOrderNo(orderNo);
    }
    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderInfo cancelOrder(String orderNo, String userId) {
        OrderInfo orderInfo = getOrder(orderNo, userId);
        if (!OrderStatus.PENDING_PAY.name().equals(orderInfo.getStatus())) {
            throw new BusinessException("Only pending orders can be canceled");
        }
        int rows = orderMapper.markCanceled(orderNo, userId, LocalDateTime.now());
        if (rows == 0) {
            throw new BusinessException("Failed to cancel order");
        }
        return orderMapper.selectByOrderNo(orderNo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderInfo refundOrder(String orderNo, RefundOrderRequest request, String userId) {
        LocalDateTime now = LocalDateTime.now();
        OrderInfo orderInfo = getOrder(orderNo, userId);
        if (OrderStatus.REFUNDED.name().equals(orderInfo.getStatus())) {
            throw new BusinessException("Order has already been refunded");
        }
        if (!OrderStatus.PAID.name().equals(orderInfo.getStatus())) {
            throw new BusinessException("Only paid orders can be refunded");
        }
        if (request != null && request.getRefundAmount() != null
                && request.getRefundAmount().compareTo(orderInfo.getPayAmount()) < 0) {
            throw new BusinessException("Current version only supports full refunds");
        }

        int rows = orderMapper.markRefunded(orderNo, userId, now, now);
        if (rows == 0) {
            throw new BusinessException("Failed to refund order");
        }

        if (orderInfo.getCouponId() != null) {
            UserDiscount coupon = userDiscountMapper.selectDetailByCouponIdAndUserId(orderInfo.getCouponId(), userId);
            if (coupon != null && DiscountStatus.USED.name().equals(coupon.getStatus())) {
                String targetStatus = now.isAfter(coupon.getExpireTime())
                        ? DiscountStatus.EXPIRED.name()
                        : DiscountStatus.UNUSED.name();
                int discountRows = userDiscountMapper.updateStatus(
                        coupon.getCouponId(),
                        userId,
                        DiscountStatus.USED.name(),
                        targetStatus,
                        now
                );
                if (discountRows == 0) {
                    throw new BusinessException("Failed to update coupon status after refund");
                }
            }
        }

        return orderMapper.selectByOrderNo(orderNo);
    }

    @Override
    public OrderInfo getOrder(String orderNo, String userId) {
        OrderInfo orderInfo = orderMapper.selectByOrderNo(orderNo);
        if (orderInfo == null) {
            throw new BusinessException("Order does not exist");
        }
        if (StringUtils.hasText(userId) && !userId.equals(orderInfo.getUserId())) {
            throw new BusinessException("Order does not exist");
        }
        return orderInfo;
    }

    @Override
    public List<OrderInfo> listOrders() {
        return orderMapper.selectAll();
    }
}