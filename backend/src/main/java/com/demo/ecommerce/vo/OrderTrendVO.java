package com.demo.ecommerce.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;

@Data
@AllArgsConstructor
public class OrderTrendVO {
    private LocalDate date;
    private long orderCount;
}
