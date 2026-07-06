package com.demo.ecommerce.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.demo.ecommerce.entity.Shop;
import com.demo.ecommerce.mapper.ShopMapper;
import com.demo.ecommerce.service.ShopService;
import org.springframework.stereotype.Service;

@Service
public class ShopServiceImpl extends ServiceImpl<ShopMapper, Shop> implements ShopService {
}
