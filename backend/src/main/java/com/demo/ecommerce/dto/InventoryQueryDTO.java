package com.demo.ecommerce.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
@Schema(description = "库存分页查询条件")
public class InventoryQueryDTO {
    @Min(1)
    private long pageNo = 1;
    @Min(1)
    @Max(100)
    private long pageSize = 10;
    private String productName;
    private String warehouseName;
    private String warningStatus;
}
