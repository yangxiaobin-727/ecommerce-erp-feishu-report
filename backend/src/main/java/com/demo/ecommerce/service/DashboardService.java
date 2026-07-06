package com.demo.ecommerce.service;

import com.demo.ecommerce.vo.AlertVO;
import com.demo.ecommerce.vo.DashboardOverviewVO;
import com.demo.ecommerce.vo.LowStockVO;
import com.demo.ecommerce.vo.OrderTrendVO;
import com.demo.ecommerce.vo.SalesTrendVO;

import java.util.List;

public interface DashboardService {
    DashboardOverviewVO getOverview();

    List<SalesTrendVO> getSalesTrend(int days);

    List<OrderTrendVO> getOrderTrend(int days);

    List<LowStockVO> getLowStockTop();

    List<AlertVO> getLatestAlerts();
}
