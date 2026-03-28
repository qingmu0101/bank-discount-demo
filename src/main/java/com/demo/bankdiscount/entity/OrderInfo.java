package com.demo.bankdiscount.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class OrderInfo {

    private String orderNo;
    private String userId;
    private BigDecimal originAmount;
    private Long couponId;
    private String payBankName;
    private BigDecimal discountAmount;
    private BigDecimal payAmount;
    private String status;
    private LocalDateTime payTime;
    private LocalDateTime refundTime;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Long activityId;
    private String activityName;
    private String bankName;

    public Long getDiscountId() {
        return couponId;
    }

    public BigDecimal getRefundAmount() {
        return refundTime == null ? BigDecimal.ZERO : payAmount;
    }

    public LocalDateTime getCreateTime() {
        return createdAt;
    }

    public LocalDateTime getUpdateTime() {
        return updatedAt;
    }
}
