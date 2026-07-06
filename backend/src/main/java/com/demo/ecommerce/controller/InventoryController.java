package com.demo.ecommerce.controller;

import com.demo.ecommerce.common.ApiResponse;
import com.demo.ecommerce.common.PageResult;
import com.demo.ecommerce.dto.InventoryQueryDTO;
import com.demo.ecommerce.service.InventoryService;
import com.demo.ecommerce.vo.InventoryVO;
import com.demo.ecommerce.vo.LowStockVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "库存管理")
@RestController
@RequestMapping("/api/inventories")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @Operation(summary = "分页查询库存")
    @GetMapping
    public ApiResponse<PageResult<InventoryVO>> queryInventories(@Valid @ModelAttribute InventoryQueryDTO query) {
        return ApiResponse.success(inventoryService.queryInventories(query));
    }

    @Operation(summary = "查询全部低库存商品")
    @GetMapping("/low-stock")
    public ApiResponse<List<LowStockVO>> lowStock() {
        return ApiResponse.success(inventoryService.getLowStockInventories());
    }

    @Operation(summary = "重新计算库存状态")
    @PostMapping("/recalculate")
    public ApiResponse<Integer> recalculate() {
        return ApiResponse.success(inventoryService.recalculateInventory());
    }
}
