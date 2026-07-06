CREATE TABLE IF NOT EXISTS shop (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  shop_code VARCHAR(64) NOT NULL COMMENT '店铺编码',
  shop_name VARCHAR(128) NOT NULL COMMENT '店铺名称',
  platform VARCHAR(64) NOT NULL COMMENT 'TAOBAO/TMALL/JD/PDD/DOUYIN/SHOPIFY',
  status TINYINT DEFAULT 1 COMMENT '1启用 0停用',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_shop_code (shop_code)
) COMMENT='店铺表';

CREATE TABLE IF NOT EXISTS product (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  product_code VARCHAR(64) NOT NULL COMMENT '商品编码',
  product_name VARCHAR(255) NOT NULL COMMENT '商品名称',
  category VARCHAR(128) COMMENT '商品类目',
  cost_price DECIMAL(10,2) DEFAULT 0 COMMENT '成本价',
  sale_price DECIMAL(10,2) DEFAULT 0 COMMENT '销售价',
  status TINYINT DEFAULT 1 COMMENT '1上架 0下架',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_product_code (product_code)
) COMMENT='商品表';

CREATE TABLE IF NOT EXISTS inventory (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  product_id BIGINT NOT NULL COMMENT '商品ID',
  warehouse_name VARCHAR(128) NOT NULL COMMENT '仓库名称',
  stock_qty INT DEFAULT 0 COMMENT '当前库存',
  locked_stock_qty INT DEFAULT 0 COMMENT '锁定库存',
  available_stock_qty INT DEFAULT 0 COMMENT '可售库存',
  safe_stock_qty INT DEFAULT 0 COMMENT '安全库存',
  recent_7d_sales INT DEFAULT 0 COMMENT '近7日销量',
  suggested_replenish_qty INT DEFAULT 0 COMMENT '建议补货量',
  warning_status VARCHAR(32) DEFAULT 'NORMAL' COMMENT 'NORMAL/LOW_STOCK',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_product_warehouse (product_id, warehouse_name)
) COMMENT='库存表';

CREATE TABLE IF NOT EXISTS order_main (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_no VARCHAR(64) NOT NULL COMMENT '订单编号',
  shop_id BIGINT NOT NULL COMMENT '店铺ID',
  buyer_nick VARCHAR(128) COMMENT '买家昵称，模拟数据',
  total_amount DECIMAL(10,2) DEFAULT 0 COMMENT '订单金额',
  pay_amount DECIMAL(10,2) DEFAULT 0 COMMENT '实付金额',
  order_status VARCHAR(32) COMMENT 'PAID/SHIPPED/FINISHED/CLOSED/REFUNDING',
  delivery_status VARCHAR(32) COMMENT 'WAIT_SHIP/SHIPPED/SIGNED',
  pay_time DATETIME COMMENT '支付时间',
  sync_batch_no VARCHAR(64) COMMENT '同步批次号',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_order_no (order_no),
  KEY idx_shop_id (shop_id),
  KEY idx_pay_time (pay_time)
) COMMENT='订单主表';

CREATE TABLE IF NOT EXISTS order_item (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_id BIGINT NOT NULL COMMENT '订单ID',
  product_id BIGINT NOT NULL COMMENT '商品ID',
  product_name VARCHAR(255) COMMENT '商品名称',
  quantity INT DEFAULT 1 COMMENT '购买数量',
  sale_price DECIMAL(10,2) DEFAULT 0 COMMENT '销售单价',
  cost_price DECIMAL(10,2) DEFAULT 0 COMMENT '成本价',
  total_amount DECIMAL(10,2) DEFAULT 0 COMMENT '明细金额',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  KEY idx_order_id (order_id),
  KEY idx_product_id (product_id)
) COMMENT='订单明细表';

CREATE TABLE IF NOT EXISTS refund_order (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  refund_no VARCHAR(64) NOT NULL COMMENT '退款单号',
  order_no VARCHAR(64) NOT NULL COMMENT '订单编号',
  shop_id BIGINT NOT NULL COMMENT '店铺ID',
  refund_amount DECIMAL(10,2) DEFAULT 0 COMMENT '退款金额',
  refund_reason VARCHAR(255) COMMENT '退款原因',
  refund_status VARCHAR(32) COMMENT 'APPLYING/SUCCESS/CLOSED',
  refund_time DATETIME COMMENT '退款时间',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_refund_no (refund_no),
  KEY idx_order_no (order_no),
  KEY idx_refund_time (refund_time)
) COMMENT='退款表';

CREATE TABLE IF NOT EXISTS alert_record (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  alert_type VARCHAR(64) NOT NULL COMMENT 'LOW_STOCK/REFUND_ABNORMAL/SYNC_FAIL/SALES_DROP',
  alert_level VARCHAR(32) NOT NULL COMMENT 'LOW/MIDDLE/HIGH',
  biz_id BIGINT COMMENT '关联业务ID',
  alert_title VARCHAR(255) COMMENT '预警标题',
  alert_content TEXT COMMENT '预警内容',
  status VARCHAR(32) DEFAULT 'PENDING' COMMENT 'PENDING/HANDLED/IGNORED',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_alert_type (alert_type),
  KEY idx_status (status)
) COMMENT='预警记录表';

CREATE TABLE IF NOT EXISTS daily_report (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  report_date DATE NOT NULL COMMENT '日报日期',
  total_sales_amount DECIMAL(12,2) DEFAULT 0 COMMENT '销售额',
  total_order_count INT DEFAULT 0 COMMENT '订单数',
  refund_amount DECIMAL(12,2) DEFAULT 0 COMMENT '退款金额',
  low_stock_count INT DEFAULT 0 COMMENT '低库存商品数',
  abnormal_alert_count INT DEFAULT 0 COMMENT '异常预警数',
  report_summary TEXT COMMENT '经营摘要',
  business_suggestion TEXT COMMENT '经营建议',
  feishu_pushed TINYINT DEFAULT 0 COMMENT '是否已推送飞书',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_report_date (report_date)
) COMMENT='经营日报表';

CREATE TABLE IF NOT EXISTS sync_log (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  sync_type VARCHAR(64) NOT NULL COMMENT 'ALL/SHOP/PRODUCT/ORDER/INVENTORY/REFUND',
  batch_no VARCHAR(64) NOT NULL COMMENT '同步批次号',
  status VARCHAR(32) NOT NULL COMMENT 'RUNNING/SUCCESS/FAILED',
  total_count INT DEFAULT 0 COMMENT '总数量',
  success_count INT DEFAULT 0 COMMENT '成功数量',
  failed_count INT DEFAULT 0 COMMENT '失败数量',
  error_message TEXT COMMENT '错误信息',
  start_time DATETIME COMMENT '开始时间',
  end_time DATETIME COMMENT '结束时间',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  KEY idx_batch_no (batch_no),
  KEY idx_sync_type (sync_type)
) COMMENT='同步日志表';

CREATE TABLE IF NOT EXISTS notify_record (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  notify_type VARCHAR(64) NOT NULL COMMENT 'DAILY_REPORT/LOW_STOCK/SYNC_FAIL',
  channel VARCHAR(32) NOT NULL COMMENT 'FEISHU',
  title VARCHAR(255) COMMENT '通知标题',
  content TEXT COMMENT '通知内容',
  status VARCHAR(32) DEFAULT 'PENDING' COMMENT 'PENDING/SUCCESS/FAILED',
  fail_reason TEXT COMMENT '失败原因',
  sent_at DATETIME COMMENT '发送时间',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  KEY idx_notify_type (notify_type),
  KEY idx_status (status)
) COMMENT='通知记录表';
