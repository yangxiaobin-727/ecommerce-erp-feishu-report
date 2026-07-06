package com.demo.ecommerce.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.demo.ecommerce.entity.AlertRecord;
import com.demo.ecommerce.mapper.AlertRecordMapper;
import com.demo.ecommerce.service.AlertRecordService;
import org.springframework.stereotype.Service;

@Service
public class AlertRecordServiceImpl extends ServiceImpl<AlertRecordMapper, AlertRecord> implements AlertRecordService {
}
