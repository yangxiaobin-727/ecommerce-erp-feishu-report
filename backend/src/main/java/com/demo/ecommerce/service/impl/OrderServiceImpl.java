package com.demo.ecommerce.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.demo.ecommerce.common.BizException;
import com.demo.ecommerce.common.ErrorCode;
import com.demo.ecommerce.common.PageResult;
import com.demo.ecommerce.dto.OrderQueryDTO;
import com.demo.ecommerce.entity.OrderItem;
import com.demo.ecommerce.entity.OrderMain;
import com.demo.ecommerce.entity.Shop;
import com.demo.ecommerce.service.OrderItemService;
import com.demo.ecommerce.service.OrderMainService;
import com.demo.ecommerce.service.OrderService;
import com.demo.ecommerce.service.ShopService;
import com.demo.ecommerce.vo.OrderDetailVO;
import com.demo.ecommerce.vo.OrderItemVO;
import com.demo.ecommerce.vo.OrderVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderMainService orderMainService;
    private final OrderItemService orderItemService;
    private final ShopService shopService;

    @Override
    public PageResult<OrderVO> queryOrders(OrderQueryDTO query) {
        LambdaQueryWrapper<OrderMain> wrapper = new LambdaQueryWrapper<>();
        if (query.getShopId() != null) {
            wrapper.eq(OrderMain::getShopId, query.getShopId());
        }
        if (StrUtil.isNotBlank(query.getPlatform())) {
            List<Long> shopIds = shopService.list(new LambdaQueryWrapper<Shop>()
                            .eq(Shop::getPlatform, query.getPlatform()))
                    .stream().map(Shop::getId).toList();
            if (shopIds.isEmpty()) {
                return new PageResult<>(Collections.emptyList(), 0, query.getPageNo(), query.getPageSize());
            }
            wrapper.in(OrderMain::getShopId, shopIds);
        }
        wrapper.eq(StrUtil.isNotBlank(query.getOrderStatus()), OrderMain::getOrderStatus, query.getOrderStatus())
                .like(StrUtil.isNotBlank(query.getOrderNo()), OrderMain::getOrderNo, query.getOrderNo());
        if (query.getStartDate() != null) {
            wrapper.ge(OrderMain::getPayTime, query.getStartDate().atStartOfDay());
        }
        if (query.getEndDate() != null) {
            wrapper.lt(OrderMain::getPayTime, query.getEndDate().plusDays(1).atStartOfDay());
        }
        wrapper.orderByDesc(OrderMain::getPayTime, OrderMain::getId);

        Page<OrderMain> page = orderMainService.page(new Page<>(query.getPageNo(), query.getPageSize()), wrapper);
        Map<Long, Shop> shops = loadShops(page.getRecords());
        List<OrderVO> records = page.getRecords().stream().map(order -> toOrderVO(order, shops.get(order.getShopId()))).toList();
        return new PageResult<>(records, page.getTotal(), page.getCurrent(), page.getSize());
    }

    @Override
    public OrderDetailVO getOrderDetail(Long id) {
        OrderMain order = orderMainService.getById(id);
        if (order == null) {
            throw new BizException(ErrorCode.NOT_FOUND);
        }
        Shop shop = shopService.getById(order.getShopId());
        List<OrderItemVO> items = orderItemService.list(new LambdaQueryWrapper<OrderItem>()
                        .eq(OrderItem::getOrderId, id)
                        .orderByAsc(OrderItem::getId))
                .stream().map(item -> OrderItemVO.builder()
                        .id(item.getId())
                        .productId(item.getProductId())
                        .productName(item.getProductName())
                        .quantity(item.getQuantity())
                        .salePrice(item.getSalePrice())
                        .costPrice(item.getCostPrice())
                        .totalAmount(item.getTotalAmount())
                        .build()).toList();
        return OrderDetailVO.builder().order(toOrderVO(order, shop)).items(items).build();
    }

    private Map<Long, Shop> loadShops(List<OrderMain> orders) {
        Set<Long> shopIds = orders.stream().map(OrderMain::getShopId).collect(Collectors.toSet());
        if (shopIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return shopService.listByIds(shopIds).stream()
                .collect(Collectors.toMap(Shop::getId, Function.identity()));
    }

    private OrderVO toOrderVO(OrderMain order, Shop shop) {
        return OrderVO.builder()
                .id(order.getId())
                .shopId(order.getShopId())
                .orderNo(order.getOrderNo())
                .shopName(shop == null ? null : shop.getShopName())
                .platform(shop == null ? null : shop.getPlatform())
                .buyerNick(order.getBuyerNick())
                .totalAmount(order.getTotalAmount())
                .payAmount(order.getPayAmount())
                .orderStatus(order.getOrderStatus())
                .deliveryStatus(order.getDeliveryStatus())
                .payTime(order.getPayTime())
                .syncBatchNo(order.getSyncBatchNo())
                .build();
    }
}
