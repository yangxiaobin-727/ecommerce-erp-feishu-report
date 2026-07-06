package com.demo.ecommerce.service;

import com.demo.ecommerce.common.PageResult;
import com.demo.ecommerce.dto.ReportQueryDTO;
import com.demo.ecommerce.vo.DailyReportVO;

import java.time.LocalDate;

public interface ReportService {
    DailyReportVO generateReport(LocalDate date);

    PageResult<DailyReportVO> queryReports(ReportQueryDTO query);

    DailyReportVO getReport(Long id);
}
