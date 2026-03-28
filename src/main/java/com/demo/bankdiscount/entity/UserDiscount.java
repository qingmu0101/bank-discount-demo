package com.demo.bankdiscount.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class UserDiscount {

    private Long couponId;
    private String userId;
    private Long activityId;
    private String activityName;
    private String bankName;
    private BigDecimal discountAmount;
    private BigDecimal thresholdAmount;
    private String status;
    private LocalDateTime receivedAt;
    private LocalDateTime expireTime;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Long getId() {
        return couponId;
    }

    public Long getCampaignId() {
        return activityId;
    }

    public BigDecimal getAmount() {
        return discountAmount;
    }

    public LocalDateTime getReceiveTime() {
        return receivedAt;
    }

    public LocalDateTime getUpdateTime() {
        return updatedAt;
    }
}
