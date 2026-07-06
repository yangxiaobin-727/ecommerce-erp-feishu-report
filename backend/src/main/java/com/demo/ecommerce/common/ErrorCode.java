package com.demo.ecommerce.common;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {
    SUCCESS(0, "success"),
    PARAM_ERROR(400, "参数错误"),
    NOT_FOUND(404, "数据不存在"),
    SYSTEM_ERROR(500, "系统异常"),
    MOCK_DATA_REQUIRED(10001, "请先同步模拟数据"),
    REPORT_REQUIRED(10002, "请先生成经营日报"),
    FEISHU_WEBHOOK_MISSING(10003, "飞书 Webhook 未配置"),
    AI_QUESTION_UNSUPPORTED(10004, "AI 问题暂不支持");

    private final int code;
    private final String message;
}
