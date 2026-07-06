package com.demo.ecommerce.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.demo.ecommerce.common.BizException;
import com.demo.ecommerce.common.ErrorCode;
import com.demo.ecommerce.common.PageResult;
import com.demo.ecommerce.dto.AlertQueryDTO;
import com.demo.ecommerce.entity.AlertRecord;
import com.demo.ecommerce.entity.OrderMain;
import com.demo.ecommerce.entity.RefundOrder;
import com.demo.ecommerce.entity.SyncLog;
import com.demo.ecommerce.service.AlertRecordService;
import com.demo.ecommerce.service.AlertService;
import com.demo.ecommerce.service.InventoryService;
import com.demo.ecommerce.service.OrderMainService;
import com.demo.ecommerce.service.RefundOrderService;
import com.demo.ecommerce.service.SyncLogService;
import com.demo.ecommerce.vo.AlertGenerateResultVO;
import com.demo.ecommerce.vo.AlertVO;
import com.demo.ecommerce.vo.LowStockVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AlertServiceImpl implements AlertService {

    private final AlertRecordService alertRecordService;
    private final InventoryService inventoryService;
    private final OrderMainService orderMainService;
    private final RefundOrderService refundOrderService;
    private final SyncLogService syncLogService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AlertGenerateResultVO generateAlerts() {
        int generated = 0;
        int skipped = 0;
        List<LowStockVO> lowStocks = inventoryService.getLowStockInventories();
        for (LowStockVO stock : lowStocks) {
            if (pendingExists("LOW_STOCK", stock.getInventoryId())) {
                skipped++;
                continue;
            }
            AlertRecord alert = new AlertRecord();
            alert.setAlertType("LOW_STOCK");
            alert.setAlertLevel(stock.getAvailableStockQty() <= 0 ? "HIGH" : "MIDDLE");
            alert.setBizId(stock.getInventoryId());
            alert.setAlertTitle(stock.getProductName() + "库存不足");
            alert.setAlertContent("当前可售库存 " + stock.getAvailableStockQty() + "，安全库存 "
                    + stock.getSafeStockQty() + "，建议补货 " + stock.getSuggestedReplenishQty() + " 件。");
            alert.setStatus("PENDING");
            alertRecordService.save(alert);
            generated++;
        }

        LocalDate today = LocalDate.now();
        BigDecimal salesAmount = orderMainService.list(new LambdaQueryWrapper<OrderMain>()
                        .ge(OrderMain::getPayTime, today.atStartOfDay())
                        .lt(OrderMain::getPayTime, today.plusDays(1).atStartOfDay()))
                .stream().map(OrderMain::getPayAmount).filter(value -> value != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal refundAmount = refundOrderService.list(new LambdaQueryWrapper<RefundOrder>()
                        .ge(RefundOrder::getRefundTime, today.atStartOfDay())
                        .lt(RefundOrder::getRefundTime, today.plusDays(1).atStartOfDay()))
                .stream().map(RefundOrder::getRefundAmount).filter(value -> value != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal refundRate = salesAmount.compareTo(BigDecimal.ZERO) == 0 ? BigDecimal.ZERO
                : refundAmount.multiply(BigDecimal.valueOf(100)).divide(salesAmount, 2, RoundingMode.HALF_UP);
        boolean refundAbnormal = refundRate.compareTo(BigDecimal.TEN) > 0;
        long dateBizId = Long.parseLong(today.format(DateTimeFormatter.BASIC_ISO_DATE));
        if (refundAbnormal) {
            if (pendingExists("REFUND_ABNORMAL", dateBizId)) {
                skipped++;
            } else {
                AlertRecord alert = new AlertRecord();
                alert.setAlertType("REFUND_ABNORMAL");
                alert.setAlertLevel(refundRate.compareTo(BigDecimal.valueOf(20)) > 0 ? "HIGH" : "MIDDLE");
                alert.setBizId(dateBizId);
                alert.setAlertTitle("当日退款率异常");
                alert.setAlertContent("当日退款金额 ¥" + refundAmount + "，销售额 ¥" + salesAmount
                        + "，退款率 " + refundRate + "% ，已超过 10% 阈值。");
                alert.setStatus("PENDING");
                alertRecordService.save(alert);
                generated++;
            }
        }

        List<SyncLog> failedLogs = syncLogService.list(new LambdaQueryWrapper<SyncLog>()
                .eq(SyncLog::getStatus, "FAILED"));
        for (SyncLog syncLog : failedLogs) {
            if (pendingExists("SYNC_FAIL", syncLog.getId())) {
                skipped++;
                continue;
            }
            AlertRecord alert = new AlertRecord();
            alert.setAlertType("SYNC_FAIL");
            alert.setAlertLevel("HIGH");
            alert.setBizId(syncLog.getId());
            alert.setAlertTitle("ERP 数据同步失败");
            alert.setAlertContent("同步批次 " + syncLog.getBatchNo() + " 执行失败："
                    + StrUtil.blankToDefault(syncLog.getErrorMessage(), "未记录错误信息"));
            alert.setStatus("PENDING");
            alertRecordService.save(alert);
            generated++;
        }

        return AlertGenerateResultVO.builder()
                .generatedCount(generated)
                .skippedCount(skipped)
                .lowStockCount(lowStocks.size())
                .refundAbnormal(refundAbnormal)
                .syncFailCount(failedLogs.size())
                .build();
    }

    @Override
    public PageResult<AlertVO> queryAlerts(AlertQueryDTO query) {
        LambdaQueryWrapper<AlertRecord> wrapper = new LambdaQueryWrapper<AlertRecord>()
                .eq(StrUtil.isNotBlank(query.getAlertType()), AlertRecord::getAlertType, query.getAlertType())
                .eq(StrUtil.isNotBlank(query.getAlertLevel()), AlertRecord::getAlertLevel, query.getAlertLevel())
                .eq(StrUtil.isNotBlank(query.getStatus()), AlertRecord::getStatus, query.getStatus())
                .orderByDesc(AlertRecord::getCreatedAt, AlertRecord::getId);
        Page<AlertRecord> page = alertRecordService.page(new Page<>(query.getPageNo(), query.getPageSize()), wrapper);
        List<AlertVO> records = page.getRecords().stream().map(this::toVO).toList();
        return new PageResult<>(records, page.getTotal(), page.getCurrent(), page.getSize());
    }

    @Override
    public AlertVO handleAlert(Long id) {
        AlertRecord alert = alertRecordService.getById(id);
        if (alert == null) {
            throw new BizException(ErrorCode.NOT_FOUND);
        }
        alert.setStatus("HANDLED");
        alertRecordService.updateById(alert);
        return toVO(alert);
    }

    private boolean pendingExists(String alertType, Long bizId) {
        return alertRecordService.count(new LambdaQueryWrapper<AlertRecord>()
                .eq(AlertRecord::getAlertType, alertType)
                .eq(AlertRecord::getBizId, bizId)
                .eq(AlertRecord::getStatus, "PENDING")) > 0;
    }

    private AlertVO toVO(AlertRecord alert) {
        return AlertVO.builder()
                .id(alert.getId())
                .bizId(alert.getBizId())
                .alertType(alert.getAlertType())
                .alertLevel(alert.getAlertLevel())
                .alertTitle(alert.getAlertTitle())
                .alertContent(alert.getAlertContent())
                .status(alert.getStatus())
                .createdAt(alert.getCreatedAt())
                .build();
    }
}
