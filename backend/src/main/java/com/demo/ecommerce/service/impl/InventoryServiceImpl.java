package com.demo.ecommerce.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.demo.ecommerce.common.PageResult;
import com.demo.ecommerce.dto.InventoryQueryDTO;
import com.demo.ecommerce.entity.Inventory;
import com.demo.ecommerce.entity.Product;
import com.demo.ecommerce.mapper.InventoryMapper;
import com.demo.ecommerce.service.InventoryService;
import com.demo.ecommerce.service.ProductService;
import com.demo.ecommerce.vo.InventoryVO;
import com.demo.ecommerce.vo.LowStockVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InventoryServiceImpl extends ServiceImpl<InventoryMapper, Inventory> implements InventoryService {

    private final ProductService productService;

    @Override
    public PageResult<InventoryVO> queryInventories(InventoryQueryDTO query) {
        LambdaQueryWrapper<Inventory> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(query.getProductName())) {
            List<Long> productIds = productService.list(new LambdaQueryWrapper<Product>()
                            .like(Product::getProductName, query.getProductName()))
                    .stream().map(Product::getId).toList();
            if (productIds.isEmpty()) {
                return new PageResult<>(Collections.emptyList(), 0, query.getPageNo(), query.getPageSize());
            }
            wrapper.in(Inventory::getProductId, productIds);
        }
        wrapper.like(StrUtil.isNotBlank(query.getWarehouseName()), Inventory::getWarehouseName, query.getWarehouseName())
                .eq(StrUtil.isNotBlank(query.getWarningStatus()), Inventory::getWarningStatus, query.getWarningStatus())
                .orderByAsc(Inventory::getWarningStatus)
                .orderByDesc(Inventory::getSuggestedReplenishQty, Inventory::getId);
        Page<Inventory> page = page(new Page<>(query.getPageNo(), query.getPageSize()), wrapper);
        Map<Long, Product> products = loadProducts(page.getRecords());
        List<InventoryVO> records = page.getRecords().stream()
                .map(inventory -> toInventoryVO(inventory, products.get(inventory.getProductId())))
                .toList();
        return new PageResult<>(records, page.getTotal(), page.getCurrent(), page.getSize());
    }

    @Override
    public List<LowStockVO> getLowStockInventories() {
        List<Inventory> inventories = list(new LambdaQueryWrapper<Inventory>()
                .eq(Inventory::getWarningStatus, "LOW_STOCK")
                .orderByDesc(Inventory::getSuggestedReplenishQty, Inventory::getId));
        Map<Long, Product> products = loadProducts(inventories);
        return inventories.stream().map(inventory -> {
            Product product = products.get(inventory.getProductId());
            return LowStockVO.builder()
                    .inventoryId(inventory.getId())
                    .productCode(product == null ? null : product.getProductCode())
                    .productName(product == null ? null : product.getProductName())
                    .warehouseName(inventory.getWarehouseName())
                    .availableStockQty(inventory.getAvailableStockQty())
                    .safeStockQty(inventory.getSafeStockQty())
                    .suggestedReplenishQty(inventory.getSuggestedReplenishQty())
                    .warningStatus(inventory.getWarningStatus())
                    .build();
        }).toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int recalculateInventory() {
        List<Inventory> inventories = list();
        for (Inventory inventory : inventories) {
            int stockQty = valueOrZero(inventory.getStockQty());
            int lockedStockQty = valueOrZero(inventory.getLockedStockQty());
            int recent7dSales = valueOrZero(inventory.getRecent7dSales());
            int safeStockQty = valueOrZero(inventory.getSafeStockQty());
            int availableStockQty = stockQty - lockedStockQty;
            inventory.setAvailableStockQty(availableStockQty);
            inventory.setSuggestedReplenishQty(Math.max(recent7dSales * 2 - availableStockQty, 0));
            inventory.setWarningStatus(availableStockQty <= safeStockQty ? "LOW_STOCK" : "NORMAL");
        }
        if (!inventories.isEmpty()) {
            updateBatchById(inventories, 100);
        }
        return inventories.size();
    }

    private Map<Long, Product> loadProducts(List<Inventory> inventories) {
        Set<Long> productIds = inventories.stream().map(Inventory::getProductId).collect(Collectors.toSet());
        if (productIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return productService.listByIds(productIds).stream()
                .collect(Collectors.toMap(Product::getId, Function.identity()));
    }

    private InventoryVO toInventoryVO(Inventory inventory, Product product) {
        return InventoryVO.builder()
                .id(inventory.getId())
                .productCode(product == null ? null : product.getProductCode())
                .productName(product == null ? null : product.getProductName())
                .warehouseName(inventory.getWarehouseName())
                .stockQty(inventory.getStockQty())
                .lockedStockQty(inventory.getLockedStockQty())
                .availableStockQty(inventory.getAvailableStockQty())
                .safeStockQty(inventory.getSafeStockQty())
                .recent7dSales(inventory.getRecent7dSales())
                .suggestedReplenishQty(inventory.getSuggestedReplenishQty())
                .warningStatus(inventory.getWarningStatus())
                .build();
    }

    private int valueOrZero(Integer value) {
        return value == null ? 0 : value;
    }
}
