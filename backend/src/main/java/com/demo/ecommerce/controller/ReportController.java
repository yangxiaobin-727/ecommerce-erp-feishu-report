package com.demo.ecommerce.controller;

import com.demo.ecommerce.common.ApiResponse;
import com.demo.ecommerce.common.PageResult;
import com.demo.ecommerce.dto.ReportQueryDTO;
import com.demo.ecommerce.service.NotifyService;
import com.demo.ecommerce.service.ReportService;
import com.demo.ecommerce.vo.DailyReportVO;
import com.demo.ecommerce.vo.PushResultVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@Tag(name = "经营日报")
@Validated
@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;
    private final NotifyService notifyService;

    @Operation(summary = "生成或更新指定日期的经营日报")
    @PostMapping("/generate")
    public ApiResponse<DailyReportVO> generate(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ApiResponse.success(reportService.generateReport(date == null ? LocalDate.now() : date));
    }

    @Operation(summary = "分页查询经营日报")
    @GetMapping
    public ApiResponse<PageResult<DailyReportVO>> query(@Valid @ModelAttribute ReportQueryDTO query) {
        return ApiResponse.success(reportService.queryReports(query));
    }

    @Operation(summary = "查询经营日报详情")
    @GetMapping("/{id}")
    public ApiResponse<DailyReportVO> detail(@PathVariable @Positive Long id) {
        return ApiResponse.success(reportService.getReport(id));
    }

    @Operation(summary = "推送经营日报到飞书")
    @PostMapping("/{id}/push-feishu")
    public ApiResponse<PushResultVO> pushFeishu(@PathVariable @Positive Long id) {
        return ApiResponse.success(notifyService.pushReport(id));
    }
}
