ALTER TABLE `product`
    ADD COLUMN `sales` int NOT NULL DEFAULT 0 COMMENT '销量' AFTER `is_recommend`;
