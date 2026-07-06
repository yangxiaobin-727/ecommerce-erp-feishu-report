package com.demo.ecommerce.controller;

import com.demo.ecommerce.common.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Tag(name = "系统状态")
@RestController
@RequestMapping("/api")
public class HealthController {

    @Operation(summary = "后端健康检查")
    @GetMapping("/health")
    public ApiResponse<Map<String, String>> health() {
        return ApiResponse.success(Map.of(
                "status", "UP",
                "application", "ecommerce-erp-feishu-report"
        ));
    }
}
