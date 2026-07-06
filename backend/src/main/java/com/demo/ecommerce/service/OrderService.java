package com.demo.ecommerce.service;

import com.demo.ecommerce.common.PageResult;
import com.demo.ecommerce.dto.OrderQueryDTO;
import com.demo.ecommerce.vo.OrderDetailVO;
import com.demo.ecommerce.vo.OrderVO;

public interface OrderService {
    PageResult<OrderVO> queryOrders(OrderQueryDTO query);

    OrderDetailVO getOrderDetail(Long id);
}
