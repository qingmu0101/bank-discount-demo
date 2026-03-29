package com.demo.bankdiscount.dto;

import lombok.Data;
import org.springframework.util.StringUtils;

@Data
public class PayOrderRequest {

    private Long couponId;

    private Long discountId;

    private String payBankName;

    public Long getEffectiveCouponId() {
        return couponId != null ? couponId : discountId;
    }

    public String getNormalizedPayBankName() {
        return StringUtils.hasText(payBankName) ? payBankName.trim() : null;
    }
}