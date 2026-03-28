package com.demo.bankdiscount.controller;

import com.demo.bankdiscount.common.result.Result;
import com.demo.bankdiscount.dto.ReceiveDiscountRequest;
import com.demo.bankdiscount.entity.UserDiscount;
import com.demo.bankdiscount.service.DiscountService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Validated
@RestController
@RequiredArgsConstructor
public class DiscountController {

    private final DiscountService discountService;

    @Operation(summary = "领取立减金")
    @PostMapping({"/api/coupons/receive", "/api/discounts/receive"})
    public Result<Map<String, Long>> receiveDiscount(@Valid @RequestBody ReceiveDiscountRequest request,
                                                     @RequestHeader("X-User-Id") @NotBlank(message = "X-User-Id 不能为空") String userId) {
        Long couponId = discountService.receiveDiscount(request.getEffectiveActivityId(), userId);
        Map<String, Long> data = new HashMap<>();
        data.put("couponId", couponId);
        data.put("discountId", couponId);
        return Result.success("领取成功", data);
    }

    @Operation(summary = "查询我的立减金")
    @GetMapping({"/api/coupons/my", "/api/discounts/my"})
    public Result<List<UserDiscount>> getMyDiscounts(
            @RequestHeader("X-User-Id") @NotBlank(message = "X-User-Id 不能为空") String userId) {
        return Result.success(discountService.getMyDiscounts(userId));
    }

    @Operation(summary = "查询历史优惠券")
    @GetMapping("/api/coupons/history")
    public Result<List<UserDiscount>> getHistoryDiscounts(
            @RequestHeader("X-User-Id") @NotBlank(message = "X-User-Id 不能为空") String userId,
            @RequestParam(required = false) String status) {
        return Result.success(discountService.getHistoryDiscounts(userId, status));
    }
}
