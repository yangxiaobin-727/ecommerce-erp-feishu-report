package com.demo.ecommerce.vo;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class ProductVO {
    private Long id;
    private String productCode;
    private String productName;
    private String category;
    private BigDecimal costPrice;
    private BigDecimal salePrice;
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
