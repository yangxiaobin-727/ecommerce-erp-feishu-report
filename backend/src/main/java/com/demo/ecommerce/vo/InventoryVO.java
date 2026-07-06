package com.demo.ecommerce.vo;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class InventoryVO {
    private Long id;
    private String productCode;
    private String productName;
    private String warehouseName;
    private Integer stockQty;
    private Integer lockedStockQty;
    private Integer availableStockQty;
    private Integer safeStockQty;
    private Integer recent7dSales;
    private Integer suggestedReplenishQty;
    private String warningStatus;
}
