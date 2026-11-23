USE canteen;
SET NAMES utf8mb4;

SET @student_id := (SELECT id FROM `user` WHERE username = 'student');
SET @admin_id := (SELECT id FROM `user` WHERE username = 'admin');
SET @rider_user_id := (SELECT id FROM `user` WHERE username = 'rider1');
SET @rider_id := (SELECT id FROM rider WHERE user_id = @rider_user_id);

INSERT IGNORE INTO cart_item (user_id, dish_id, quantity)
SELECT @student_id, id, 2 FROM dish WHERE id = 1;

INSERT IGNORE INTO cart_item (user_id, dish_id, quantity)
SELECT @student_id, id, 1 FROM dish WHERE id = 8;

INSERT IGNORE INTO user_coupon (user_id, coupon_id, used)
SELECT @student_id, id, 0 FROM coupon WHERE id = 2
  AND NOT EXISTS (
    SELECT 1 FROM user_coupon uc WHERE uc.user_id = @student_id AND uc.coupon_id = coupon.id
  );

INSERT IGNORE INTO order_info (
    order_no, user_id, stall_id, total_amount, discount_amount, pay_amount, delivery_fee,
    pickup_code, status, delivery_type, rider_id, delivery_status, delivery_location, create_time
) VALUES
('CT20261123000001', @student_id, 2, 13.00, 0.00, 15.00, 2.00,
 NULL, 0, 1, NULL, 0, '北区宿舍 3 栋 301', '2026-11-23 10:00:00'),
('CT20261123000002', @student_id, 1, 12.00, 0.00, 14.00, 2.00,
 NULL, 1, 1, @rider_id, 2, '图书馆一层阅览区', '2026-11-23 09:30:00'),
('CT20261123000003', @student_id, 1, 13.00, 0.00, 13.00, 0.00,
 'A088', 0, 0, NULL, NULL, NULL, '2026-11-23 10:10:00');

SET @order_pending := (SELECT id FROM order_info WHERE order_no = 'CT20261123000001');
SET @order_delivered := (SELECT id FROM order_info WHERE order_no = 'CT20261123000002');
SET @order_pickup := (SELECT id FROM order_info WHERE order_no = 'CT20261123000003');

INSERT INTO order_item (order_id, dish_id, dish_name, price, quantity, limited)
SELECT @order_pending, id, '牛肉拉面', 13.00, 1, 0 FROM dish WHERE id = 8
  AND NOT EXISTS (SELECT 1 FROM order_item oi WHERE oi.order_id = @order_pending AND oi.dish_id = dish.id);

INSERT INTO order_item (order_id, dish_id, dish_name, price, quantity, limited)
SELECT @order_delivered, id, '宫保鸡丁', 12.00, 1, 0 FROM dish WHERE id = 1
  AND NOT EXISTS (SELECT 1 FROM order_item oi WHERE oi.order_id = @order_delivered AND oi.dish_id = dish.id);

INSERT INTO order_item (order_id, dish_id, dish_name, price, quantity, limited)
SELECT @order_pickup, id, '辣椒炒肉', 11.00, 1, 0 FROM dish WHERE id = 2
  AND NOT EXISTS (SELECT 1 FROM order_item oi WHERE oi.order_id = @order_pickup AND oi.dish_id = dish.id);

INSERT INTO order_item (order_id, dish_id, dish_name, price, quantity, limited)
SELECT @order_pickup, id, '米饭', 2.00, 1, 0 FROM dish WHERE id = 6
  AND NOT EXISTS (SELECT 1 FROM order_item oi WHERE oi.order_id = @order_pickup AND oi.dish_id = dish.id);

SET @student_recharge_logged := (
    SELECT COUNT(*) FROM wallet_record WHERE ref_order_no = 'CT202611230000R' AND type = 1
);

INSERT INTO wallet_record (user_id, type, amount, ref_order_no, create_time)
SELECT @student_id, 1, 100.00, 'CT202611230000R', '2026-11-23 08:50:00'
WHERE @student_recharge_logged = 0;

UPDATE `user` SET balance = balance + 100.00
WHERE username = 'student' AND @student_recharge_logged = 0;

SET @pending_charged := (
    SELECT COUNT(*) FROM wallet_record WHERE ref_order_no = 'CT20261123000001' AND type = 2
);

INSERT INTO wallet_record (user_id, type, amount, ref_order_no, create_time)
SELECT @student_id, 2, 15.00, 'CT20261123000001', '2026-11-23 10:00:00'
WHERE @pending_charged = 0;

UPDATE `user` SET balance = balance - 15.00
WHERE username = 'student' AND @pending_charged = 0;

SET @delivered_charged := (
    SELECT COUNT(*) FROM wallet_record WHERE ref_order_no = 'CT20261123000002' AND type = 2
);

INSERT INTO wallet_record (user_id, type, amount, ref_order_no, create_time)
SELECT @student_id, 2, 14.00, 'CT20261123000002', '2026-11-23 09:30:00'
WHERE @delivered_charged = 0;

UPDATE `user` SET balance = balance - 14.00
WHERE username = 'student' AND @delivered_charged = 0;

SET @pickup_charged := (
    SELECT COUNT(*) FROM wallet_record WHERE ref_order_no = 'CT20261123000003' AND type = 2
);

INSERT INTO wallet_record (user_id, type, amount, ref_order_no, create_time)
SELECT @student_id, 2, 13.00, 'CT20261123000003', '2026-11-23 10:10:00'
WHERE @pickup_charged = 0;

UPDATE `user` SET balance = balance - 13.00
WHERE username = 'student' AND @pickup_charged = 0;

SET @rider_settled := (
    SELECT COUNT(*) FROM wallet_record WHERE ref_order_no = 'CT20261123000002' AND type = 4
);

INSERT INTO wallet_record (user_id, type, amount, ref_order_no, create_time)
SELECT @rider_user_id, 4, 2.00, 'CT20261123000002', '2026-11-23 09:45:00'
WHERE @rider_settled = 0;

UPDATE `user` SET balance = balance + 2.00
WHERE username = 'rider1' AND @rider_settled = 0;

INSERT INTO sys_message (user_id, title, content, type, is_read, create_time)
SELECT @student_id, '订单已下单', '您的配送单 CT20261123000001 已提交，校园配送员即将抢单。', 1, 0, '2026-11-23 10:00:00'
WHERE NOT EXISTS (
    SELECT 1 FROM sys_message WHERE user_id = @student_id AND title = '订单已下单'
);

INSERT INTO sys_message (user_id, title, content, type, is_read, create_time)
SELECT @rider_user_id, '新的配送单', '抢单大厅新增配送单 CT20261123000001，送达地点：北区宿舍 3 栋 301。', 4, 0, '2026-11-23 10:00:00'
WHERE NOT EXISTS (
    SELECT 1 FROM sys_message WHERE user_id = @rider_user_id AND title = '新的配送单'
);

INSERT INTO sys_message (user_id, title, content, type, is_read, create_time)
SELECT @admin_id, '新投诉待处理', '学生提交了一笔菜品质量投诉，请在管理端及时处理。', 3, 0, '2026-11-23 10:30:00'
WHERE NOT EXISTS (
    SELECT 1 FROM sys_message WHERE user_id = @admin_id AND title = '新投诉待处理'
);

INSERT INTO complaint (
    order_id, student_user_id, stall_id, type, content, status, escalated, create_time
)
SELECT @order_pickup, @student_id, 1, 2, '餐品少了一份米饭，请核实。', 0, 0, '2026-11-23 10:30:00'
WHERE NOT EXISTS (SELECT 1 FROM complaint WHERE order_id = @order_pickup);
