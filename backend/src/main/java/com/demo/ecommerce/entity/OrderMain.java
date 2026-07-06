package com.demo.ecommerce.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("order_main")
public class OrderMain {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String orderNo;
    private Long shopId;
    private String buyerNick;
    private BigDecimal totalAmount;
    private BigDecimal payAmount;
    private String orderStatus;
    private String deliveryStatus;
    private LocalDateTime payTime;
    private String syncBatchNo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
