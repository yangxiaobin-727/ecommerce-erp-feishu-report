package com.demo.ecommerce.vo;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class NotifyRecordVO {
    private Long id;
    private String notifyType;
    private String channel;
    private String title;
    private String content;
    private String status;
    private String failReason;
    private LocalDateTime sentAt;
    private LocalDateTime createdAt;
}
