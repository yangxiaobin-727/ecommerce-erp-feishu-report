package com.demo.ecommerce.service;

import com.demo.ecommerce.common.PageResult;
import com.demo.ecommerce.dto.SyncLogQueryDTO;
import com.demo.ecommerce.vo.SyncLogVO;
import com.demo.ecommerce.vo.SyncResultVO;

public interface MockErpSyncService {
    SyncResultVO syncAll();

    PageResult<SyncLogVO> queryLogs(SyncLogQueryDTO query);
}
