package com.demo.ecommerce.controller;

import com.demo.ecommerce.common.ApiResponse;
import com.demo.ecommerce.common.PageResult;
import com.demo.ecommerce.dto.AlertQueryDTO;
import com.demo.ecommerce.service.AlertService;
import com.demo.ecommerce.vo.AlertGenerateResultVO;
import com.demo.ecommerce.vo.AlertVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "预警中心")
@Validated
@RestController
@RequestMapping("/api/alerts")
@RequiredArgsConstructor
public class AlertController {

    private final AlertService alertService;

    @Operation(summary = "根据经营数据生成预警")
    @PostMapping("/generate")
    public ApiResponse<AlertGenerateResultVO> generate() {
        return ApiResponse.success(alertService.generateAlerts());
    }

    @Operation(summary = "分页查询预警")
    @GetMapping
    public ApiResponse<PageResult<AlertVO>> query(@Valid @ModelAttribute AlertQueryDTO query) {
        return ApiResponse.success(alertService.queryAlerts(query));
    }

    @Operation(summary = "将预警标记为已处理")
    @PostMapping("/{id}/handle")
    public ApiResponse<AlertVO> handle(@PathVariable @Positive Long id) {
        return ApiResponse.success(alertService.handleAlert(id));
    }
}
