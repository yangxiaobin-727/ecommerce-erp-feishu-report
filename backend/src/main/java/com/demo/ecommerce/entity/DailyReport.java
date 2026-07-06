package com.demo.ecommerce.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("daily_report")
public class DailyReport {
    @TableId(type = IdType.AUTO)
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
