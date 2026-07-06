package com.demo.ecommerce.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.demo.ecommerce.common.BizException;
import com.demo.ecommerce.common.ErrorCode;
import com.demo.ecommerce.common.PageResult;
import com.demo.ecommerce.config.FeishuProperties;
import com.demo.ecommerce.dto.NotifyQueryDTO;
import com.demo.ecommerce.entity.DailyReport;
import com.demo.ecommerce.entity.NotifyRecord;
import com.demo.ecommerce.integration.feishu.FeishuClient;
import com.demo.ecommerce.integration.feishu.FeishuMessageBuilder;
import com.demo.ecommerce.service.DailyReportService;
import com.demo.ecommerce.service.NotifyRecordService;
import com.demo.ecommerce.service.NotifyService;
import com.demo.ecommerce.vo.NotifyRecordVO;
import com.demo.ecommerce.vo.PushResultVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotifyServiceImpl implements NotifyService {

    private static final String WEBHOOK_MISSING = "飞书 Webhook 未配置";

    private final DailyReportService dailyReportService;
    private final NotifyRecordService notifyRecordService;
    private final FeishuProperties feishuProperties;
    private final FeishuMessageBuilder messageBuilder;
    private final FeishuClient feishuClient;

    @Override
    public PushResultVO pushReport(Long reportId) {
        DailyReport report = dailyReportService.getById(reportId);
        if (report == null) {
            throw new BizException(ErrorCode.REPORT_REQUIRED);
        }
        String title = report.getReportDate() + " 电商经营日报";
        String content = messageBuilder.buildDailyReport(report);
        NotifyRecord record = newRecord("DAILY_REPORT", title, content);
        if (StrUtil.isBlank(feishuProperties.getWebhook())) {
            return saveFailed(record, WEBHOOK_MISSING);
        }
        try {
            feishuClient.sendText(feishuProperties.getWebhook(), content);
            record.setStatus("SUCCESS");
            record.setSentAt(LocalDateTime.now());
            notifyRecordService.save(record);
            report.setFeishuPushed(1);
            dailyReportService.updateById(report);
            return result(record);
        } catch (Exception exception) {
            return saveFailed(record, StrUtil.blankToDefault(exception.getMessage(), "飞书推送失败"));
        }
    }

    @Override
    public PushResultVO testFeishu(String message) {
        String content = StrUtil.blankToDefault(message, "电商 ERP 数据自动化系统：飞书通知测试成功。");
        NotifyRecord record = newRecord("TEST", "飞书通知测试", content);
        if (StrUtil.isBlank(feishuProperties.getWebhook())) {
            return saveFailed(record, WEBHOOK_MISSING);
        }
        try {
            feishuClient.sendText(feishuProperties.getWebhook(), content);
            record.setStatus("SUCCESS");
            record.setSentAt(LocalDateTime.now());
            notifyRecordService.save(record);
            return result(record);
        } catch (Exception exception) {
            return saveFailed(record, StrUtil.blankToDefault(exception.getMessage(), "飞书推送失败"));
        }
    }

    @Override
    public PageResult<NotifyRecordVO> queryNotifies(NotifyQueryDTO query) {
        LambdaQueryWrapper<NotifyRecord> wrapper = new LambdaQueryWrapper<NotifyRecord>()
                .eq(StrUtil.isNotBlank(query.getNotifyType()), NotifyRecord::getNotifyType, query.getNotifyType())
                .eq(StrUtil.isNotBlank(query.getStatus()), NotifyRecord::getStatus, query.getStatus())
                .orderByDesc(NotifyRecord::getCreatedAt, NotifyRecord::getId);
        Page<NotifyRecord> page = notifyRecordService.page(new Page<>(query.getPageNo(), query.getPageSize()), wrapper);
        List<NotifyRecordVO> records = page.getRecords().stream().map(this::toVO).toList();
        return new PageResult<>(records, page.getTotal(), page.getCurrent(), page.getSize());
    }

    private NotifyRecord newRecord(String type, String title, String content) {
        NotifyRecord record = new NotifyRecord();
        record.setNotifyType(type);
        record.setChannel("FEISHU");
        record.setTitle(title);
        record.setContent(content);
        record.setStatus("PENDING");
        return record;
    }

    private PushResultVO saveFailed(NotifyRecord record, String reason) {
        record.setStatus("FAILED");
        record.setFailReason(StrUtil.sub(reason, 0, Math.min(reason.length(), 2000)));
        notifyRecordService.save(record);
        return result(record);
    }

    private PushResultVO result(NotifyRecord record) {
        return PushResultVO.builder()
                .notifyRecordId(record.getId())
                .status(record.getStatus())
                .failReason(record.getFailReason())
                .build();
    }

    private NotifyRecordVO toVO(NotifyRecord record) {
        return NotifyRecordVO.builder()
                .id(record.getId())
                .notifyType(record.getNotifyType())
                .channel(record.getChannel())
                .title(record.getTitle())
                .content(record.getContent())
                .status(record.getStatus())
                .failReason(record.getFailReason())
                .sentAt(record.getSentAt())
                .createdAt(record.getCreatedAt())
                .build();
    }
}
