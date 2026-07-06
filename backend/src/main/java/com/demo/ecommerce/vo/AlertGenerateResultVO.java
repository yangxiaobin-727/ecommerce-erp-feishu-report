package com.demo.ecommerce.vo;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AlertGenerateResultVO {
    private int generatedCount;
    private int skippedCount;
    private int lowStockCount;
    private boolean refundAbnormal;
    private int syncFailCount;
}
