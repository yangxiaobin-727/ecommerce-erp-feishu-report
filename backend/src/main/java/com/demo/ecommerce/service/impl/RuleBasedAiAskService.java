package com.demo.ecommerce.service.impl;

import com.demo.ecommerce.service.AiAskService;
import com.demo.ecommerce.service.DashboardService;
import com.demo.ecommerce.service.InventoryService;
import com.demo.ecommerce.service.ReportService;
import com.demo.ecommerce.vo.AiAskVO;
import com.demo.ecommerce.vo.DailyReportVO;
import com.demo.ecommerce.vo.DashboardOverviewVO;
import com.demo.ecommerce.vo.LowStockVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RuleBasedAiAskService implements AiAskService {

    private final DashboardService dashboardService;
    private final InventoryService inventoryService;
    private final ReportService reportService;

    @Override
    public AiAskVO ask(String question) {
        String normalized = question.trim();
        if (containsAny(normalized, "老板日报", "日报")) {
            return bossReport();
        }
        if (containsAny(normalized, "退款", "售后") && containsAny(normalized, "异常", "金额", "退款")) {
            return refundAnalysis();
        }
        if (containsAny(normalized, "库存", "不足", "补货")) {
            return lowStockAnalysis();
        }
        if (containsAny(normalized, "经营", "情况", "今天")) {
            return businessOverview();
        }
        return AiAskVO.builder()
                .intent("UNKNOWN")
                .answer("暂未识别该经营问题。你可以尝试：今天经营情况怎么样？今天哪些商品库存不足？退款金额是否异常？或帮我生成今天的老板日报。")
                .relatedData(List.of())
                .build();
    }

    private AiAskVO lowStockAnalysis() {
        List<LowStockVO> lowStocks = inventoryService.getLowStockInventories();
        String answer;
        if (lowStocks.isEmpty()) {
            answer = "当前没有低库存商品，整体库存状态正常。";
        } else {
            LowStockVO highestRisk = lowStocks.get(0);
            answer = "当前有%d个低库存商品，其中%s可售库存为%d，建议优先补货%d件。"
                    .formatted(lowStocks.size(), highestRisk.getProductName(), highestRisk.getAvailableStockQty(),
                            highestRisk.getSuggestedReplenishQty());
        }
        return AiAskVO.builder().intent("LOW_STOCK_ANALYSIS").answer(answer).relatedData(lowStocks).build();
    }

    private AiAskVO businessOverview() {
        DashboardOverviewVO overview = dashboardService.getOverview();
        String answer = "今日销售额¥%s，共完成%d单，退款金额¥%s；当前有%d个低库存商品、%d条待处理预警。"
                .formatted(overview.getTodaySalesAmount(), overview.getTodayOrderCount(),
                        overview.getTodayRefundAmount(), overview.getLowStockCount(), overview.getAlertCount());
        return AiAskVO.builder().intent("BUSINESS_OVERVIEW").answer(answer)
                .relatedData(List.of(overview)).build();
    }

    private AiAskVO refundAnalysis() {
        DashboardOverviewVO overview = dashboardService.getOverview();
        BigDecimal refundRate = overview.getRefundRate();
        boolean abnormal = refundRate.compareTo(BigDecimal.TEN) > 0;
        String answer = abnormal
                ? "今日退款金额¥%s，退款率%s%%，已超过10%%预警阈值，建议排查高退款商品和售后原因。"
                .formatted(overview.getTodayRefundAmount(), refundRate)
                : "今日退款金额¥%s，退款率%s%%，暂未超过10%%预警阈值。"
                .formatted(overview.getTodayRefundAmount(), refundRate);
        return AiAskVO.builder().intent("REFUND_ANALYSIS").answer(answer)
                .relatedData(List.of(overview)).build();
    }

    private AiAskVO bossReport() {
        DailyReportVO report = reportService.generateReport(LocalDate.now());
        String answer = report.getReportSummary() + " " + report.getBusinessSuggestion();
        return AiAskVO.builder().intent("BOSS_REPORT").answer(answer).relatedData(List.of(report)).build();
    }

    private boolean containsAny(String value, String... keywords) {
        for (String keyword : keywords) {
            if (value.contains(keyword)) {
                return true;
            }
        }
        return false;
    }
}
