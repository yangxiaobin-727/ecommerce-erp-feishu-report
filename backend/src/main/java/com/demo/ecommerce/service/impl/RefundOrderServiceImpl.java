package com.demo.ecommerce.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.demo.ecommerce.entity.RefundOrder;
import com.demo.ecommerce.mapper.RefundOrderMapper;
import com.demo.ecommerce.service.RefundOrderService;
import org.springframework.stereotype.Service;

@Service
public class RefundOrderServiceImpl extends ServiceImpl<RefundOrderMapper, RefundOrder> implements RefundOrderService {
}
