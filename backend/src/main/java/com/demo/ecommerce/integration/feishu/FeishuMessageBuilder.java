package com.demo.ecommerce.integration.feishu;

import com.demo.ecommerce.entity.DailyReport;
import org.springframework.stereotype.Component;

@Component
public class FeishuMessageBuilder {

    public String buildDailyReport(DailyReport report) {
        return """
                【电商经营日报】%s

                核心指标
                - 销售额：¥%s
                - 订单数：%d 单
                - 退款金额：¥%s
                - 低库存商品：%d 个
                - 异常预警：%d 条

                经营摘要
                %s

                经营建议
                %s
                """.formatted(
                report.getReportDate(), report.getTotalSalesAmount(), report.getTotalOrderCount(),
                report.getRefundAmount(), report.getLowStockCount(), report.getAbnormalAlertCount(),
                report.getReportSummary(), report.getBusinessSuggestion());
    }
}
