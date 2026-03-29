package com.demo.bankdiscount.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class AdminOverviewResponse {

    private Integer totalActivities;
    private Integer enabledActivities;
    private Integer ongoingActivities;
    private Integer totalStock;
    private Integer remainStock;
    private Integer receivedCoupons;
    private Integer paidOrders;
    private Integer refundedOrders;
    private BigDecimal totalDiscountAmount;
    private BigDecimal totalPayAmount;
}
