package com.demo.bankdiscount.controller;

import com.demo.bankdiscount.common.result.Result;
import com.demo.bankdiscount.entity.BankDiscountCampaign;
import com.demo.bankdiscount.service.CampaignService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class CampaignController {

    private final CampaignService campaignService;

    @Operation(summary = "查询可领取活动列表")
    @GetMapping({"/api/activities/available", "/api/campaigns"})
    public Result<List<BankDiscountCampaign>> listCampaigns(@RequestHeader(value = "X-User-Id", required = false) String userId) {
        return Result.success(campaignService.listActiveCampaigns(userId));
    }

    @Operation(summary = "查询活动详情")
    @GetMapping({"/api/activities/{id}", "/api/campaigns/{id}"})
    public Result<BankDiscountCampaign> getCampaign(@PathVariable Long id) {
        return Result.success(campaignService.getCampaign(id));
    }
}
