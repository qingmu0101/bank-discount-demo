package com.demo.bankdiscount.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class SubmitOrderRequest {

    private Long couponId;

    private Long discountId;

    @NotNull(message = "订单金额不能为空")
    @DecimalMin(value = "0.01", message = "订单金额必须大于 0")
    private BigDecimal originAmount;

    private String payBankName;

    public Long getEffectiveCouponId() {
        return couponId != null ? couponId : discountId;
    }
}
