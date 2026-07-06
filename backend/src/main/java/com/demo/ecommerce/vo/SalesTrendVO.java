package com.demo.ecommerce.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@AllArgsConstructor
public class SalesTrendVO {
    private LocalDate date;
    private BigDecimal salesAmount;
}
