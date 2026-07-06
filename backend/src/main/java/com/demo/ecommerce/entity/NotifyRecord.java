package com.demo.ecommerce.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("notify_record")
public class NotifyRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String notifyType;
    private String channel;
    private String title;
    private String content;
    private String status;
    private String failReason;
    private LocalDateTime sentAt;
    private LocalDateTime createdAt;
}
