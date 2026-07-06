package com.demo.ecommerce.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Data
@Schema(description = "订单分页查询条件")
public class OrderQueryDTO {
    @Min(1)
    private long pageNo = 1;
    @Min(1)
    @Max(100)
    private long pageSize = 10;
    private Long shopId;
    private String platform;
    private String orderStatus;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startDate;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate endDate;
    private String orderNo;
}
