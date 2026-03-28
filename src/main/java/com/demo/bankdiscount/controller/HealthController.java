package com.demo.bankdiscount.controller;

import com.demo.bankdiscount.common.exception.BusinessException;
import com.demo.bankdiscount.common.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.constraints.NotBlank;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@Validated
@RestController
@RequestMapping("/api")
public class HealthController {

    @Operation(summary = "成功示例")
    @GetMapping("/ping")
    public Result<Map<String, String>> ping() {
        Map<String, String> data = new HashMap<>();
        data.put("service", "bank-discount-demo");
        data.put("status", "ok");
        return Result.success(data);
    }

    @Operation(summary = "参数校验示例")
    @GetMapping("/echo")
    public Result<Map<String, String>> echo(@RequestParam @NotBlank(message = "message 不能为空") String message) {
        Map<String, String> data = new HashMap<>();
        data.put("message", message);
        return Result.success("request success", data);
    }

    @Operation(summary = "业务异常示例")
    @GetMapping("/fail")
    public Result<Void> fail() {
        throw new BusinessException("模拟业务异常");
    }
}
