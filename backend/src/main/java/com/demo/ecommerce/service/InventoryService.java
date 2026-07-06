package com.demo.ecommerce.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.demo.ecommerce.common.PageResult;
import com.demo.ecommerce.dto.InventoryQueryDTO;
import com.demo.ecommerce.entity.Inventory;
import com.demo.ecommerce.vo.InventoryVO;
import com.demo.ecommerce.vo.LowStockVO;

import java.util.List;

public interface InventoryService extends IService<Inventory> {
    PageResult<InventoryVO> queryInventories(InventoryQueryDTO query);

    List<LowStockVO> getLowStockInventories();

    int recalculateInventory();
}
