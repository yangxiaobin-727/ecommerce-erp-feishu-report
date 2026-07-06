package com.demo.ecommerce.vo;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
public class DailyReportVO {
    private Long id;
    private LocalDate reportDate;
    private BigDecimal totalSalesAmount;
    private Integer totalOrderCount;
    private BigDecimal refundAmount;
    private Integer lowStockCount;
    private Integer abnormalAlertCount;
    private String reportSummary;
    private String businessSuggestion;
    private Integer feishuPushed;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
