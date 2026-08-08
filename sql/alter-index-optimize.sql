-- SQL 优化：订单列表高频查询组合索引（用户 + 状态 + 时间）
ALTER TABLE `orders` ADD INDEX `idx_user_status_time` (`user_id`, `status`, `create_time`);
