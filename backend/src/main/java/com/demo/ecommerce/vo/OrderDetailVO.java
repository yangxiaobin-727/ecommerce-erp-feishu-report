package com.demo.ecommerce.vo;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class OrderDetailVO {
    private OrderVO order;
    private List<OrderItemVO> items;
}
