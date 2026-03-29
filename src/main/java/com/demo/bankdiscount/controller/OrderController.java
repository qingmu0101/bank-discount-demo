package com.demo.bankdiscount.controller;

import com.demo.bankdiscount.common.result.Result;
import com.demo.bankdiscount.dto.PayOrderRequest;
import com.demo.bankdiscount.dto.RefundOrderRequest;
import com.demo.bankdiscount.dto.SubmitOrderRequest;
import com.demo.bankdiscount.entity.OrderInfo;
import com.demo.bankdiscount.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Validated
@RestController
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @Operation(summary = "创建订单")
    @PostMapping("/api/orders")
    public Result<OrderInfo> submitOrder(@Valid @RequestBody SubmitOrderRequest request,
                                         @RequestHeader("X-User-Id") @NotBlank(message = "X-User-Id 不能为空") String userId) {
        return Result.success("下单成功", orderService.submitOrder(request, userId));
    }

    @Operation(summary = "模拟支付成功")
    @PostMapping("/api/orders/{orderNo}/pay")
    public Result<OrderInfo> payOrder(@PathVariable String orderNo,
                                      @RequestBody(required = false) PayOrderRequest request,
                                      @RequestHeader("X-User-Id") @NotBlank(message = "X-User-Id 不能为空") String userId) {
        return Result.success("支付成功", orderService.payOrder(orderNo, request == null ? new PayOrderRequest() : request, userId));
    }

    @Operation(summary = "兼容旧版取消订单")
    @PostMapping("/api/orders/{orderNo}/cancel")
    public Result<OrderInfo> cancelOrder(@PathVariable String orderNo,
                                         @RequestHeader("X-User-Id") @NotBlank(message = "X-User-Id 不能为空") String userId) {
        return Result.success("取消成功", orderService.cancelOrder(orderNo, userId));
    }

    @Operation(summary = "模拟退款成功")
    @PostMapping("/api/orders/{orderNo}/refund")
    public Result<OrderInfo> refundOrder(@PathVariable String orderNo,
                                         @RequestBody(required = false) RefundOrderRequest request,
                                         @RequestHeader("X-User-Id") @NotBlank(message = "X-User-Id 不能为空") String userId) {
        return Result.success("退款成功", orderService.refundOrder(orderNo, request == null ? new RefundOrderRequest() : request, userId));
    }

    @Operation(summary = "查询订单详情")
    @GetMapping("/api/orders/{orderNo}")
    public Result<OrderInfo> getOrder(@PathVariable String orderNo,
                                      @RequestHeader("X-User-Id") @NotBlank(message = "X-User-Id 不能为空") String userId) {
        return Result.success(orderService.getOrder(orderNo, userId));
    }

    @Operation(summary = "兼容旧版订单列表查询")
    @GetMapping("/admin/orders")
    public Result<List<OrderInfo>> listOrders() {
        return Result.success(orderService.listOrders());
    }
}