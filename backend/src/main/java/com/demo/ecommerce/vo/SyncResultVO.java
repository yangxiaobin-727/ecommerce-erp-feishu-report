package com.demo.ecommerce.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "模拟 ERP 同步结果")
public class SyncResultVO {
    private String batchNo;
    private String syncType;
    private String status;
    private int totalCount;
    private int successCount;
    private int failedCount;
    private String errorMessage;
}
