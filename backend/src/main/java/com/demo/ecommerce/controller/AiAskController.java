package com.demo.ecommerce.controller;

import com.demo.ecommerce.common.ApiResponse;
import com.demo.ecommerce.dto.AiAskDTO;
import com.demo.ecommerce.service.AiAskService;
import com.demo.ecommerce.vo.AiAskVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "AI 经营问答")
@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiAskController {

    private final AiAskService aiAskService;

    @Operation(summary = "规则版 AI 经营问答")
    @PostMapping("/ask")
    public ApiResponse<AiAskVO> ask(@Valid @RequestBody AiAskDTO request) {
        return ApiResponse.success(aiAskService.ask(request.getQuestion()));
    }
}
