package com.demo.ecommerce.vo;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PushResultVO {
    private Long notifyRecordId;
    private String status;
    private String failReason;
}
