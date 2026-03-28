package com.demo.bankdiscount.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CreateCampaignRequest {

    @NotBlank(message = "活动名称不能为空")
    private String activityName;

    @NotBlank(message = "所属银行不能为空")
    private String bankName;

    @NotNull(message = "优惠金额不能为空")
    @DecimalMin(value = "0.01", message = "优惠金额必须大于 0")
    private BigDecimal discountAmount;

    @NotNull(message = "使用门槛不能为空")
    @DecimalMin(value = "0.01", message = "使用门槛必须大于 0")
    private BigDecimal thresholdAmount;

    @NotNull(message = "总库存不能为空")
    @Min(value = 1, message = "总库存必须大于 0")
    private Integer totalStock;

    @NotNull(message = "每人限领次数不能为空")
    @Min(value = 1, message = "每人限领次数必须大于 0")
    private Integer perUserLimit;

    @NotNull(message = "开始时间不能为空")
    private LocalDateTime startTime;

    @NotNull(message = "结束时间不能为空")
    private LocalDateTime endTime;

    private String status;
}
