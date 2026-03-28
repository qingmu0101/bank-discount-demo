package com.demo.bankdiscount.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class RefundOrderRequest {

    private BigDecimal refundAmount;
}
