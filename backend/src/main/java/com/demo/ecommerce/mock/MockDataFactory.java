package com.demo.ecommerce.mock;

import com.demo.ecommerce.entity.Inventory;
import com.demo.ecommerce.entity.OrderItem;
import com.demo.ecommerce.entity.OrderMain;
import com.demo.ecommerce.entity.Product;
import com.demo.ecommerce.entity.RefundOrder;
import com.demo.ecommerce.entity.Shop;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Component
public class MockDataFactory {

    private static final String[] PRODUCT_BASE_NAMES = {
            "儿童保温杯", "夏季短袖套装", "学生书包", "家用收纳盒", "厨房置物架",
            "便携榨汁杯", "纯棉四件套", "无线蓝牙耳机", "折叠晴雨伞", "宠物自动喂食器"
    };
    private static final String[] PRODUCT_VARIANTS = {
            "经典款", "升级款", "轻量款", "家庭装", "旗舰款"
    };
    private static final String[] CATEGORIES = {
            "母婴用品", "服饰鞋包", "箱包文具", "家居收纳", "厨房用品",
            "生活电器", "家纺用品", "数码配件", "日用百货", "宠物用品"
    };
    private static final String[] BUYER_PREFIXES = {
            "晴天", "小满", "星河", "木棉", "橙子", "远山", "海盐", "青禾", "一米阳光", "云朵"
    };
    private static final String[] REFUND_REASONS = {
            "七天无理由退货", "商品尺寸不合适", "物流时效未达预期", "商品与预期不符", "重复下单"
    };

    public List<Shop> createShops() {
        return List.of(
                shop("SHOP-TMALL-001", "天猫旗舰店", "TMALL"),
                shop("SHOP-TAOBAO-001", "淘宝企业店", "TAOBAO"),
                shop("SHOP-PDD-001", "拼多多专营店", "PDD"),
                shop("SHOP-DOUYIN-001", "抖音小店", "DOUYIN"),
                shop("SHOP-SHOPIFY-001", "Shopify 独立站", "SHOPIFY")
        );
    }

    public List<Product> createProducts() {
        List<Product> products = new ArrayList<>(50);
        int sequence = 1;
        for (int baseIndex = 0; baseIndex < PRODUCT_BASE_NAMES.length; baseIndex++) {
            for (String variant : PRODUCT_VARIANTS) {
                Product product = new Product();
                product.setProductCode("SKU-DEMO-%03d".formatted(sequence++));
                product.setProductName(PRODUCT_BASE_NAMES[baseIndex] + " " + variant);
                product.setCategory(CATEGORIES[baseIndex]);
                BigDecimal salePrice = money(randomInt(39, 400));
                product.setSalePrice(salePrice);
                product.setCostPrice(salePrice.multiply(BigDecimal.valueOf(0.58)).setScale(2, RoundingMode.HALF_UP));
                product.setStatus(1);
                products.add(product);
            }
        }
        return products;
    }

    public Inventory createInventory(Product product, int index) {
        int safeStock = randomInt(30, 81);
        boolean lowStock = index < 10;
        int availableStock = lowStock ? randomInt(0, safeStock + 1) : randomInt(safeStock + 10, safeStock + 181);
        int lockedStock = randomInt(0, 16);
        int recentSales = randomInt(15, 101);

        Inventory inventory = new Inventory();
        inventory.setProductId(product.getId());
        inventory.setWarehouseName(index % 3 == 0 ? "杭州中心仓" : index % 3 == 1 ? "华东云仓" : "华南云仓");
        inventory.setStockQty(availableStock + lockedStock);
        inventory.setLockedStockQty(lockedStock);
        inventory.setAvailableStockQty(availableStock);
        inventory.setSafeStockQty(safeStock);
        inventory.setRecent7dSales(recentSales);
        inventory.setSuggestedReplenishQty(Math.max(recentSales * 2 - availableStock, 0));
        inventory.setWarningStatus(lowStock ? "LOW_STOCK" : "NORMAL");
        return inventory;
    }

