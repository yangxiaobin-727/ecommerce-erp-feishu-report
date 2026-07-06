package com.demo.ecommerce.service;

import com.demo.ecommerce.common.PageResult;
import com.demo.ecommerce.dto.AlertQueryDTO;
import com.demo.ecommerce.vo.AlertGenerateResultVO;
import com.demo.ecommerce.vo.AlertVO;

public interface AlertService {
    AlertGenerateResultVO generateAlerts();

    PageResult<AlertVO> queryAlerts(AlertQueryDTO query);

    AlertVO handleAlert(Long id);
}
