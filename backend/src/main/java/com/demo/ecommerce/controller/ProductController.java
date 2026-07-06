package com.demo.ecommerce.controller;

import com.demo.ecommerce.common.ApiResponse;
import com.demo.ecommerce.common.PageResult;
import com.demo.ecommerce.dto.ProductQueryDTO;
import com.demo.ecommerce.service.ProductService;
import com.demo.ecommerce.vo.ProductVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "商品管理")
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @Operation(summary = "分页查询商品")
    @GetMapping
    public ApiResponse<PageResult<ProductVO>> queryProducts(@Valid @ModelAttribute ProductQueryDTO query) {
        return ApiResponse.success(productService.queryProducts(query));
    }
}
