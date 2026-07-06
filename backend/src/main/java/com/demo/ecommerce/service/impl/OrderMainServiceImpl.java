package com.demo.ecommerce.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.demo.ecommerce.entity.OrderMain;
import com.demo.ecommerce.mapper.OrderMainMapper;
import com.demo.ecommerce.service.OrderMainService;
import org.springframework.stereotype.Service;

@Service
public class OrderMainServiceImpl extends ServiceImpl<OrderMainMapper, OrderMain> implements OrderMainService {
}
