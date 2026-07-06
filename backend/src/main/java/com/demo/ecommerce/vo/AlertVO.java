package com.demo.ecommerce.vo;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class AlertVO {
    private Long id;
    private Long bizId;
    private String alertType;
    private String alertLevel;
    private String alertTitle;
    private String alertContent;
    private String status;
    private LocalDateTime createdAt;
}
