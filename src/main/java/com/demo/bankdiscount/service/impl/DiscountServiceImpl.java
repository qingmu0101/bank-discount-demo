package com.demo.bankdiscount.service.impl;

import com.demo.bankdiscount.common.exception.BusinessException;
import com.demo.bankdiscount.entity.BankDiscountCampaign;
import com.demo.bankdiscount.entity.UserDiscount;
import com.demo.bankdiscount.enums.CampaignStatus;
import com.demo.bankdiscount.enums.DiscountStatus;
import com.demo.bankdiscount.mapper.CampaignMapper;
import com.demo.bankdiscount.mapper.UserDiscountMapper;
import com.demo.bankdiscount.service.DiscountService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DiscountServiceImpl implements DiscountService {

    private final CampaignMapper campaignMapper;
    private final UserDiscountMapper userDiscountMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long receiveDiscount(Long activityId, String userId) {
        BankDiscountCampaign campaign = campaignMapper.selectById(activityId);
        if (campaign == null) {
            throw new BusinessException("活动不存在");
        }
        if (!CampaignStatus.ENABLED.name().equals(campaign.getStatus())) {
            throw new BusinessException("活动未启用");
        }

        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(campaign.getStartTime()) || now.isAfter(campaign.getEndTime())) {
            throw new BusinessException("活动不在有效期内");
        }

        int receivedCount = userDiscountMapper.countByUserIdAndActivityId(userId, activityId);
        if (receivedCount >= campaign.getPerUserLimit()) {
            throw new BusinessException("超过每人限领次数");
        }

        int updatedRows = campaignMapper.deductStock(activityId, now);
        if (updatedRows == 0) {
            throw new BusinessException("库存不足");
        }

        UserDiscount userDiscount = new UserDiscount();
        userDiscount.setUserId(userId);
        userDiscount.setActivityId(activityId);
        userDiscount.setStatus(DiscountStatus.UNUSED.name());
        userDiscount.setReceivedAt(now);
        userDiscount.setExpireTime(campaign.getEndTime());
        userDiscount.setCreatedAt(now);
        userDiscount.setUpdatedAt(now);
        userDiscountMapper.insert(userDiscount);
        return userDiscount.getCouponId();
    }

    @Override
    public List<UserDiscount> getMyDiscounts(String userId) {
        LocalDateTime now = LocalDateTime.now();
        userDiscountMapper.expireCoupons(userId, now, now);
        return userDiscountMapper.selectMyCoupons(userId);
    }

    @Override
    public List<UserDiscount> getHistoryDiscounts(String userId, String status) {
        LocalDateTime now = LocalDateTime.now();
        userDiscountMapper.expireCoupons(userId, now, now);
        return userDiscountMapper.selectHistoryCoupons(userId, status);
    }
}
