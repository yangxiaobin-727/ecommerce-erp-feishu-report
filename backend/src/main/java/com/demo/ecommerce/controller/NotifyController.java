package com.demo.ecommerce.controller;

import com.demo.ecommerce.common.ApiResponse;
import com.demo.ecommerce.common.PageResult;
import com.demo.ecommerce.dto.FeishuTestDTO;
import com.demo.ecommerce.dto.NotifyQueryDTO;
import com.demo.ecommerce.service.NotifyService;
import com.demo.ecommerce.vo.NotifyRecordVO;
import com.demo.ecommerce.vo.PushResultVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "飞书通知")
@RestController
@RequestMapping("/api/notifies")
@RequiredArgsConstructor
public class NotifyController {

    private final NotifyService notifyService;

    @Operation(summary = "分页查询通知记录")
    @GetMapping
    public ApiResponse<PageResult<NotifyRecordVO>> query(@Valid @ModelAttribute NotifyQueryDTO query) {
        return ApiResponse.success(notifyService.queryNotifies(query));
    }

    @Operation(summary = "测试飞书文本通知")
    @PostMapping("/test-feishu")
    public ApiResponse<PushResultVO> testFeishu(@RequestBody(required = false) FeishuTestDTO request) {
        return ApiResponse.success(notifyService.testFeishu(request == null ? null : request.getMessage()));
    }
}
