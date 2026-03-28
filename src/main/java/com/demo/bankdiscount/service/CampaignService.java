package com.demo.bankdiscount.service;

import com.demo.bankdiscount.dto.CreateCampaignRequest;
import com.demo.bankdiscount.entity.BankDiscountCampaign;
import com.demo.bankdiscount.entity.OrderInfo;
import com.demo.bankdiscount.entity.UserDiscount;

import java.util.List;

public interface CampaignService {

    Long createCampaign(CreateCampaignRequest request);

    List<BankDiscountCampaign> listAdminCampaigns(String status, String activityName);

    List<BankDiscountCampaign> listActiveCampaigns(String userId);

    BankDiscountCampaign getCampaign(Long id);

    List<UserDiscount> listCampaignDiscounts(Long activityId, String userId);

    List<OrderInfo> listUseRecords(Long activityId, String userId, String status);
}
