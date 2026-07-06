package com.demo.ecommerce.vo;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class OrderItemVO {
    private Long id;
    private Long productId;
    private String productName;
    private Integer quantity;
    private BigDecimal salePrice;
    private BigDecimal costPrice;
    private BigDecimal totalAmount;
}
