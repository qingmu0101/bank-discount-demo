package com.demo.bankdiscount.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UpdateCampaignStatusRequest {

    @NotBlank(message = "活动状态不能为空")
    private String status;
}
