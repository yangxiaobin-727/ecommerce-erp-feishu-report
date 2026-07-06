package com.demo.ecommerce.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("alert_record")
public class AlertRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String alertType;
    private String alertLevel;
    private Long bizId;
    private String alertTitle;
    private String alertContent;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
