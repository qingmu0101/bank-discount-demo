package com.demo.bankdiscount.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class AdminActivityStatsResponse {

    private Long activityId;
    private String activityName;
    private String bankName;
    private String status;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer totalStock;
    private Integer remainStock;
    private Integer receivedCount;
    private Integer paidCount;
    private Integer refundedCount;
    private BigDecimal receiveRate;
    private BigDecimal useRate;
}
