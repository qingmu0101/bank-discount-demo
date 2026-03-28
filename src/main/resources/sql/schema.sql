CREATE TABLE IF NOT EXISTS discount_activity (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
    activity_name VARCHAR(64) NOT NULL COMMENT '活动名称',
    bank_name VARCHAR(64) NOT NULL COMMENT '所属银行',
    discount_amount DECIMAL(10, 2) NOT NULL COMMENT '优惠金额',
    threshold_amount DECIMAL(10, 2) NOT NULL COMMENT '使用门槛',
    total_stock INT NOT NULL COMMENT '总库存',
    remain_stock INT NOT NULL COMMENT '剩余库存',
    per_user_limit INT NOT NULL COMMENT '每人限领次数',
    start_time DATETIME NOT NULL COMMENT '开始时间',
    end_time DATETIME NOT NULL COMMENT '结束时间',
    status VARCHAR(16) NOT NULL COMMENT '活动状态',
    created_at DATETIME NOT NULL COMMENT '创建时间',
    updated_at DATETIME NOT NULL COMMENT '更新时间',
    KEY idx_status_time (status, start_time, end_time)
) COMMENT='立减金活动表';

CREATE TABLE IF NOT EXISTS user_coupon (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
    user_id VARCHAR(32) NOT NULL COMMENT '用户ID',
    activity_id BIGINT NOT NULL COMMENT '活动ID',
    status VARCHAR(16) NOT NULL COMMENT '券状态',
    received_at DATETIME NOT NULL COMMENT '领取时间',
    expire_time DATETIME NOT NULL COMMENT '过期时间',
    created_at DATETIME NOT NULL COMMENT '创建时间',
    updated_at DATETIME NOT NULL COMMENT '更新时间',
    KEY idx_user_status_expire (user_id, status, expire_time),
    KEY idx_activity_user (activity_id, user_id)
) COMMENT='用户立减金表';

CREATE TABLE IF NOT EXISTS trade_order (
    order_no VARCHAR(32) PRIMARY KEY COMMENT '订单号',
    user_id VARCHAR(32) NOT NULL COMMENT '用户ID',
    origin_amount DECIMAL(10, 2) NOT NULL COMMENT '原订单金额',
    coupon_id BIGINT DEFAULT NULL COMMENT '使用的券ID',
    pay_bank_name VARCHAR(64) DEFAULT NULL COMMENT '支付银行',
    discount_amount DECIMAL(10, 2) NOT NULL COMMENT '优惠金额',
    pay_amount DECIMAL(10, 2) NOT NULL COMMENT '实付金额',
    status VARCHAR(16) NOT NULL COMMENT '订单状态',
    pay_time DATETIME DEFAULT NULL COMMENT '支付时间',
    refund_time DATETIME DEFAULT NULL COMMENT '退款时间',
    created_at DATETIME NOT NULL COMMENT '创建时间',
    updated_at DATETIME NOT NULL COMMENT '更新时间',
    KEY idx_user_status_created (user_id, status, created_at),
    KEY idx_coupon_id (coupon_id)
) COMMENT='订单表';
