package com.demo.ecommerce.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.demo.ecommerce.entity.NotifyRecord;
import com.demo.ecommerce.mapper.NotifyRecordMapper;
import com.demo.ecommerce.service.NotifyRecordService;
import org.springframework.stereotype.Service;

@Service
public class NotifyRecordServiceImpl extends ServiceImpl<NotifyRecordMapper, NotifyRecord> implements NotifyRecordService {
}
