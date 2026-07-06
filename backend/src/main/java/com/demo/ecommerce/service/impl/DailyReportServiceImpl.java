package com.demo.ecommerce.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.demo.ecommerce.entity.DailyReport;
import com.demo.ecommerce.mapper.DailyReportMapper;
import com.demo.ecommerce.service.DailyReportService;
import org.springframework.stereotype.Service;

@Service
public class DailyReportServiceImpl extends ServiceImpl<DailyReportMapper, DailyReport> implements DailyReportService {
}
