package com.demo.ecommerce.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.demo.ecommerce.common.BizException;
import com.demo.ecommerce.common.ErrorCode;
import com.demo.ecommerce.common.PageResult;
import com.demo.ecommerce.dto.ReportQueryDTO;
import com.demo.ecommerce.entity.AlertRecord;
import com.demo.ecommerce.entity.DailyReport;
import com.demo.ecommerce.entity.Inventory;
import com.demo.ecommerce.entity.OrderMain;
import com.demo.ecommerce.entity.RefundOrder;
import com.demo.ecommerce.service.AlertRecordService;
import com.demo.ecommerce.service.DailyReportService;
import com.demo.ecommerce.service.InventoryService;
import com.demo.ecommerce.service.OrderMainService;
import com.demo.ecommerce.service.RefundOrderService;
import com.demo.ecommerce.service.ReportService;
import com.demo.ecommerce.vo.DailyReportVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final DailyReportService dailyReportService;
    private final OrderMainService orderMainService;
    private final RefundOrderService refundOrderService;
    private final InventoryService inventoryService;
    private final AlertRecordService alertRecordService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DailyReportVO generateReport(LocalDate date) {
        List<OrderMain> orders = orderMainService.list(new LambdaQueryWrapper<OrderMain>()
                .ge(OrderMain::getPayTime, date.atStartOfDay())
                .lt(OrderMain::getPayTime, date.plusDays(1).atStartOfDay()));
        BigDecimal salesAmount = orders.stream().map(OrderMain::getPayAmount).filter(value -> value != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal refundAmount = refundOrderService.list(new LambdaQueryWrapper<RefundOrder>()
                        .ge(RefundOrder::getRefundTime, date.atStartOfDay())
                        .lt(RefundOrder::getRefundTime, date.plusDays(1).atStartOfDay()))
                .stream().map(RefundOrder::getRefundAmount).filter(value -> value != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        long lowStockCount = inventoryService.count(new LambdaQueryWrapper<Inventory>()
                .eq(Inventory::getWarningStatus, "LOW_STOCK"));
        long alertCount = alertRecordService.count(new LambdaQueryWrapper<AlertRecord>()
                .ge(AlertRecord::getCreatedAt, date.atStartOfDay())
                .lt(AlertRecord::getCreatedAt, date.plusDays(1).atStartOfDay()));
        BigDecimal refundRate = salesAmount.compareTo(BigDecimal.ZERO) == 0 ? BigDecimal.ZERO
                : refundAmount.multiply(BigDecimal.valueOf(100)).divide(salesAmount, 2, RoundingMode.HALF_UP);

        DailyReport report = dailyReportService.getOne(new LambdaQueryWrapper<DailyReport>()
                .eq(DailyReport::getReportDate, date));
        boolean existing = report != null;
        if (!existing) {
            report = new DailyReport();
            report.setReportDate(date);
            report.setFeishuPushed(0);
        }
        report.setTotalSalesAmount(salesAmount);
        report.setTotalOrderCount(orders.size());
        report.setRefundAmount(refundAmount);
        report.setLowStockCount((int) lowStockCount);
        report.setAbnormalAlertCount((int) alertCount);
        report.setReportSummary(buildSummary(date, salesAmount, orders.size(), refundAmount, refundRate,
                lowStockCount, alertCount));
        report.setBusinessSuggestion(buildSuggestion(refundRate, lowStockCount, alertCount));
        if (existing) {
            dailyReportService.updateById(report);
        } else {
            dailyReportService.save(report);
        }
        return toVO(report);
    }

    @Override
    public PageResult<DailyReportVO> queryReports(ReportQueryDTO query) {
        Page<DailyReport> page = dailyReportService.page(new Page<>(query.getPageNo(), query.getPageSize()),
                new LambdaQueryWrapper<DailyReport>().orderByDesc(DailyReport::getReportDate, DailyReport::getId));
        List<DailyReportVO> records = page.getRecords().stream().map(this::toVO).toList();
        return new PageResult<>(records, page.getTotal(), page.getCurrent(), page.getSize());
    }

    @Override
    public DailyReportVO getReport(Long id) {
        DailyReport report = dailyReportService.getById(id);
        if (report == null) {
            throw new BizException(ErrorCode.REPORT_REQUIRED);
        }
        return toVO(report);
    }

    private String buildSummary(LocalDate date, BigDecimal salesAmount, int orderCount, BigDecimal refundAmount,
                                BigDecimal refundRate, long lowStockCount, long alertCount) {
        return "%s经营日报：当日实现销售额¥%s，完成订单%d单；退款金额¥%s，退款率%s%%；当前低库存商品%d个，新增或更新经营预警%d条。"
                .formatted(date, salesAmount, orderCount, refundAmount, refundRate, lowStockCount, alertCount);
    }

    private String buildSuggestion(BigDecimal refundRate, long lowStockCount, long alertCount) {
        StringBuilder suggestion = new StringBuilder();
        if (refundRate.compareTo(BigDecimal.TEN) > 0) {
            suggestion.append("退款率超过10%，建议复盘高退款商品、售后原因及商品描述准确性；");
        }
        if (lowStockCount > 0) {
            suggestion.append("存在低库存商品，建议按近7日销量优先安排补货并关注断货风险；");
        }
        if (alertCount > 0) {
            suggestion.append("请及时处理预警中心的高风险和待处理事项；");
        }
        if (suggestion.isEmpty()) {
            suggestion.append("今日经营指标整体平稳，建议持续关注销售趋势、退款率和库存周转。");
        }
        return suggestion.toString();
    }

    private DailyReportVO toVO(DailyReport report) {
        return DailyReportVO.builder()
                .id(report.getId())
                .reportDate(report.getReportDate())
                .totalSalesAmount(report.getTotalSalesAmount())
                .totalOrderCount(report.getTotalOrderCount())
                .refundAmount(report.getRefundAmount())
                .lowStockCount(report.getLowStockCount())
                .abnormalAlertCount(report.getAbnormalAlertCount())
                .reportSummary(report.getReportSummary())
                .businessSuggestion(report.getBusinessSuggestion())
                .feishuPushed(report.getFeishuPushed())
                .createdAt(report.getCreatedAt())
                .updatedAt(report.getUpdatedAt())
                .build();
    }
}
