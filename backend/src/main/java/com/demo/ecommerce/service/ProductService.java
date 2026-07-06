package com.demo.ecommerce.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.demo.ecommerce.common.PageResult;
import com.demo.ecommerce.dto.ProductQueryDTO;
import com.demo.ecommerce.entity.Product;
import com.demo.ecommerce.vo.ProductVO;

public interface ProductService extends IService<Product> {
    PageResult<ProductVO> queryProducts(ProductQueryDTO query);
}
