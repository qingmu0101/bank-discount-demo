package com.demo.bankdiscount.controller;

import com.demo.bankdiscount.common.result.Result;
import com.demo.bankdiscount.dto.AdminActivityStatsResponse;
import com.demo.bankdiscount.dto.AdminOverviewResponse;
import com.demo.bankdiscount.dto.CreateCampaignRequest;
import com.demo.bankdiscount.dto.UpdateCampaignStatusRequest;
import com.demo.bankdiscount.entity.BankDiscountCampaign;
import com.demo.bankdiscount.entity.OrderInfo;
import com.demo.bankdiscount.entity.UserDiscount;
import com.demo.bankdiscount.service.CampaignService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class AdminCampaignController {

    private final CampaignService campaignService;

    @Operation(summary = "创建立减金活动")
    @PostMapping({"/api/admin/activities", "/admin/campaigns"})
    public Result<Map<String, Long>> createCampaign(@Valid @RequestBody CreateCampaignRequest request) {
        Long id = campaignService.createCampaign(request);
        Map<String, Long> data = new HashMap<>();
        data.put("id", id);
        return Result.success("活动创建成功", data);
    }

    @Operation(summary = "查询活动列表")
    @GetMapping({"/api/admin/activities", "/admin/campaigns"})
    public Result<List<BankDiscountCampaign>> listCampaigns(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String activityName) {
        return Result.success(campaignService.listAdminCampaigns(status, activityName));
    }

    @Operation(summary = "查询活动详情")
    @GetMapping({"/api/admin/activities/{id}", "/admin/campaigns/{id}"})
    public Result<BankDiscountCampaign> getCampaign(@PathVariable Long id) {
        return Result.success(campaignService.getCampaign(id));
    }

    @Operation(summary = "启用或停用活动")
    @PostMapping("/api/admin/activities/{id}/status")
    public Result<BankDiscountCampaign> updateCampaignStatus(@PathVariable Long id,
                                                             @Valid @RequestBody UpdateCampaignStatusRequest request) {
        return Result.success("活动状态更新成功", campaignService.updateCampaignStatus(id, request.getStatus()));
    }

    @Operation(summary = "查询领取记录")
    @GetMapping("/api/admin/coupons/receives")
    public Result<List<UserDiscount>> listReceiveRecords(
            @RequestParam(required = false) Long activityId,
            @RequestParam(required = false) String userId) {
        return Result.success(campaignService.listCampaignDiscounts(activityId, userId));
    }

    @Operation(summary = "兼容旧版活动领取记录查询")
    @GetMapping("/admin/campaigns/{id}/discounts")
    public Result<List<UserDiscount>> listCampaignDiscounts(@PathVariable Long id) {
        return Result.success(campaignService.listCampaignDiscounts(id, null));
    }

    @Operation(summary = "查询使用记录")
    @GetMapping("/api/admin/orders/uses")
    public Result<List<OrderInfo>> listUseRecords(
            @RequestParam(required = false) Long activityId,
            @RequestParam(required = false) String userId,
            @RequestParam(required = false) String status) {
        return Result.success(campaignService.listUseRecords(activityId, userId, status));
    }

    @Operation(summary = "运营总览统计")
    @GetMapping("/api/admin/stats/overview")
    public Result<AdminOverviewResponse> getOverview() {
        return Result.success(campaignService.getAdminOverview());
    }

    @Operation(summary = "活动效果统计列表")
    @GetMapping("/api/admin/stats/activities")
    public Result<List<AdminActivityStatsResponse>> listActivityStats() {
        return Result.success(campaignService.listAdminActivityStats());
    }
}
