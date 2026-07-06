package com.demo.ecommerce.controller;

import com.demo.ecommerce.common.ApiResponse;
import com.demo.ecommerce.common.PageResult;
import com.demo.ecommerce.dto.SyncLogQueryDTO;
import com.demo.ecommerce.service.MockErpSyncService;
import com.demo.ecommerce.vo.SyncLogVO;
import com.demo.ecommerce.vo.SyncResultVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "数据同步")
@RestController
@RequestMapping("/api/sync")
@RequiredArgsConstructor
public class SyncController {

    private final MockErpSyncService mockErpSyncService;

    @Operation(summary = "同步全部模拟 ERP 数据")
    @PostMapping("/mock-all")
    public ApiResponse<SyncResultVO> syncMockAll() {
        return ApiResponse.success(mockErpSyncService.syncAll());
    }

    @Operation(summary = "分页查询同步日志")
    @GetMapping("/logs")
    public ApiResponse<PageResult<SyncLogVO>> queryLogs(@Valid @ModelAttribute SyncLogQueryDTO query) {
        return ApiResponse.success(mockErpSyncService.queryLogs(query));
    }
}
