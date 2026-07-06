package com.demo.ecommerce.service;

import com.demo.ecommerce.common.PageResult;
import com.demo.ecommerce.dto.NotifyQueryDTO;
import com.demo.ecommerce.vo.NotifyRecordVO;
import com.demo.ecommerce.vo.PushResultVO;

public interface NotifyService {
    PushResultVO pushReport(Long reportId);

    PushResultVO testFeishu(String message);

    PageResult<NotifyRecordVO> queryNotifies(NotifyQueryDTO query);
}
