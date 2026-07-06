package com.demo.ecommerce.vo;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class OrderVO {
    private Long id;
    private Long shopId;
    private String orderNo;
    private String shopName;
    private String platform;
    private String buyerNick;
    private BigDecimal totalAmount;
    private BigDecimal payAmount;
    private String orderStatus;
    private String deliveryStatus;
    private LocalDateTime payTime;
    private String syncBatchNo;
}
