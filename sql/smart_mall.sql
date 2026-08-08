-- ============================================================
-- smart-mall 商城数据库（第一阶段建表脚本）
-- MySQL 8.0 / InnoDB / utf8mb4
--
-- 约定：
-- 1. 所有主键为应用生成的雪花 ID（bigint），不使用自增
-- 2. 逻辑外键：不建立 MySQL Foreign Key 约束，仅通过索引维护关系
-- 3. 金额统一 decimal(10,2)，时间统一 datetime
-- 4. 所有表包含统一字段：id / create_time / update_time /
--    create_by / update_by / deleted
-- 5. 本脚本仅建表，不含任何初始化数据
-- ============================================================

SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS `smart_mall`
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_0900_ai_ci;

USE `smart_mall`;

-- ------------------------------------------------------------
-- 1. 用户表
-- ------------------------------------------------------------
CREATE TABLE `user` (
    `id`              bigint       NOT NULL COMMENT '主键（雪花ID）',
    `username`        varchar(32)  NOT NULL COMMENT '用户名',
    `password`        varchar(100) NOT NULL COMMENT '密码（BCrypt加密）',
    `nickname`        varchar(32)  DEFAULT NULL COMMENT '昵称',
    `phone`           varchar(20)  DEFAULT NULL COMMENT '手机号',
    `email`           varchar(64)  DEFAULT NULL COMMENT '邮箱',
    `avatar`          varchar(255) DEFAULT NULL COMMENT '头像URL',
    `gender`          tinyint      NOT NULL DEFAULT 0 COMMENT '性别：0-未知 1-男 2-女',
    `birthday`        datetime     DEFAULT NULL COMMENT '生日',
    `status`          tinyint      NOT NULL DEFAULT 1 COMMENT '状态：0-禁用 1-启用',
    `last_login_time` datetime     DEFAULT NULL COMMENT '最近登录时间',
    `create_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`       varchar(64)  DEFAULT NULL COMMENT '创建人',
    `update_by`       varchar(64)  DEFAULT NULL COMMENT '更新人',
    `deleted`         tinyint      NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    UNIQUE KEY `uk_phone` (`phone`),
    UNIQUE KEY `uk_email` (`email`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户表';

-- ------------------------------------------------------------
-- 2. 用户收货地址表
-- ------------------------------------------------------------
CREATE TABLE `user_address` (
    `id`              bigint       NOT NULL COMMENT '主键（雪花ID）',
    `user_id`         bigint       NOT NULL COMMENT '用户ID',
    `receiver_name`   varchar(32)  NOT NULL COMMENT '收货人姓名',
    `receiver_phone`  varchar(20)  NOT NULL COMMENT '收货人电话',
    `province`        varchar(32)  NOT NULL COMMENT '省',
    `city`            varchar(32)  NOT NULL COMMENT '市',
    `district`        varchar(32)  NOT NULL COMMENT '区/县',
    `detail_address`  varchar(255) NOT NULL COMMENT '详细地址',
    `postal_code`     varchar(10)  DEFAULT NULL COMMENT '邮政编码',
    `tag`             varchar(16)  DEFAULT NULL COMMENT '标签（家/公司等）',
    `is_default`      tinyint      NOT NULL DEFAULT 0 COMMENT '是否默认地址：0-否 1-是',
    `create_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`       varchar(64)  DEFAULT NULL COMMENT '创建人',
    `update_by`       varchar(64)  DEFAULT NULL COMMENT '更新人',
    `deleted`         tinyint      NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户收货地址表';

-- ------------------------------------------------------------
-- 3. 商品分类表（树形，自关联）
-- ------------------------------------------------------------
CREATE TABLE `category` (
    `id`          bigint       NOT NULL COMMENT '主键（雪花ID）',
    `parent_id`   bigint       NOT NULL DEFAULT 0 COMMENT '父分类ID，0-顶级分类',
    `name`        varchar(32)  NOT NULL COMMENT '分类名称',
    `icon`        varchar(255) DEFAULT NULL COMMENT '分类图标',
    `sort_order`  int          NOT NULL DEFAULT 0 COMMENT '排序值（越小越靠前）',
    `status`      tinyint      NOT NULL DEFAULT 1 COMMENT '状态：0-禁用 1-启用',
    `create_time` datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`   varchar(64)  DEFAULT NULL COMMENT '创建人',
    `update_by`   varchar(64)  DEFAULT NULL COMMENT '更新人',
    `deleted`     tinyint      NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_parent_name` (`parent_id`, `name`),
    KEY `idx_parent_id` (`parent_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '商品分类表';

-- ------------------------------------------------------------
-- 4. 品牌表
-- ------------------------------------------------------------
CREATE TABLE `brand` (
    `id`          bigint       NOT NULL COMMENT '主键（雪花ID）',
    `name`        varchar(32)  NOT NULL COMMENT '品牌名称',
    `logo`        varchar(255) DEFAULT NULL COMMENT '品牌LOGO',
    `description` varchar(255) DEFAULT NULL COMMENT '品牌描述',
    `sort_order`  int          NOT NULL DEFAULT 0 COMMENT '排序值（越小越靠前）',
    `status`      tinyint      NOT NULL DEFAULT 1 COMMENT '状态：0-禁用 1-启用',
    `create_time` datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`   varchar(64)  DEFAULT NULL COMMENT '创建人',
    `update_by`   varchar(64)  DEFAULT NULL COMMENT '更新人',
    `deleted`     tinyint      NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_name` (`name`),
    KEY `idx_status` (`status`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '品牌表';

-- ------------------------------------------------------------
-- 5. 商品表
-- ------------------------------------------------------------
CREATE TABLE `product` (
    `id`            bigint       NOT NULL COMMENT '主键（雪花ID）',
    `category_id`   bigint       NOT NULL COMMENT '分类ID',
    `brand_id`      bigint       DEFAULT NULL COMMENT '品牌ID',
    `name`          varchar(128) NOT NULL COMMENT '商品名称',
    `subtitle`      varchar(255) DEFAULT NULL COMMENT '副标题/卖点',
    `main_image`    varchar(255) DEFAULT NULL COMMENT '主图URL',
    `detail`        longtext     COMMENT '商品详情（富文本/HTML）',
    `status`        tinyint      NOT NULL DEFAULT 0 COMMENT '状态：0-下架 1-上架 2-草稿',
    `is_hot`        tinyint      NOT NULL DEFAULT 0 COMMENT '是否热门：0-否 1-是',
    `is_new`        tinyint      NOT NULL DEFAULT 0 COMMENT '是否新品：0-否 1-是',
    `is_recommend`  tinyint      NOT NULL DEFAULT 0 COMMENT '是否推荐：0-否 1-是',
    `sales`         int          NOT NULL DEFAULT 0 COMMENT '销量',
    `create_time`   datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`     varchar(64)  DEFAULT NULL COMMENT '创建人',
    `update_by`     varchar(64)  DEFAULT NULL COMMENT '更新人',
    `deleted`       tinyint      NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_category_id` (`category_id`),
    KEY `idx_brand_id` (`brand_id`),
    KEY `idx_status` (`status`),
    KEY `idx_create_time` (`create_time`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '商品表';

-- ------------------------------------------------------------
-- 6. 商品SKU表
-- ------------------------------------------------------------
CREATE TABLE `product_sku` (
    `id`             bigint        NOT NULL COMMENT '主键（雪花ID）',
    `product_id`     bigint        NOT NULL COMMENT '商品ID',
    `sku_code`       varchar(64)   NOT NULL COMMENT 'SKU编码',
    `name`           varchar(128)  NOT NULL COMMENT 'SKU标题',
    `specs`          varchar(255)  DEFAULT NULL COMMENT '规格（JSON串，如 {"颜色":"黑色","内存":"128G"}）',
    `price`          decimal(10,2) NOT NULL COMMENT '销售价',
    `original_price` decimal(10,2) DEFAULT NULL COMMENT '划线价/原价',
    `stock`          int           NOT NULL DEFAULT 0 COMMENT '库存',
    `lock_stock`     int           NOT NULL DEFAULT 0 COMMENT '锁定库存（下单未支付占用）',
    `image`          varchar(255)  DEFAULT NULL COMMENT 'SKU图片URL',
    `status`         tinyint       NOT NULL DEFAULT 1 COMMENT '状态：0-停售 1-在售',
    `version`        int           NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
    `create_time`    datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`    datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`      varchar(64)   DEFAULT NULL COMMENT '创建人',
    `update_by`      varchar(64)   DEFAULT NULL COMMENT '更新人',
    `deleted`        tinyint       NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_sku_code` (`sku_code`),
    KEY `idx_product_id` (`product_id`),
    KEY `idx_status` (`status`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '商品SKU表';

-- ------------------------------------------------------------
-- 7. 商品图片表
-- ------------------------------------------------------------
CREATE TABLE `product_image` (
    `id`          bigint       NOT NULL COMMENT '主键（雪花ID）',
    `product_id`  bigint       NOT NULL COMMENT '商品ID',
    `sku_id`      bigint       DEFAULT NULL COMMENT 'SKUID（NULL-商品级图片）',
    `type`        tinyint      NOT NULL DEFAULT 1 COMMENT '类型：1-主图 2-轮播图 3-详情图',
    `image_url`   varchar(255) NOT NULL COMMENT '图片URL',
    `sort_order`  int          NOT NULL DEFAULT 0 COMMENT '排序值（越小越靠前）',
    `create_time` datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`   varchar(64)  DEFAULT NULL COMMENT '创建人',
    `update_by`   varchar(64)  DEFAULT NULL COMMENT '更新人',
    `deleted`     tinyint      NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_product_id` (`product_id`),
    KEY `idx_sku_id` (`sku_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '商品图片表';

-- ------------------------------------------------------------
-- 8. 购物车表
-- ------------------------------------------------------------
CREATE TABLE `cart` (
    `id`          bigint   NOT NULL COMMENT '主键（雪花ID）',
    `user_id`     bigint   NOT NULL COMMENT '用户ID',
    `sku_id`      bigint   NOT NULL COMMENT 'SKUID',
    `quantity`    int      NOT NULL DEFAULT 1 COMMENT '数量',
    `checked`     tinyint  NOT NULL DEFAULT 1 COMMENT '是否勾选：0-否 1-是',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`   varchar(64) DEFAULT NULL COMMENT '创建人',
    `update_by`   varchar(64) DEFAULT NULL COMMENT '更新人',
    `deleted`     tinyint  NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_sku` (`user_id`, `sku_id`),
    KEY `idx_sku_id` (`sku_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '购物车表';

-- ------------------------------------------------------------
-- 9. 订单表
-- ------------------------------------------------------------
CREATE TABLE `orders` (
    `id`               bigint        NOT NULL COMMENT '主键（雪花ID）',
    `order_no`         varchar(32)   NOT NULL COMMENT '订单号',
    `user_id`          bigint        NOT NULL COMMENT '用户ID',
    `user_coupon_id`   bigint        DEFAULT NULL COMMENT '使用的用户优惠券ID',
    `total_amount`     decimal(10,2) NOT NULL DEFAULT 0.00 COMMENT '商品总额',
    `discount_amount`  decimal(10,2) NOT NULL DEFAULT 0.00 COMMENT '优惠金额',
    `freight_amount`   decimal(10,2) NOT NULL DEFAULT 0.00 COMMENT '运费',
    `pay_amount`       decimal(10,2) NOT NULL DEFAULT 0.00 COMMENT '实付金额',
    `status`           tinyint       NOT NULL DEFAULT 0 COMMENT '状态：0-待支付 1-待发货 2-已发货 3-已完成 4-已取消 5-已关闭',
    `pay_type`         tinyint       DEFAULT NULL COMMENT '支付方式：1-微信 2-支付宝',
    `pay_time`         datetime      DEFAULT NULL COMMENT '支付时间',
    `delivery_time`    datetime      DEFAULT NULL COMMENT '发货时间',
    `finish_time`      datetime      DEFAULT NULL COMMENT '完成时间',
    `receiver_name`    varchar(32)   NOT NULL COMMENT '收货人姓名（下单快照）',
    `receiver_phone`   varchar(20)   NOT NULL COMMENT '收货人电话（下单快照）',
    `receiver_address` varchar(255)  NOT NULL COMMENT '收货地址（下单快照）',
    `remark`           varchar(255)  DEFAULT NULL COMMENT '订单备注',
    `create_time`      datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`      datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`        varchar(64)   DEFAULT NULL COMMENT '创建人',
    `update_by`        varchar(64)   DEFAULT NULL COMMENT '更新人',
    `deleted`          tinyint       NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_status` (`status`),
    KEY `idx_create_time` (`create_time`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '订单表';

-- ------------------------------------------------------------
-- 10. 订单商品明细表
-- ------------------------------------------------------------
CREATE TABLE `order_item` (
    `id`           bigint        NOT NULL COMMENT '主键（雪花ID）',
    `order_id`     bigint        NOT NULL COMMENT '订单ID',
    `sku_id`       bigint        NOT NULL COMMENT 'SKUID',
    `product_name` varchar(128)  NOT NULL COMMENT '商品名称（下单快照）',
    `sku_name`     varchar(128)  NOT NULL COMMENT 'SKU标题（下单快照）',
    `specs`        varchar(255)  DEFAULT NULL COMMENT '规格快照（JSON串）',
    `image`        varchar(255)  DEFAULT NULL COMMENT '商品图片快照',
    `price`        decimal(10,2) NOT NULL COMMENT '成交单价（下单快照）',
    `quantity`     int           NOT NULL COMMENT '购买数量',
    `total_amount` decimal(10,2) NOT NULL COMMENT '小计金额',
    `create_time`  datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`  datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`    varchar(64)   DEFAULT NULL COMMENT '创建人',
    `update_by`    varchar(64)   DEFAULT NULL COMMENT '更新人',
    `deleted`      tinyint       NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_sku_id` (`sku_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '订单商品明细表';

-- ------------------------------------------------------------
-- 11. 支付记录表
-- ------------------------------------------------------------
CREATE TABLE `payment` (
    `id`             bigint        NOT NULL COMMENT '主键（雪花ID）',
    `payment_no`     varchar(64)   NOT NULL COMMENT '内部支付流水号',
    `order_id`       bigint        NOT NULL COMMENT '订单ID',
    `pay_type`       tinyint       NOT NULL COMMENT '支付方式：1-微信 2-支付宝',
    `amount`         decimal(10,2) NOT NULL COMMENT '支付金额',
    `status`         tinyint       NOT NULL DEFAULT 0 COMMENT '状态：0-待支付 1-支付成功 2-支付失败 3-已退款',
    `transaction_id` varchar(64)   DEFAULT NULL COMMENT '第三方交易号',
    `pay_time`       datetime      DEFAULT NULL COMMENT '支付时间',
    `error_message`  varchar(255)  DEFAULT NULL COMMENT '失败原因',
    `create_time`    datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`    datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`      varchar(64)   DEFAULT NULL COMMENT '创建人',
    `update_by`      varchar(64)   DEFAULT NULL COMMENT '更新人',
    `deleted`        tinyint       NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_payment_no` (`payment_no`),
    UNIQUE KEY `uk_transaction_id` (`transaction_id`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_status` (`status`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '支付记录表';

-- ------------------------------------------------------------
-- 12. 商品收藏表
-- ------------------------------------------------------------
CREATE TABLE `favorite` (
    `id`          bigint   NOT NULL COMMENT '主键（雪花ID）',
    `user_id`     bigint   NOT NULL COMMENT '用户ID',
    `product_id`  bigint   NOT NULL COMMENT '商品ID',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`   varchar(64) DEFAULT NULL COMMENT '创建人',
    `update_by`   varchar(64) DEFAULT NULL COMMENT '更新人',
    `deleted`     tinyint  NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_product` (`user_id`, `product_id`),
    KEY `idx_product_id` (`product_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '商品收藏表';

-- ------------------------------------------------------------
-- 13. 浏览记录表
-- ------------------------------------------------------------
CREATE TABLE `browse_history` (
    `id`          bigint   NOT NULL COMMENT '主键（雪花ID）',
    `user_id`     bigint   NOT NULL COMMENT '用户ID',
    `product_id`  bigint   NOT NULL COMMENT '商品ID',
    `browse_time` datetime NOT NULL COMMENT '浏览时间（重复浏览时更新）',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`   varchar(64) DEFAULT NULL COMMENT '创建人',
    `update_by`   varchar(64) DEFAULT NULL COMMENT '更新人',
    `deleted`     tinyint  NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_product` (`user_id`, `product_id`),
    KEY `idx_product_id` (`product_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '浏览记录表';

-- ------------------------------------------------------------
-- 14. 优惠券表
-- ------------------------------------------------------------
CREATE TABLE `coupon` (
    `id`             bigint        NOT NULL COMMENT '主键（雪花ID）',
    `name`           varchar(64)   NOT NULL COMMENT '优惠券名称',
    `type`           tinyint       NOT NULL DEFAULT 1 COMMENT '类型：1-满减券 2-折扣券 3-无门槛券',
    `amount`         decimal(10,2) DEFAULT NULL COMMENT '减免金额（满减/无门槛券）',
    `discount`       decimal(10,2) DEFAULT NULL COMMENT '折扣（如 8.80 表示 8.8 折）',
    `min_amount`     decimal(10,2) NOT NULL DEFAULT 0.00 COMMENT '使用门槛金额（0-无门槛）',
    `total_count`    int           NOT NULL COMMENT '发行总量',
    `per_user_limit` int           NOT NULL DEFAULT 1 COMMENT '每人限领数量',
    `start_time`     datetime      NOT NULL COMMENT '生效时间',
    `end_time`       datetime      NOT NULL COMMENT '失效时间',
    `scope_type`     tinyint       NOT NULL DEFAULT 1 COMMENT '适用范围：1-全场 2-指定分类 3-指定商品',
    `status`         tinyint       NOT NULL DEFAULT 0 COMMENT '状态：0-未发布 1-已发布 2-已失效',
    `create_time`    datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`    datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`      varchar(64)   DEFAULT NULL COMMENT '创建人',
    `update_by`      varchar(64)   DEFAULT NULL COMMENT '更新人',
    `deleted`        tinyint       NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_status` (`status`),
    KEY `idx_end_time` (`end_time`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '优惠券表';

-- ------------------------------------------------------------
-- 15. 用户优惠券表
-- ------------------------------------------------------------
CREATE TABLE `user_coupon` (
    `id`          bigint   NOT NULL COMMENT '主键（雪花ID）',
    `user_id`     bigint   NOT NULL COMMENT '用户ID',
    `coupon_id`   bigint   NOT NULL COMMENT '优惠券ID',
    `status`      tinyint  NOT NULL DEFAULT 0 COMMENT '状态：0-未使用 1-已使用 2-已过期',
    `used_time`   datetime DEFAULT NULL COMMENT '使用时间',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`   varchar(64) DEFAULT NULL COMMENT '创建人',
    `update_by`   varchar(64) DEFAULT NULL COMMENT '更新人',
    `deleted`     tinyint  NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_coupon_id` (`coupon_id`),
    KEY `idx_status` (`status`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户优惠券表';

-- ------------------------------------------------------------
-- 16. 轮播图表
-- ------------------------------------------------------------
CREATE TABLE `banner` (
    `id`          bigint       NOT NULL COMMENT '主键（雪花ID）',
    `title`       varchar(64)  DEFAULT NULL COMMENT '轮播图标题',
    `image_url`   varchar(255) NOT NULL COMMENT '图片URL',
    `link_url`    varchar(255) DEFAULT NULL COMMENT '跳转链接',
    `sort_order`  int          NOT NULL DEFAULT 0 COMMENT '排序值（越小越靠前）',
    `start_time`  datetime     DEFAULT NULL COMMENT '上架时间',
    `end_time`    datetime     DEFAULT NULL COMMENT '下架时间',
    `status`      tinyint      NOT NULL DEFAULT 1 COMMENT '状态：0-下线 1-上线',
    `create_time` datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`   varchar(64)  DEFAULT NULL COMMENT '创建人',
    `update_by`   varchar(64)  DEFAULT NULL COMMENT '更新人',
    `deleted`     tinyint      NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_status` (`status`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '轮播图表';

-- ------------------------------------------------------------
-- 17. 公告表
-- ------------------------------------------------------------
CREATE TABLE `notice` (
    `id`           bigint       NOT NULL COMMENT '主键（雪花ID）',
    `title`        varchar(128) NOT NULL COMMENT '公告标题',
    `content`      text         NOT NULL COMMENT '公告内容',
    `type`         tinyint      NOT NULL DEFAULT 1 COMMENT '类型：1-系统公告 2-活动公告',
    `status`       tinyint      NOT NULL DEFAULT 0 COMMENT '状态：0-草稿 1-已发布',
    `publish_time` datetime     DEFAULT NULL COMMENT '发布时间',
    `create_time`  datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`  datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`    varchar(64)  DEFAULT NULL COMMENT '创建人',
    `update_by`    varchar(64)  DEFAULT NULL COMMENT '更新人',
    `deleted`      tinyint      NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_status` (`status`),
    KEY `idx_publish_time` (`publish_time`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '公告表';

-- ------------------------------------------------------------
-- 18. 管理员表
-- ------------------------------------------------------------
CREATE TABLE `admin_user` (
    `id`              bigint       NOT NULL COMMENT '主键（雪花ID）',
    `username`        varchar(32)  NOT NULL COMMENT '管理员用户名',
    `password`        varchar(100) NOT NULL COMMENT '密码（BCrypt加密）',
    `real_name`       varchar(32)  DEFAULT NULL COMMENT '真实姓名',
    `phone`           varchar(20)  DEFAULT NULL COMMENT '手机号',
    `email`           varchar(64)  DEFAULT NULL COMMENT '邮箱',
    `avatar`          varchar(255) DEFAULT NULL COMMENT '头像URL',
    `status`          tinyint      NOT NULL DEFAULT 1 COMMENT '状态：0-禁用 1-启用',
    `last_login_time` datetime     DEFAULT NULL COMMENT '最近登录时间',
    `create_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`       varchar(64)  DEFAULT NULL COMMENT '创建人',
    `update_by`       varchar(64)  DEFAULT NULL COMMENT '更新人',
    `deleted`         tinyint      NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    UNIQUE KEY `uk_phone` (`phone`),
    KEY `idx_status` (`status`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '管理员表';

-- ------------------------------------------------------------
-- 19. 角色表
-- ------------------------------------------------------------
CREATE TABLE `role` (
    `id`          bigint       NOT NULL COMMENT '主键（雪花ID）',
    `code`        varchar(32)  NOT NULL COMMENT '角色编码（如 SUPER_ADMIN）',
    `name`        varchar(32)  NOT NULL COMMENT '角色名称',
    `description` varchar(255) DEFAULT NULL COMMENT '角色描述',
    `status`      tinyint      NOT NULL DEFAULT 1 COMMENT '状态：0-禁用 1-启用',
    `create_time` datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`   varchar(64)  DEFAULT NULL COMMENT '创建人',
    `update_by`   varchar(64)  DEFAULT NULL COMMENT '更新人',
    `deleted`     tinyint      NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_code` (`code`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '角色表';

-- ------------------------------------------------------------
-- 20. 权限表（菜单/接口权限树）
-- ------------------------------------------------------------
CREATE TABLE `permission` (
    `id`          bigint       NOT NULL COMMENT '主键（雪花ID）',
    `parent_id`   bigint       NOT NULL DEFAULT 0 COMMENT '父权限ID，0-顶级',
    `code`        varchar(64)  NOT NULL COMMENT '权限标识（如 product:create）',
    `name`        varchar(64)  NOT NULL COMMENT '权限名称',
    `type`        tinyint      NOT NULL DEFAULT 1 COMMENT '类型：1-菜单 2-按钮/接口',
    `path`        varchar(128) DEFAULT NULL COMMENT '路由/接口路径',
    `sort_order`  int          NOT NULL DEFAULT 0 COMMENT '排序值（越小越靠前）',
    `status`      tinyint      NOT NULL DEFAULT 1 COMMENT '状态：0-禁用 1-启用',
    `create_time` datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`   varchar(64)  DEFAULT NULL COMMENT '创建人',
    `update_by`   varchar(64)  DEFAULT NULL COMMENT '更新人',
    `deleted`     tinyint      NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_code` (`code`),
    KEY `idx_parent_id` (`parent_id`),
    KEY `idx_type` (`type`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '权限表';

-- ------------------------------------------------------------
-- 21. 角色权限关联表
-- ------------------------------------------------------------
CREATE TABLE `role_permission` (
    `id`            bigint   NOT NULL COMMENT '主键（雪花ID）',
    `role_id`       bigint   NOT NULL COMMENT '角色ID',
    `permission_id` bigint   NOT NULL COMMENT '权限ID',
    `create_time`   datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`     varchar(64) DEFAULT NULL COMMENT '创建人',
    `update_by`     varchar(64) DEFAULT NULL COMMENT '更新人',
    `deleted`       tinyint  NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_permission` (`role_id`, `permission_id`),
    KEY `idx_permission_id` (`permission_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '角色权限关联表';

-- ------------------------------------------------------------
-- 22. 管理员角色关联表
-- ------------------------------------------------------------
CREATE TABLE `admin_role` (
    `id`            bigint   NOT NULL COMMENT '主键（雪花ID）',
    `admin_user_id` bigint   NOT NULL COMMENT '管理员ID',
    `role_id`       bigint   NOT NULL COMMENT '角色ID',
    `create_time`   datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`     varchar(64) DEFAULT NULL COMMENT '创建人',
    `update_by`     varchar(64) DEFAULT NULL COMMENT '更新人',
    `deleted`       tinyint  NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_admin_role` (`admin_user_id`, `role_id`),
    KEY `idx_role_id` (`role_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '管理员角色关联表';

-- ------------------------------------------------------------
-- 23. AI聊天记录表
-- ------------------------------------------------------------
CREATE TABLE `ai_chat` (
    `id`          bigint      NOT NULL COMMENT '主键（雪花ID）',
    `user_id`     bigint      DEFAULT NULL COMMENT '用户ID（未登录可为空）',
    `session_id`  varchar(64) NOT NULL COMMENT '会话ID',
    `role`        tinyint     NOT NULL COMMENT '角色：1-用户 2-AI',
    `content`     text        NOT NULL COMMENT '对话内容',
    `model`       varchar(32) DEFAULT NULL COMMENT 'AI模型名称',
    `prompt_tokens`     int DEFAULT NULL COMMENT '输入Token数',
    `completion_tokens` int DEFAULT NULL COMMENT '输出Token数',
    `create_time` datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`   varchar(64) DEFAULT NULL COMMENT '创建人',
    `update_by`   varchar(64) DEFAULT NULL COMMENT '更新人',
    `deleted`     tinyint     NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_session_id` (`session_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'AI聊天记录表';

-- ------------------------------------------------------------
-- 24. AI提示词配置表
-- ------------------------------------------------------------
CREATE TABLE `ai_prompt` (
    `id`          bigint       NOT NULL COMMENT '主键（雪花ID）',
    `code`        varchar(64)  NOT NULL COMMENT '提示词标识（如 CUSTOMER_SERVICE、SHOPPING_GUIDE、AFTER_SALE）',
    `name`        varchar(64)  NOT NULL COMMENT '提示词名称（如 客服Prompt）',
    `content`     text         NOT NULL COMMENT '提示词内容',
    `description` varchar(255) DEFAULT NULL COMMENT '用途说明',
    `version`     int          NOT NULL DEFAULT 1 COMMENT '版本号（修改后自增）',
    `status`      tinyint      NOT NULL DEFAULT 1 COMMENT '状态：0-禁用 1-启用',
    `create_time` datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`   varchar(64)  DEFAULT NULL COMMENT '创建人',
    `update_by`   varchar(64)  DEFAULT NULL COMMENT '更新人',
    `deleted`     tinyint      NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_code` (`code`),
    KEY `idx_status` (`status`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'AI提示词配置表';

-- ------------------------------------------------------------
-- 25. AI模型配置表
-- ------------------------------------------------------------
CREATE TABLE `ai_model` (
    `id`          bigint       NOT NULL COMMENT '主键（雪花ID）',
    `code`        varchar(32)  NOT NULL COMMENT '模型编码（如 DEEPSEEK、OPENAI、CLAUDE、GEMINI）',
    `name`        varchar(64)  NOT NULL COMMENT '模型名称（展示用）',
    `model_name`  varchar(64)  NOT NULL COMMENT '实际模型标识（如 deepseek-chat、gpt-4o）',
    `base_url`    varchar(255) DEFAULT NULL COMMENT 'API 地址',
    `api_key`     varchar(255) DEFAULT NULL COMMENT 'API 密钥（建议加密存储或密钥管理注入）',
    `is_default`  tinyint      NOT NULL DEFAULT 0 COMMENT '是否默认模型：0-否 1-是（应用层保证仅一个默认）',
    `sort_order`  int          NOT NULL DEFAULT 0 COMMENT '排序值（越小越靠前）',
    `status`      tinyint      NOT NULL DEFAULT 1 COMMENT '状态：0-禁用 1-启用',
    `create_time` datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`   varchar(64)  DEFAULT NULL COMMENT '创建人',
    `update_by`   varchar(64)  DEFAULT NULL COMMENT '更新人',
    `deleted`     tinyint      NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_code` (`code`),
    KEY `idx_status` (`status`),
    KEY `idx_is_default` (`is_default`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'AI模型配置表';

-- ------------------------------------------------------------
-- 26. 登录日志表
-- ------------------------------------------------------------
CREATE TABLE `login_log` (
    `id`          bigint       NOT NULL COMMENT '主键（雪花ID）',
    `user_id`     bigint       DEFAULT NULL COMMENT '用户ID（登录失败且用户不存在时为空）',
    `username`    varchar(64)  NOT NULL COMMENT '登录用户名',
    `login_type`  tinyint      NOT NULL DEFAULT 1 COMMENT '登录方式：1-密码登录',
    `ip`          varchar(64)  DEFAULT NULL COMMENT '登录IP',
    `user_agent`  varchar(255) DEFAULT NULL COMMENT 'User-Agent',
    `status`      tinyint      NOT NULL DEFAULT 0 COMMENT '状态：0-失败 1-成功',
    `message`     varchar(255) DEFAULT NULL COMMENT '结果描述',
    `login_time`  datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '登录时间',
    `create_time` datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`   varchar(64)  DEFAULT NULL COMMENT '创建人',
    `update_by`   varchar(64)  DEFAULT NULL COMMENT '更新人',
    `deleted`     tinyint      NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_login_time` (`login_time`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '登录日志表';
