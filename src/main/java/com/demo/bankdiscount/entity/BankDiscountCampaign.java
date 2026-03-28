package com.demo.bankdiscount.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class BankDiscountCampaign {

    private Long id;
    private String activityName;
    private String bankName;
    private BigDecimal discountAmount;
    private BigDecimal thresholdAmount;
    private Integer totalStock;
    private Integer remainStock;
    private Integer perUserLimit;
    private String receiveStatus;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public String getName() {
        return activityName;
    }

    public BigDecimal getAmount() {
        return discountAmount;
    }

    public Integer getStock() {
        return remainStock;
    }

    public LocalDateTime getCreateTime() {
        return createdAt;
    }

    public LocalDateTime getUpdateTime() {
        return updatedAt;
    }
}
