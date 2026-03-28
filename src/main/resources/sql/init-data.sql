-- 活动演示数据
INSERT INTO discount_activity (id, activity_name, bank_name, discount_amount, threshold_amount, total_stock, remain_stock, per_user_limit, start_time, end_time, status, created_at, updated_at)
SELECT 1, '满5.01减5', '建设银行', 5.00, 5.01, 100, 100, 1, '2026-03-27 00:00:00', '2026-12-31 23:59:59', 'ENABLED', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM discount_activity WHERE id = 1);

INSERT INTO discount_activity (id, activity_name, bank_name, discount_amount, threshold_amount, total_stock, remain_stock, per_user_limit, start_time, end_time, status, created_at, updated_at)
SELECT 2, '满10.01减10', '招商银行', 10.00, 10.01, 100, 100, 1, '2026-03-27 00:00:00', '2026-12-31 23:59:59', 'ENABLED', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM discount_activity WHERE id = 2);

INSERT INTO discount_activity (id, activity_name, bank_name, discount_amount, threshold_amount, total_stock, remain_stock, per_user_limit, start_time, end_time, status, created_at, updated_at)
SELECT 3, '满20.01减15', '工商银行', 15.00, 20.01, 80, 80, 2, '2026-03-27 00:00:00', '2026-12-31 23:59:59', 'ENABLED', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM discount_activity WHERE id = 3);

INSERT INTO discount_activity (id, activity_name, bank_name, discount_amount, threshold_amount, total_stock, remain_stock, per_user_limit, start_time, end_time, status, created_at, updated_at)
SELECT 4, '满15.01减8', '农业银行', 8.00, 15.01, 120, 120, 1, '2026-03-27 00:00:00', '2026-12-31 23:59:59', 'ENABLED', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM discount_activity WHERE id = 4);

INSERT INTO discount_activity (id, activity_name, bank_name, discount_amount, threshold_amount, total_stock, remain_stock, per_user_limit, start_time, end_time, status, created_at, updated_at)
SELECT 5, '满25.01减12', '中国银行', 12.00, 25.01, 90, 90, 1, '2026-03-27 00:00:00', '2026-12-31 23:59:59', 'ENABLED', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM discount_activity WHERE id = 5);

INSERT INTO discount_activity (id, activity_name, bank_name, discount_amount, threshold_amount, total_stock, remain_stock, per_user_limit, start_time, end_time, status, created_at, updated_at)
SELECT 6, '满35.01减20', '交通银行', 20.00, 35.01, 60, 60, 2, '2026-03-27 00:00:00', '2026-12-31 23:59:59', 'ENABLED', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM discount_activity WHERE id = 6);

INSERT INTO discount_activity (id, activity_name, bank_name, discount_amount, threshold_amount, total_stock, remain_stock, per_user_limit, start_time, end_time, status, created_at, updated_at)
SELECT 7, '满50.01减25', '浦发银行', 25.00, 50.01, 50, 50, 1, '2026-03-27 00:00:00', '2026-12-31 23:59:59', 'ENABLED', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM discount_activity WHERE id = 7);

INSERT INTO discount_activity (id, activity_name, bank_name, discount_amount, threshold_amount, total_stock, remain_stock, per_user_limit, start_time, end_time, status, created_at, updated_at)
SELECT 8, '满88.01减20', '邮储银行', 20.00, 88.01, 40, 40, 1, '2026-04-10 00:00:00', '2026-12-31 23:59:59', 'ENABLED', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM discount_activity WHERE id = 8);

INSERT INTO discount_activity (id, activity_name, bank_name, discount_amount, threshold_amount, total_stock, remain_stock, per_user_limit, start_time, end_time, status, created_at, updated_at)
SELECT 9, '满100.01减30', '中信银行', 30.00, 100.01, 30, 30, 1, '2026-03-27 00:00:00', '2026-12-31 23:59:59', 'DISABLED', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM discount_activity WHERE id = 9);

-- 用户券演示数据
INSERT INTO user_coupon (id, user_id, activity_id, status, received_at, expire_time, created_at, updated_at)
SELECT 1, 'userA', 1, 'USED', '2026-03-28 09:15:00', '2026-12-31 23:59:59', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM user_coupon WHERE id = 1);

INSERT INTO user_coupon (id, user_id, activity_id, status, received_at, expire_time, created_at, updated_at)
SELECT 2, 'userA', 2, 'UNUSED', '2026-03-28 10:20:00', '2026-12-31 23:59:59', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM user_coupon WHERE id = 2);

INSERT INTO user_coupon (id, user_id, activity_id, status, received_at, expire_time, created_at, updated_at)
SELECT 3, 'userA', 4, 'UNUSED', '2026-03-28 10:30:00', '2026-12-31 23:59:59', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM user_coupon WHERE id = 3);

INSERT INTO user_coupon (id, user_id, activity_id, status, received_at, expire_time, created_at, updated_at)
SELECT 4, 'userB', 5, 'UNUSED', '2026-03-28 10:45:00', '2026-12-31 23:59:59', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM user_coupon WHERE id = 4);

INSERT INTO user_coupon (id, user_id, activity_id, status, received_at, expire_time, created_at, updated_at)
SELECT 5, 'userB', 6, 'USED', '2026-03-28 09:50:00', '2026-12-31 23:59:59', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM user_coupon WHERE id = 5);

INSERT INTO user_coupon (id, user_id, activity_id, status, received_at, expire_time, created_at, updated_at)
SELECT 6, 'userC', 7, 'EXPIRED', '2026-03-18 09:00:00', '2026-03-25 23:59:59', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM user_coupon WHERE id = 6);

INSERT INTO user_coupon (id, user_id, activity_id, status, received_at, expire_time, created_at, updated_at)
SELECT 7, 'userC', 3, 'UNUSED', '2026-03-28 11:00:00', '2026-12-31 23:59:59', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM user_coupon WHERE id = 7);

-- 订单演示数据
INSERT INTO trade_order (order_no, user_id, origin_amount, coupon_id, pay_bank_name, discount_amount, pay_amount, status, pay_time, refund_time, created_at, updated_at)
SELECT '20260328091500000001', 'userA', 5.01, 1, '建设银行', 5.00, 0.01, 'PAID', '2026-03-28 09:16:00', NULL, '2026-03-28 09:15:00', '2026-03-28 09:16:00'
WHERE NOT EXISTS (SELECT 1 FROM trade_order WHERE order_no = '20260328091500000001');

INSERT INTO trade_order (order_no, user_id, origin_amount, coupon_id, pay_bank_name, discount_amount, pay_amount, status, pay_time, refund_time, created_at, updated_at)
SELECT '20260328095000000002', 'userB', 55.01, 5, '交通银行', 20.00, 35.01, 'PAID', '2026-03-28 09:51:00', NULL, '2026-03-28 09:50:00', '2026-03-28 09:51:00'
WHERE NOT EXISTS (SELECT 1 FROM trade_order WHERE order_no = '20260328095000000002');