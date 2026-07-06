package com.demo.ecommerce.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
@Schema(description = "首页经营概览")
public class DashboardOverviewVO {
    private BigDecimal todaySalesAmount;
    private long todayOrderCount;
    private BigDecimal todayRefundAmount;
    private long lowStockCount;
    private long alertCount;
    private BigDecimal salesGrowthRate;
    private BigDecimal orderGrowthRate;
    private BigDecimal refundRate;
}
