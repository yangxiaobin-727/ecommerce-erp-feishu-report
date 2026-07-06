package com.demo.ecommerce.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.demo.ecommerce.entity.SyncLog;
import com.demo.ecommerce.mapper.SyncLogMapper;
import com.demo.ecommerce.service.SyncLogService;
import org.springframework.stereotype.Service;

@Service
public class SyncLogServiceImpl extends ServiceImpl<SyncLogMapper, SyncLog> implements SyncLogService {
}
