package com.demo.ecommerce.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("inventory")
public class Inventory {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long productId;
    private String warehouseName;
    private Integer stockQty;
    private Integer lockedStockQty;
    private Integer availableStockQty;
    private Integer safeStockQty;
    @TableField("recent_7d_sales")
    private Integer recent7dSales;
    private Integer suggestedReplenishQty;
    private String warningStatus;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
