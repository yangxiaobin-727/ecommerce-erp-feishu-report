package com.demo.ecommerce.controller;

import com.demo.ecommerce.common.ApiResponse;
import com.demo.ecommerce.service.DashboardService;
import com.demo.ecommerce.vo.AlertVO;
import com.demo.ecommerce.vo.DashboardOverviewVO;
import com.demo.ecommerce.vo.LowStockVO;
import com.demo.ecommerce.vo.OrderTrendVO;
import com.demo.ecommerce.vo.SalesTrendVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "经营看板")
@Validated
@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @Operation(summary = "获取今日经营概览")
    @GetMapping("/overview")
    public ApiResponse<DashboardOverviewVO> overview() {
        return ApiResponse.success(dashboardService.getOverview());
    }

    @Operation(summary = "获取销售额趋势")
    @GetMapping("/sales-trend")
    public ApiResponse<List<SalesTrendVO>> salesTrend(
            @RequestParam(defaultValue = "7") @Min(1) @Max(30) int days) {
        return ApiResponse.success(dashboardService.getSalesTrend(days));
    }

    @Operation(summary = "获取订单量趋势")
    @GetMapping("/order-trend")
    public ApiResponse<List<OrderTrendVO>> orderTrend(
            @RequestParam(defaultValue = "7") @Min(1) @Max(30) int days) {
        return ApiResponse.success(dashboardService.getOrderTrend(days));
    }

    @Operation(summary = "获取低库存 Top5")
    @GetMapping("/low-stock-top")
    public ApiResponse<List<LowStockVO>> lowStockTop() {
        return ApiResponse.success(dashboardService.getLowStockTop());
    }

    @Operation(summary = "获取最新 5 条预警")
    @GetMapping("/latest-alerts")
    public ApiResponse<List<AlertVO>> latestAlerts() {
        return ApiResponse.success(dashboardService.getLatestAlerts());
    }
}
