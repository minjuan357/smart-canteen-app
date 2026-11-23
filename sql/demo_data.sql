SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

INSERT IGNORE INTO `canteen` (`id`, `name`, `status`) VALUES
(9001, '第一食堂', 1),
(9002, '第二食堂', 1);

INSERT IGNORE INTO `stall` (`id`, `name`, `canteen_id`, `status`) VALUES
(9001, '风味小吃窗口', 9001, 1),
(9002, '套餐窗口', 9002, 1);

INSERT IGNORE INTO `dish_category` (`id`, `name`, `canteen_id`, `status`) VALUES
(9001, '热销主食', 9001, 1),
(9002, '营养套餐', 9002, 1);

INSERT IGNORE INTO `dish` (`id`, `stall_id`, `canteen_id`, `category_id`, `name`, `description`, `price`, `image`, `daily_stock`, `is_limited`, `sale_count`, `status`, `avg_score`) VALUES
(9001, 9001, 9001, 9001, '香辣鸡腿堡', '现烤鸡腿堡，微辣', 12.00, '/images/dish-9001.jpg', 50, 1, 128, 1, 4.8),
(9002, 9001, 9001, 9001, '番茄鸡蛋面', '酸甜开胃，含鸡蛋', 10.00, '/images/dish-9002.jpg', 80, 1, 96, 1, 4.6),
(9003, 9002, 9002, 9002, '红烧肉套餐', '红烧肉、青菜、米饭', 18.00, '/images/dish-9003.jpg', 30, 1, 75, 1, 4.9),
(9004, 9002, 9002, 9002, '清蒸鱼套餐', '清蒸鱼、青菜、米饭', 20.00, '/images/dish-9004.jpg', 20, 1, 42, 1, 4.7);

INSERT IGNORE INTO `user` (`id`, `username`, `password`, `nickname`, `phone`, `role`, `status`) VALUES
(9001, 'demo_student', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '演示学生', '13800009001', 'STUDENT', 1),
(9002, 'demo_merchant', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '演示商家', '13800009002', 'MERCHANT', 1),
(9003, 'demo_admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '演示管理员', '13800009003', 'ADMIN', 1),
(9004, 'demo_rider', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '演示配送员', '13800009004', 'RIDER', 1);

INSERT IGNORE INTO `rider` (`id`, `user_id`, `name`, `phone`, `status`, `create_time`) VALUES
(9001, 9004, '演示配送员', '13800009004', 1, '2026-11-23 09:00:00');

INSERT IGNORE INTO `wallet` (`id`, `user_id`, `balance`) VALUES
(9001, 9001, 100.00),
(9002, 9002, 0.00),
(9003, 9003, 0.00),
(9004, 9004, 20.00);

INSERT IGNORE INTO `wallet_record` (`id`, `user_id`, `amount`, `type`, `description`, `create_time`) VALUES
(9001, 9001, 100.00, 1, '演示充值', '2026-11-23 09:05:00'),
(9002, 9004, 2.00, 4, '跑腿费结算', '2026-11-23 09:30:00');

INSERT IGNORE INTO `coupon` (`id`, `name`, `amount`, `min_amount`, `total`, `received`, `status`, `expire_time`) VALUES
(9001, '新生优惠券', 3.00, 20.00, 100, 1, 1, '2026-12-31 23:59:59');

INSERT IGNORE INTO `user_coupon` (`id`, `user_id`, `coupon_id`, `status`, `receive_time`) VALUES
(9001, 9001, 9001, 0, '2026-11-23 09:10:00');

INSERT IGNORE INTO `orders` (`id`, `order_no`, `user_id`, `stall_id`, `total_amount`, `discount_amount`, `pay_amount`, `delivery_fee`, `pickup_code`, `delivery_location`, `status`, `delivery_type`, `rider_id`, `delivery_status`, `create_time`) VALUES
(9101, 'DEMO202611230001', 9001, 9001, 12.00, 0.00, 14.00, 2.00, NULL, '北区宿舍3栋', 0, 1, NULL, 0, '2026-11-23 10:00:00'),
(9102, 'DEMO202611230002', 9001, 9002, 18.00, 0.00, 20.00, 2.00, NULL, '图书馆一层', 1, 1, 9001, 2, '2026-11-23 10:05:00'),
(9103, 'DEMO202611230003', 9001, 9001, 10.00, 0.00, 10.00, 0.00, 'A088', NULL, 0, 0, NULL, NULL, '2026-11-23 10:10:00');

INSERT IGNORE INTO `order_item` (`id`, `order_id`, `dish_id`, `dish_name`, `image`, `price`, `quantity`) VALUES
(9201, 9101, 9001, '香辣鸡腿堡', '/images/dish-9001.jpg', 12.00, 1),
(9202, 9102, 9003, '红烧肉套餐', '/images/dish-9003.jpg', 18.00, 1),
(9203, 9103, 9002, '番茄鸡蛋面', '/images/dish-9002.jpg', 10.00, 1);

SET FOREIGN_KEY_CHECKS = 1;
