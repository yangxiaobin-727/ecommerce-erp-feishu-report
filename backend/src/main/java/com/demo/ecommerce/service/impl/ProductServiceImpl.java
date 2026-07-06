package com.demo.ecommerce.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.demo.ecommerce.common.PageResult;
import com.demo.ecommerce.dto.ProductQueryDTO;
import com.demo.ecommerce.entity.Product;
import com.demo.ecommerce.mapper.ProductMapper;
import com.demo.ecommerce.service.ProductService;
import com.demo.ecommerce.vo.ProductVO;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductServiceImpl extends ServiceImpl<ProductMapper, Product> implements ProductService {

    @Override
    public PageResult<ProductVO> queryProducts(ProductQueryDTO query) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<Product>()
                .like(StrUtil.isNotBlank(query.getProductName()), Product::getProductName, query.getProductName())
                .eq(StrUtil.isNotBlank(query.getCategory()), Product::getCategory, query.getCategory())
                .eq(query.getStatus() != null, Product::getStatus, query.getStatus())
                .orderByDesc(Product::getUpdatedAt, Product::getId);
        Page<Product> page = page(new Page<>(query.getPageNo(), query.getPageSize()), wrapper);
        List<ProductVO> records = page.getRecords().stream().map(product -> ProductVO.builder()
                .id(product.getId())
                .productCode(product.getProductCode())
                .productName(product.getProductName())
                .category(product.getCategory())
                .costPrice(product.getCostPrice())
                .salePrice(product.getSalePrice())
                .status(product.getStatus())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .build()).toList();
        return new PageResult<>(records, page.getTotal(), page.getCurrent(), page.getSize());
    }
}
