package com.demo.bankdiscount.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ReceiveDiscountRequest {

    private Long activityId;

    private Long campaignId;

    @NotNull(message = "活动 ID 不能为空")
    public Long getEffectiveActivityId() {
        return activityId != null ? activityId : campaignId;
    }
}
