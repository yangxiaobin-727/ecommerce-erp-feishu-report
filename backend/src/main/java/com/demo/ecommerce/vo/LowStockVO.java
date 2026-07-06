package com.demo.ecommerce.vo;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LowStockVO {
    private Long inventoryId;
    private String productCode;
    private String productName;
    private String warehouseName;
    private Integer availableStockQty;
    private Integer safeStockQty;
    private Integer suggestedReplenishQty;
    private String warningStatus;
}
