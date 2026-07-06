package com.demo.ecommerce.controller;

import com.demo.ecommerce.common.ApiResponse;
import com.demo.ecommerce.common.PageResult;
import com.demo.ecommerce.dto.OrderQueryDTO;
import com.demo.ecommerce.service.OrderService;
import com.demo.ecommerce.vo.OrderDetailVO;
import com.demo.ecommerce.vo.OrderVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "订单管理")
@Validated
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @Operation(summary = "分页查询订单")
    @GetMapping
    public ApiResponse<PageResult<OrderVO>> queryOrders(@Valid @ModelAttribute OrderQueryDTO query) {
        return ApiResponse.success(orderService.queryOrders(query));
    }

    @Operation(summary = "查询订单详情")
    @GetMapping("/{id}")
    public ApiResponse<OrderDetailVO> getOrderDetail(@PathVariable @Positive Long id) {
        return ApiResponse.success(orderService.getOrderDetail(id));
    }
}
