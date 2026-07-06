package com.demo.ecommerce.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
@Schema(description = "同步日志分页查询条件")
public class SyncLogQueryDTO {

    @Min(value = 1, message = "pageNo 不能小于 1")
    @Schema(description = "页码", defaultValue = "1")
    private long pageNo = 1;

    @Min(value = 1, message = "pageSize 不能小于 1")
    @Max(value = 100, message = "pageSize 不能大于 100")
    @Schema(description = "每页数量", defaultValue = "10")
    private long pageSize = 10;

    @Schema(description = "同步类型：ALL/SHOP/PRODUCT/ORDER/INVENTORY/REFUND")
    private String syncType;

    @Schema(description = "同步状态：RUNNING/SUCCESS/FAILED")
    private String status;
}
