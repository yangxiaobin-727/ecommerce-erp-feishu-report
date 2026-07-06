package com.demo.ecommerce.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.demo.ecommerce.common.PageResult;
import com.demo.ecommerce.dto.SyncLogQueryDTO;
import com.demo.ecommerce.entity.Inventory;
import com.demo.ecommerce.entity.OrderItem;
import com.demo.ecommerce.entity.OrderMain;
import com.demo.ecommerce.entity.Product;
import com.demo.ecommerce.entity.RefundOrder;
import com.demo.ecommerce.entity.Shop;
import com.demo.ecommerce.entity.SyncLog;
import com.demo.ecommerce.mock.MockDataFactory;
import com.demo.ecommerce.service.InventoryService;
import com.demo.ecommerce.service.MockErpSyncService;
import com.demo.ecommerce.service.OrderItemService;
import com.demo.ecommerce.service.OrderMainService;
import com.demo.ecommerce.service.ProductService;
import com.demo.ecommerce.service.RefundOrderService;
import com.demo.ecommerce.service.ShopService;
import com.demo.ecommerce.service.SyncLogService;
import com.demo.ecommerce.vo.SyncLogVO;
import com.demo.ecommerce.vo.SyncResultVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class MockErpSyncServiceImpl implements MockErpSyncService {

    private static final int SHOP_COUNT = 5;
    private static final int PRODUCT_COUNT = 50;
    private static final int ORDER_COUNT = 300;
    private static final int INVENTORY_COUNT = 50;
    private static final int REFUND_COUNT = 20;
    private static final int TOTAL_COUNT = SHOP_COUNT + PRODUCT_COUNT + ORDER_COUNT + INVENTORY_COUNT + REFUND_COUNT;
    private static final DateTimeFormatter BATCH_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");

    private final MockDataFactory mockDataFactory;
    private final ShopService shopService;
    private final ProductService productService;
    private final InventoryService inventoryService;
    private final OrderMainService orderMainService;
    private final OrderItemService orderItemService;
    private final RefundOrderService refundOrderService;
    private final SyncLogService syncLogService;
    private final TransactionTemplate transactionTemplate;

    @Override
    public synchronized SyncResultVO syncAll() {
        String batchNo = "B" + LocalDateTime.now().format(BATCH_FORMATTER);
        SyncLog syncLog = createRunningLog(batchNo);
        syncLogService.save(syncLog);

        try {
            SyncStats stats = transactionTemplate.execute(status -> synchronizeMockData(batchNo));
            if (stats == null) {
                throw new IllegalStateException("模拟数据事务未返回执行结果");
            }
            finishLog(syncLog, "SUCCESS", stats.totalCount(), stats.successCount(), 0, null);
            return buildResult(syncLog);
        } catch (Exception exception) {
            log.error("Mock ERP synchronization failed, batchNo={}", batchNo, exception);
            finishLog(syncLog, "FAILED", TOTAL_COUNT, 0, TOTAL_COUNT, safeMessage(exception));
            return buildResult(syncLog);
        }
    }

    @Override
    public PageResult<SyncLogVO> queryLogs(SyncLogQueryDTO query) {
        LambdaQueryWrapper<SyncLog> wrapper = new LambdaQueryWrapper<SyncLog>()
                .eq(StrUtil.isNotBlank(query.getSyncType()), SyncLog::getSyncType, query.getSyncType())
                .eq(StrUtil.isNotBlank(query.getStatus()), SyncLog::getStatus, query.getStatus())
                .orderByDesc(SyncLog::getCreatedAt, SyncLog::getId);
        Page<SyncLog> page = syncLogService.page(new Page<>(query.getPageNo(), query.getPageSize()), wrapper);
        List<SyncLogVO> records = page.getRecords().stream().map(this::toSyncLogVO).toList();
        return new PageResult<>(records, page.getTotal(), page.getCurrent(), page.getSize());
    }

    private SyncStats synchronizeMockData(String batchNo) {
        List<Shop> shops = upsertShops(mockDataFactory.createShops());
        List<Product> products = upsertProducts(mockDataFactory.createProducts());
        upsertInventories(products);
        List<OrderMain> newOrders = saveOrders(shops, products, batchNo);
        saveRefunds(newOrders, batchNo);
        return new SyncStats(TOTAL_COUNT, TOTAL_COUNT);
    }

    private List<Shop> upsertShops(List<Shop> incoming) {
        Map<String, Shop> existing = shopService.list().stream()
                .collect(Collectors.toMap(Shop::getShopCode, Function.identity(), (left, right) -> left));
        for (Shop shop : incoming) {
            Shop stored = existing.get(shop.getShopCode());
            if (stored == null) {
                shopService.save(shop);
            } else {
                shop.setId(stored.getId());
                shopService.updateById(shop);
            }
        }
        return incoming;
    }

    private List<Product> upsertProducts(List<Product> incoming) {
        Map<String, Product> existing = productService.list().stream()
                .collect(Collectors.toMap(Product::getProductCode, Function.identity(), (left, right) -> left));
        for (Product product : incoming) {
            Product stored = existing.get(product.getProductCode());
            if (stored == null) {
                productService.save(product);
            } else {
                product.setId(stored.getId());
                productService.updateById(product);
            }
        }
        return incoming;
    }

    private void upsertInventories(List<Product> products) {
        Map<String, Inventory> existing = inventoryService.list().stream()
                .collect(Collectors.toMap(this::inventoryKey, Function.identity(), (left, right) -> left));
        for (int index = 0; index < products.size(); index++) {
            Inventory inventory = mockDataFactory.createInventory(products.get(index), index);
            Inventory stored = existing.get(inventoryKey(inventory));
            if (stored == null) {
                inventoryService.save(inventory);
            } else {
                inventory.setId(stored.getId());
                inventoryService.updateById(inventory);
            }
        }
    }

    private List<OrderMain> saveOrders(List<Shop> shops, List<Product> products, String batchNo) {
        List<OrderMain> generated = new ArrayList<>(ORDER_COUNT);
        for (int sequence = 1; sequence <= ORDER_COUNT; sequence++) {
            generated.add(mockDataFactory.createOrder(shops.get((sequence - 1) % shops.size()), batchNo, sequence));
        }

        Set<String> orderNos = generated.stream().map(OrderMain::getOrderNo).collect(Collectors.toSet());
        Set<String> existingOrderNos = orderMainService.list(
                        new LambdaQueryWrapper<OrderMain>().in(OrderMain::getOrderNo, orderNos))
                .stream().map(OrderMain::getOrderNo).collect(Collectors.toCollection(HashSet::new));
        List<OrderMain> newOrders = generated.stream()
                .filter(order -> !existingOrderNos.contains(order.getOrderNo()))
                .toList();

        if (!newOrders.isEmpty()) {
            orderMainService.saveBatch(newOrders, 100);
            List<OrderItem> items = new ArrayList<>(newOrders.size() * 2);
            for (OrderMain order : newOrders) {
                items.addAll(mockDataFactory.createOrderItems(order, products));
            }
            orderItemService.saveBatch(items, 200);
        }
        return newOrders;
    }

    private void saveRefunds(List<OrderMain> orders, String batchNo) {
        if (orders.size() < REFUND_COUNT) {
            return;
        }
        List<OrderMain> refundCandidates = orders.stream()
                .sorted(Comparator.comparing(OrderMain::getPayAmount).reversed())
                .limit(REFUND_COUNT)
                .toList();
        List<RefundOrder> refunds = new ArrayList<>(REFUND_COUNT);
        for (int index = 0; index < refundCandidates.size(); index++) {
            refunds.add(mockDataFactory.createRefund(refundCandidates.get(index), batchNo, index + 1));
        }
        refundOrderService.saveBatch(refunds, 100);
    }

    private SyncLog createRunningLog(String batchNo) {
        SyncLog syncLog = new SyncLog();
        syncLog.setBatchNo(batchNo);
        syncLog.setSyncType("ALL");
        syncLog.setStatus("RUNNING");
        syncLog.setTotalCount(TOTAL_COUNT);
        syncLog.setSuccessCount(0);
        syncLog.setFailedCount(0);
        syncLog.setStartTime(LocalDateTime.now());
        return syncLog;
    }

    private void finishLog(SyncLog syncLog, String status, int totalCount, int successCount,
                           int failedCount, String errorMessage) {
        syncLog.setStatus(status);
        syncLog.setTotalCount(totalCount);
        syncLog.setSuccessCount(successCount);
        syncLog.setFailedCount(failedCount);
        syncLog.setErrorMessage(errorMessage);
        syncLog.setEndTime(LocalDateTime.now());
        syncLogService.updateById(syncLog);
    }

    private SyncResultVO buildResult(SyncLog syncLog) {
        return SyncResultVO.builder()
                .batchNo(syncLog.getBatchNo())
                .syncType(syncLog.getSyncType())
                .status(syncLog.getStatus())
                .totalCount(syncLog.getTotalCount())
                .successCount(syncLog.getSuccessCount())
                .failedCount(syncLog.getFailedCount())
                .errorMessage(syncLog.getErrorMessage())
                .build();
    }

    private SyncLogVO toSyncLogVO(SyncLog log) {
        return SyncLogVO.builder()
                .batchNo(log.getBatchNo())
                .syncType(log.getSyncType())
                .status(log.getStatus())
                .totalCount(log.getTotalCount())
                .successCount(log.getSuccessCount())
                .failedCount(log.getFailedCount())
                .errorMessage(log.getErrorMessage())
                .startTime(log.getStartTime())
                .endTime(log.getEndTime())
                .createdAt(log.getCreatedAt())
                .build();
    }

    private String inventoryKey(Inventory inventory) {
        return inventory.getProductId() + "#" + inventory.getWarehouseName();
    }

    private String safeMessage(Exception exception) {
        String message = StrUtil.blankToDefault(exception.getMessage(), exception.getClass().getSimpleName());
        return StrUtil.sub(message, 0, Math.min(message.length(), 2000));
    }

    private record SyncStats(int totalCount, int successCount) {
    }
}