    public OrderMain createOrder(Shop shop, String batchNo, int sequence) {
        BigDecimal totalAmount = BigDecimal.valueOf(randomInt(5_000, 80_001), 2);
        BigDecimal discount = BigDecimal.valueOf(randomInt(85, 101), 2);

        OrderMain order = new OrderMain();
        order.setOrderNo(batchNo + "-%04d".formatted(sequence));
        order.setShopId(shop.getId());
        order.setBuyerNick(BUYER_PREFIXES[sequence % BUYER_PREFIXES.length] + "***" + randomInt(10, 100));
        order.setTotalAmount(totalAmount);
        order.setPayAmount(totalAmount.multiply(discount).setScale(2, RoundingMode.HALF_UP));
        order.setOrderStatus(sequence % 5 == 0 ? "PAID" : sequence % 3 == 0 ? "SHIPPED" : "FINISHED");
        order.setDeliveryStatus("PAID".equals(order.getOrderStatus()) ? "WAIT_SHIP"
                : "SHIPPED".equals(order.getOrderStatus()) ? "SHIPPED" : "SIGNED");
        LocalDateTime now = LocalDateTime.now();
        long elapsedToday = Math.max(Duration.between(now.toLocalDate().atStartOfDay(), now).getSeconds(), 1);
        // 固定约 20% 订单落在当天，确保任意时间启动 Demo 都有可展示的今日指标。
        int shopSlot = (sequence - 1) % 5;
        int block = (sequence - 1) / 5;
        boolean todayOrder = shopSlot == block % 5;
        long secondsAgo = todayOrder
                ? ThreadLocalRandom.current().nextLong(elapsedToday + 1)
                : ThreadLocalRandom.current().nextLong(7L * 24 * 60 * 60);
        order.setPayTime(now.minusSeconds(secondsAgo));
        order.setSyncBatchNo(batchNo);
        return order;
    }

    public List<OrderItem> createOrderItems(OrderMain order, List<Product> products) {
        int itemCount = randomInt(1, 4);
        BigDecimal allocated = BigDecimal.ZERO;
        List<OrderItem> items = new ArrayList<>(itemCount);
        for (int i = 0; i < itemCount; i++) {
            Product product = products.get(randomInt(0, products.size()));
            int quantity = randomInt(1, 4);
            BigDecimal lineAmount = i == itemCount - 1
                    ? order.getTotalAmount().subtract(allocated)
                    : order.getTotalAmount().divide(BigDecimal.valueOf(itemCount), 2, RoundingMode.DOWN);
            allocated = allocated.add(lineAmount);
            BigDecimal salePrice = lineAmount.divide(BigDecimal.valueOf(quantity), 2, RoundingMode.HALF_UP);

            OrderItem item = new OrderItem();
            item.setOrderId(order.getId());
            item.setProductId(product.getId());
            item.setProductName(product.getProductName());
            item.setQuantity(quantity);
            item.setSalePrice(salePrice);
            item.setCostPrice(salePrice.multiply(BigDecimal.valueOf(0.58)).setScale(2, RoundingMode.HALF_UP));
            item.setTotalAmount(lineAmount);
            items.add(item);
        }
        return items;
    }

    public RefundOrder createRefund(OrderMain order, String batchNo, int sequence) {
        BigDecimal refundRatio = BigDecimal.valueOf(randomInt(75, 101), 2);
        RefundOrder refund = new RefundOrder();
        refund.setRefundNo("R" + batchNo.substring(1) + "-%03d".formatted(sequence));
        refund.setOrderNo(order.getOrderNo());
        refund.setShopId(order.getShopId());
        refund.setRefundAmount(order.getPayAmount().multiply(refundRatio).setScale(2, RoundingMode.HALF_UP));
        refund.setRefundReason(REFUND_REASONS[sequence % REFUND_REASONS.length]);
        refund.setRefundStatus("SUCCESS");
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expectedRefundTime = order.getPayTime().plusHours(randomInt(1, 49));
        if (expectedRefundTime.isAfter(now)) {
            long availableSeconds = Math.max(Duration.between(order.getPayTime(), now).getSeconds(), 0);
            expectedRefundTime = order.getPayTime().plusSeconds(availableSeconds / 2);
        }
        refund.setRefundTime(expectedRefundTime);
        return refund;
    }

    private Shop shop(String code, String name, String platform) {
        Shop shop = new Shop();
        shop.setShopCode(code);
        shop.setShopName(name);
        shop.setPlatform(platform);
        shop.setStatus(1);
        return shop;
    }

    private int randomInt(int origin, int bound) {
        return ThreadLocalRandom.current().nextInt(origin, bound);
    }

    private BigDecimal money(int value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP);
    }
}
