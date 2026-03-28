package com.demo.bankdiscount.service.impl;

import com.demo.bankdiscount.common.exception.BusinessException;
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

import java.time.LocalDateTime;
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

        String status = StringUtils.hasText(request.getStatus()) ? request.getStatus().trim() : CampaignStatus.ENABLED.name();
        if (!CampaignStatus.ENABLED.name().equals(status) && !CampaignStatus.DISABLED.name().equals(status)) {
            throw new BusinessException("活动状态非法");
        }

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
        List<BankDiscountCampaign> campaigns = campaignMapper.selectAvailableList(LocalDateTime.now());
        campaigns.forEach(item -> item.setReceiveStatus("CAN_RECEIVE"));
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
    public List<UserDiscount> listCampaignDiscounts(Long activityId, String userId) {
        return userDiscountMapper.selectReceiveRecords(activityId, userId);
    }

    @Override
    public List<OrderInfo> listUseRecords(Long activityId, String userId, String status) {
        return orderMapper.selectUseRecords(activityId, userId, status);
    }
}
