package com.demo.bankdiscount.service.impl;

import com.demo.bankdiscount.common.exception.BusinessException;
import com.demo.bankdiscount.dto.AdminActivityStatsResponse;
import com.demo.bankdiscount.dto.AdminOverviewResponse;
import com.demo.bankdiscount.dto.CreateCampaignRequest;
import com.demo.bankdiscount.entity.BankDiscountCampaign;
import com.demo.bankdiscount.entity.OrderInfo;
import com.demo.bankdiscount.entity.UserDiscount;
import com.demo.bankdiscount.enums.CampaignStatus;
import com.demo.bankdiscount.mapper.CampaignMapper;
import com.demo.bankdiscount.mapper.OrderMapper;
import com.demo.bankdiscount.mapper.UserDiscountMapper;
import com.demo.bankdiscount.service.CampaignService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CampaignServiceImpl implements CampaignService {

    private final CampaignMapper campaignMapper;
    private final UserDiscountMapper userDiscountMapper;
    private final OrderMapper orderMapper;

    @Override
    public Long createCampaign(CreateCampaignRequest request) {
        if (!request.getEndTime().isAfter(request.getStartTime())) {
            throw new BusinessException("结束时间必须晚于开始时间");
        }
        if (request.getThresholdAmount().compareTo(request.getDiscountAmount()) <= 0) {
            throw new BusinessException("使用门槛必须大于优惠金额");
        }

        String status = normalizeCampaignStatus(request.getStatus(), CampaignStatus.ENABLED.name());

        LocalDateTime now = LocalDateTime.now();
        BankDiscountCampaign campaign = new BankDiscountCampaign();
        campaign.setActivityName(request.getActivityName());
        campaign.setBankName(request.getBankName());
        campaign.setDiscountAmount(request.getDiscountAmount());
        campaign.setThresholdAmount(request.getThresholdAmount());
        campaign.setTotalStock(request.getTotalStock());
        campaign.setRemainStock(request.getTotalStock());
        campaign.setPerUserLimit(request.getPerUserLimit());
        campaign.setStartTime(request.getStartTime());
        campaign.setEndTime(request.getEndTime());
        campaign.setStatus(status);
        campaign.setCreatedAt(now);
        campaign.setUpdatedAt(now);
        campaignMapper.insert(campaign);
        return campaign.getId();
    }

    @Override
    public List<BankDiscountCampaign> listAdminCampaigns(String status, String activityName) {
        return campaignMapper.selectAll(status, activityName);
    }

    @Override
    public List<BankDiscountCampaign> listActiveCampaigns(String userId) {
        LocalDateTime now = LocalDateTime.now();
        List<BankDiscountCampaign> campaigns = campaignMapper.selectAll(null, null);
        campaigns.forEach(item -> item.setReceiveStatus(resolveReceiveStatus(item, userId, now)));
        return campaigns;
    }

    @Override
    public BankDiscountCampaign getCampaign(Long id) {
        BankDiscountCampaign campaign = campaignMapper.selectById(id);
        if (campaign == null) {
            throw new BusinessException("活动不存在");
        }
        return campaign;
    }

    @Override
    public BankDiscountCampaign updateCampaignStatus(Long id, String status) {
        BankDiscountCampaign campaign = getCampaign(id);
        String normalizedStatus = normalizeCampaignStatus(status, campaign.getStatus());
        LocalDateTime now = LocalDateTime.now();
        campaignMapper.updateStatus(id, normalizedStatus, now);
        return getCampaign(id);
    }

    @Override
    public List<UserDiscount> listCampaignDiscounts(Long activityId, String userId) {
        return userDiscountMapper.selectReceiveRecords(activityId, userId);
    }

    @Override
    public List<OrderInfo> listUseRecords(Long activityId, String userId, String status) {
        return orderMapper.selectUseRecords(activityId, userId, status);
    }

    @Override
    public AdminOverviewResponse getAdminOverview() {
        List<BankDiscountCampaign> campaigns = campaignMapper.selectAll(null, null);
        List<UserDiscount> receiveRecords = userDiscountMapper.selectReceiveRecords(null, null);
        List<OrderInfo> orders = orderMapper.selectAll();
        LocalDateTime now = LocalDateTime.now();

        AdminOverviewResponse response = new AdminOverviewResponse();
        response.setTotalActivities(campaigns.size());
        response.setEnabledActivities((int) campaigns.stream().filter(item -> CampaignStatus.ENABLED.name().equals(item.getStatus())).count());
        response.setOngoingActivities((int) campaigns.stream()
                .filter(item -> CampaignStatus.ENABLED.name().equals(item.getStatus()))
                .filter(item -> !now.isBefore(item.getStartTime()) && !now.isAfter(item.getEndTime()))
                .count());
        response.setTotalStock(campaigns.stream().map(BankDiscountCampaign::getTotalStock).filter(item -> item != null).reduce(0, Integer::sum));
        response.setRemainStock(campaigns.stream().map(BankDiscountCampaign::getRemainStock).filter(item -> item != null).reduce(0, Integer::sum));
        response.setReceivedCoupons(receiveRecords.size());
        response.setPaidOrders((int) orders.stream().filter(item -> "PAID".equals(item.getStatus())).count());
        response.setRefundedOrders((int) orders.stream().filter(item -> "REFUNDED".equals(item.getStatus())).count());
        response.setTotalDiscountAmount(orders.stream()
                .filter(item -> "PAID".equals(item.getStatus()) || "REFUNDED".equals(item.getStatus()))
                .map(OrderInfo::getDiscountAmount)
                .filter(item -> item != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        response.setTotalPayAmount(orders.stream()
                .filter(item -> "PAID".equals(item.getStatus()) || "REFUNDED".equals(item.getStatus()))
                .map(OrderInfo::getPayAmount)
                .filter(item -> item != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        return response;
    }

    @Override
    public List<AdminActivityStatsResponse> listAdminActivityStats() {
        List<BankDiscountCampaign> campaigns = campaignMapper.selectAll(null, null);
        List<UserDiscount> receiveRecords = userDiscountMapper.selectReceiveRecords(null, null);
        List<OrderInfo> orders = orderMapper.selectAll();
        List<AdminActivityStatsResponse> responseList = new ArrayList<>();

        for (BankDiscountCampaign campaign : campaigns) {
            int receivedCount = (int) receiveRecords.stream()
                    .filter(item -> campaign.getId().equals(item.getActivityId()))
                    .count();
            int paidCount = (int) orders.stream()
                    .filter(item -> campaign.getId().equals(item.getActivityId()))
                    .filter(item -> "PAID".equals(item.getStatus()))
                    .count();
            int refundedCount = (int) orders.stream()
                    .filter(item -> campaign.getId().equals(item.getActivityId()))
                    .filter(item -> "REFUNDED".equals(item.getStatus()))
                    .count();

            AdminActivityStatsResponse item = new AdminActivityStatsResponse();
            item.setActivityId(campaign.getId());
            item.setActivityName(campaign.getActivityName());
            item.setBankName(campaign.getBankName());
            item.setStatus(campaign.getStatus());
            item.setStartTime(campaign.getStartTime());
            item.setEndTime(campaign.getEndTime());
            item.setTotalStock(campaign.getTotalStock());
            item.setRemainStock(campaign.getRemainStock());
            item.setReceivedCount(receivedCount);
            item.setPaidCount(paidCount);
            item.setRefundedCount(refundedCount);
            item.setReceiveRate(calculateRate(receivedCount, campaign.getTotalStock()));
            item.setUseRate(calculateRate(paidCount + refundedCount, receivedCount));
            responseList.add(item);
        }
        return responseList;
    }

    private String resolveReceiveStatus(BankDiscountCampaign campaign, String userId, LocalDateTime now) {
        if (!CampaignStatus.ENABLED.name().equals(campaign.getStatus())) {
            return "DISABLED";
        }
        if (now.isBefore(campaign.getStartTime())) {
            return "NOT_STARTED";
        }
        if (now.isAfter(campaign.getEndTime())) {
            return "ENDED";
        }
        if (campaign.getRemainStock() == null || campaign.getRemainStock() <= 0) {
            return "OUT_OF_STOCK";
        }
        if (StringUtils.hasText(userId)) {
            int receivedCount = userDiscountMapper.countByUserIdAndActivityId(userId, campaign.getId());
            if (receivedCount >= campaign.getPerUserLimit()) {
                return "OVER_LIMIT";
            }
        }
        return "CAN_RECEIVE";
    }

    private String normalizeCampaignStatus(String status, String defaultValue) {
        String normalized = StringUtils.hasText(status) ? status.trim() : defaultValue;
        if (!CampaignStatus.ENABLED.name().equals(normalized) && !CampaignStatus.DISABLED.name().equals(normalized)) {
            throw new BusinessException("活动状态非法");
        }
        return normalized;
    }

    private BigDecimal calculateRate(int numerator, Integer denominator) {
        if (denominator == null || denominator <= 0 || numerator <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return BigDecimal.valueOf(numerator)
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(denominator), 2, RoundingMode.HALF_UP);
    }
}
