package com.demo.ecommerce.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.demo.ecommerce.entity.AlertRecord;
import com.demo.ecommerce.entity.OrderMain;
import com.demo.ecommerce.entity.RefundOrder;
import com.demo.ecommerce.service.AlertRecordService;
import com.demo.ecommerce.service.DashboardService;
import com.demo.ecommerce.service.InventoryService;
import com.demo.ecommerce.service.OrderMainService;
import com.demo.ecommerce.service.RefundOrderService;
import com.demo.ecommerce.vo.AlertVO;
import com.demo.ecommerce.vo.DashboardOverviewVO;
import com.demo.ecommerce.vo.LowStockVO;
import com.demo.ecommerce.vo.OrderTrendVO;
import com.demo.ecommerce.vo.SalesTrendVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final OrderMainService orderMainService;
    private final RefundOrderService refundOrderService;
    private final InventoryService inventoryService;
    private final AlertRecordService alertRecordService;

    @Override
    public DashboardOverviewVO getOverview() {
        LocalDate today = LocalDate.now();
        List<OrderMain> todayOrders = ordersBetween(today, today.plusDays(1));
        List<OrderMain> yesterdayOrders = ordersBetween(today.minusDays(1), today);
        BigDecimal todaySales = sumPayAmount(todayOrders);
        BigDecimal yesterdaySales = sumPayAmount(yesterdayOrders);
        BigDecimal todayRefund = refundOrderService.list(new LambdaQueryWrapper<RefundOrder>()
                        .ge(RefundOrder::getRefundTime, today.atStartOfDay())
                        .lt(RefundOrder::getRefundTime, today.plusDays(1).atStartOfDay()))
                .stream()
                .map(RefundOrder::getRefundAmount)
                .filter(value -> value != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long lowStockCount = inventoryService.count(new LambdaQueryWrapper<com.demo.ecommerce.entity.Inventory>()
                .eq(com.demo.ecommerce.entity.Inventory::getWarningStatus, "LOW_STOCK"));
        long alertCount = alertRecordService.count(new LambdaQueryWrapper<AlertRecord>()
                .eq(AlertRecord::getStatus, "PENDING"));

        return DashboardOverviewVO.builder()
                .todaySalesAmount(todaySales)
                .todayOrderCount(todayOrders.size())
                .todayRefundAmount(todayRefund)
                .lowStockCount(lowStockCount)
                .alertCount(alertCount)
                .salesGrowthRate(growthRate(todaySales, yesterdaySales))
                .orderGrowthRate(growthRate(BigDecimal.valueOf(todayOrders.size()),
                        BigDecimal.valueOf(yesterdayOrders.size())))
                .refundRate(rate(todayRefund, todaySales))
                .build();
    }

    @Override
    public List<SalesTrendVO> getSalesTrend(int days) {
        LocalDate endDate = LocalDate.now().plusDays(1);
        LocalDate startDate = endDate.minusDays(days);
        Map<LocalDate, BigDecimal> amountByDate = ordersBetween(startDate, endDate).stream()
                .filter(order -> order.getPayTime() != null)
                .collect(Collectors.groupingBy(order -> order.getPayTime().toLocalDate(),
                        Collectors.mapping(OrderMain::getPayAmount,
                                Collectors.reducing(BigDecimal.ZERO, value -> value == null ? BigDecimal.ZERO : value,
                                        BigDecimal::add))));
        List<SalesTrendVO> result = new ArrayList<>(days);
        for (int index = 0; index < days; index++) {
            LocalDate date = startDate.plusDays(index);
            result.add(new SalesTrendVO(date, amountByDate.getOrDefault(date, BigDecimal.ZERO)));
        }
        return result;
    }

    @Override
    public List<OrderTrendVO> getOrderTrend(int days) {
        LocalDate endDate = LocalDate.now().plusDays(1);
        LocalDate startDate = endDate.minusDays(days);
        Map<LocalDate, Long> countByDate = ordersBetween(startDate, endDate).stream()
                .filter(order -> order.getPayTime() != null)
                .collect(Collectors.groupingBy(order -> order.getPayTime().toLocalDate(), Collectors.counting()));
        List<OrderTrendVO> result = new ArrayList<>(days);
        for (int index = 0; index < days; index++) {
            LocalDate date = startDate.plusDays(index);
            result.add(new OrderTrendVO(date, countByDate.getOrDefault(date, 0L)));
        }
        return result;
    }

    @Override
    public List<LowStockVO> getLowStockTop() {
        return inventoryService.getLowStockInventories().stream()
                .sorted((left, right) -> Integer.compare(right.getSuggestedReplenishQty(), left.getSuggestedReplenishQty()))
                .limit(5)
                .toList();
    }

    @Override
    public List<AlertVO> getLatestAlerts() {
        List<AlertRecord> alerts = alertRecordService.list(new LambdaQueryWrapper<AlertRecord>()
                .orderByDesc(AlertRecord::getCreatedAt, AlertRecord::getId)
                .last("LIMIT 5"));
        return alerts.stream().map(alert -> AlertVO.builder()
                .id(alert.getId())
                .bizId(alert.getBizId())
                .alertType(alert.getAlertType())
                .alertLevel(alert.getAlertLevel())
                .alertTitle(alert.getAlertTitle())
                .alertContent(alert.getAlertContent())
                .status(alert.getStatus())
                .createdAt(alert.getCreatedAt())
                .build()).toList();
    }

    private List<OrderMain> ordersBetween(LocalDate startDate, LocalDate endDate) {
        return orderMainService.list(new LambdaQueryWrapper<OrderMain>()
                .ge(OrderMain::getPayTime, startDate.atStartOfDay())
                .lt(OrderMain::getPayTime, endDate.atStartOfDay()));
    }

    private BigDecimal sumPayAmount(List<OrderMain> orders) {
        return orders.stream()
                .map(OrderMain::getPayAmount)
                .filter(value -> value != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal growthRate(BigDecimal current, BigDecimal previous) {
        if (previous == null || previous.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return current.subtract(previous)
                .multiply(BigDecimal.valueOf(100))
                .divide(previous, 2, RoundingMode.HALF_UP);
    }

    private BigDecimal rate(BigDecimal numerator, BigDecimal denominator) {
        if (denominator == null || denominator.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return numerator.multiply(BigDecimal.valueOf(100))
                .divide(denominator, 2, RoundingMode.HALF_UP);
    }
}
