# smart-mall 数据库设计（第一阶段）

> 配套建表脚本：[`sql/smart_mall.sql`](../sql/smart_mall.sql)
>
> 版本：v1.2（新增 ai_prompt、ai_model、login_log）｜ 数据库：MySQL 8.0 ｜ 字符集：utf8mb4 ｜ 存储引擎：InnoDB

## 0. 设计约定

### 0.1 设计原则

- 严格遵循**第三范式（3NF）**：消除部分依赖与传递依赖，单值字段、主键单一、非主属性不依赖其他非主属性；
- 少量「下单快照」字段（订单收货信息、商品名称/价格等）属于**历史事实记录**，用于还原下单时刻的真实数据，不属于范式层面的冗余，是企业商城的必要设计；
- 全库使用**逻辑外键**，不建 MySQL `FOREIGN KEY` 约束，关系一致性由应用层保证（便于分库分表与逻辑删除）；
- 商品价格只存在于 `product_sku`，商品销量等聚合指标通过查询计算，不在业务表冗余（避免违反 3NF）。

### 0.2 统一字段（所有表必须包含）

| 字段 | 类型 | 空 | 默认值 | 说明 |
| --- | --- | --- | --- | --- |
| `id` | bigint | 否 | - | 主键，应用生成的**雪花 ID**，不使用自增 |
| `create_time` | datetime | 否 | CURRENT_TIMESTAMP | 创建时间 |
| `update_time` | datetime | 否 | CURRENT_TIMESTAMP ON UPDATE | 更新时间 |
| `create_by` | varchar(64) | 是 | NULL | 创建人（用户名/管理员名） |
| `update_by` | varchar(64) | 是 | NULL | 更新人 |
| `deleted` | tinyint | 否 | 0 | 逻辑删除：0-未删除 1-已删除 |

### 0.3 命名与类型规范

- 表名、字段名使用小写 `snake_case`；
- 索引命名：唯一索引 `uk_xxx`，普通索引 `idx_xxx`；
- 金额一律 `decimal(10,2)`，**禁止 float/double**；
- 时间一律 `datetime`；
- 状态类字段一律 `tinyint` 并加注释说明取值范围。

### 0.4 表清单（26 张，按业务域划分）

| 业务域 | 表 |
| --- | --- |
| 用户域 | user、user_address、favorite、browse_history、login_log |
| 商品域 | category、brand、product、product_sku、product_image |
| 交易域 | cart、orders、order_item、payment、coupon、user_coupon |
| 运营域 | banner、notice |
| 权限域 | admin_user、role、permission、role_permission、admin_role |
| AI 域 | ai_chat、ai_prompt、ai_model |

---

## 1. ① ER 关系说明

```mermaid
erDiagram
    USER ||--o{ USER_ADDRESS : "拥有收货地址"
    USER ||--o{ CART : "购物车"
    USER ||--o{ FAVORITE : "收藏商品"
    USER ||--o{ BROWSE_HISTORY : "浏览记录"
    USER ||--o{ ORDERS : "提交订单"
    USER ||--o{ USER_COUPON : "领取优惠券"
    USER ||--o{ AI_CHAT : "AI 对话"

    CATEGORY ||--o{ PRODUCT : "分类下商品"
    BRAND ||--o{ PRODUCT : "品牌下商品"
    PRODUCT ||--o{ PRODUCT_SKU : "包含SKU"
    PRODUCT ||--o{ PRODUCT_IMAGE : "商品图片"
    PRODUCT_SKU ||--o{ PRODUCT_IMAGE : "SKU图片"
    PRODUCT ||--o{ FAVORITE : "被收藏"
    PRODUCT ||--o{ BROWSE_HISTORY : "被浏览"
    PRODUCT_SKU ||--o{ CART : "加入购物车"

    ORDERS ||--o{ ORDER_ITEM : "包含明细"
    PRODUCT_SKU ||--o{ ORDER_ITEM : "被购买"
    ORDERS ||--o{ PAYMENT : "支付记录"
    COUPON ||--o{ USER_COUPON : "发放实例"
    USER_COUPON ||--o{ ORDERS : "订单使用"

    ADMIN_USER ||--o{ ADMIN_ROLE : "分配角色"
    ROLE ||--o{ ADMIN_ROLE : "被分配"
    ROLE ||--o{ ROLE_PERMISSION : "绑定权限"
    PERMISSION ||--o{ ROLE_PERMISSION : "被绑定"

    AI_PROMPT
    AI_MODEL
```

### 关系说明（按业务域）

**用户域**

- `user`（用户）与 `user_address`（收货地址）为 1:N，一个用户可维护多个地址，下单时取其中一条；
- `user` 与 `favorite`（收藏）、`browse_history`（浏览记录）为 1:N，均通过 `user_id` 关联商品；
- `user` 与 `ai_chat` 为 1:N（`user_id` 可空，支持未登录体验会话），对话按 `session_id` 聚合。
- `login_log` 为登录审计表，`user_id` 可空（登录失败也能记录），独立记录不建立外键。

**商品域**

- `category` 自关联（`parent_id`）构成分类树；
- `product` 与 `category`、`brand` 为 N:1（商品挂在分类下、可选品牌）；
- `product` 与 `product_sku` 为 1:N（一个商品多个规格 SKU）；
- `product`、`product_sku` 与 `product_image` 均为 1:N（商品级图片与 SKU 级图片）。

**交易域**

- `cart` 是 `user` 与 `product_sku` 的多对多关系表（一个用户可加多个 SKU，一个 SKU 可被多个用户加入），通过唯一键 `(user_id, sku_id)` 保证每人每 SKU 仅一行；
- `orders` 与 `order_item` 为 1:N，`order_item` 记录下单时商品/SKU/价格的**快照**；
- `orders` 与 `payment` 为 1:N（一笔订单可能多次支付/退款重试）；
- `coupon`（券模板）与 `user_coupon`（用户持有实例）为 1:N，`orders.user_coupon_id` 记录该订单使用的券实例。

**运营域**

- `banner`、`notice` 独立运营配置表，不与其他业务表产生依赖。

**权限域（RBAC）**

- `admin_user` 与 `role` 通过 `admin_role` 建立 N:N；
- `role` 与 `permission` 通过 `role_permission` 建立 N:N；
- 完整路径：管理员 → 角色 → 权限 → 接口/菜单。

**AI 域**

- `ai_chat` 记录用户与 AI 的对话消息，通过 `session_id` 聚合会话；
- `ai_prompt` 为提示词模板配置表（客服、导购、售后等），应用按 `code` 加载，后台修改内容即热更新，无需改代码；
- `ai_model` 为模型/供应商配置表（DeepSeek、OpenAI、Claude、Gemini 等），后台切换 `is_default` 即可完成模型切换；
- 两张配置表为独立实体，不与业务表建立外键；`ai_chat.model` 保存模型名称快照，后续如需精确统计可在 `ai_chat` 增加 `model_id` 关联 `ai_model`。

---

## 2. 各表设计（② 字段 ③ 类型 ④ 主键 ⑤ 索引 ⑧ 设计原因）

> 每张表均包含 §0.2 的统一字段（`id` 即主键），下表只列业务字段。

### 2.1 user 用户表

**⑧ 设计原因**：C 端用户主表，承载登录凭据与基础资料；密码使用 BCrypt 密文存储，绝不存明文。

| 字段 | 类型 | 空 | 默认值 | 说明 |
| --- | --- | --- | --- | --- |
| `username` | varchar(32) | 否 | - | 用户名 |
| `password` | varchar(100) | 否 | - | 密码（BCrypt 加密） |
| `nickname` | varchar(32) | 是 | NULL | 昵称 |
| `phone` | varchar(20) | 是 | NULL | 手机号 |
| `email` | varchar(64) | 是 | NULL | 邮箱 |
| `avatar` | varchar(255) | 是 | NULL | 头像 URL |
| `gender` | tinyint | 否 | 0 | 性别：0-未知 1-男 2-女 |
| `birthday` | datetime | 是 | NULL | 生日 |
| `status` | tinyint | 否 | 1 | 状态：0-禁用 1-启用 |
| `last_login_time` | datetime | 是 | NULL | 最近登录时间 |

**⑤ 索引设计**

| 索引名 | 类型 | 字段 | 说明 |
| --- | --- | --- | --- |
| `uk_username` | 唯一 | username | 登录唯一 |
| `uk_phone` | 唯一 | phone | 手机号唯一（MySQL 唯一索引允许多个 NULL） |
| `uk_email` | 唯一 | email | 邮箱唯一 |

### 2.2 user_address 用户收货地址表

**⑧ 设计原因**：用户可维护多个收货地址，下单时从地址簿选择并快照到订单；`is_default` 用于快捷收货。

| 字段 | 类型 | 空 | 默认值 | 说明 |
| --- | --- | --- | --- | --- |
| `user_id` | bigint | 否 | - | 用户 ID |
| `receiver_name` | varchar(32) | 否 | - | 收货人姓名 |
| `receiver_phone` | varchar(20) | 否 | - | 收货人电话 |
| `province` | varchar(32) | 否 | - | 省 |
| `city` | varchar(32) | 否 | - | 市 |
| `district` | varchar(32) | 否 | - | 区/县 |
| `detail_address` | varchar(255) | 否 | - | 详细地址 |
| `postal_code` | varchar(10) | 是 | NULL | 邮政编码 |
| `tag` | varchar(16) | 是 | NULL | 标签（家/公司等） |
| `is_default` | tinyint | 否 | 0 | 是否默认地址：0-否 1-是 |

**⑤ 索引设计**

| 索引名 | 类型 | 字段 | 说明 |
| --- | --- | --- | --- |
| `idx_user_id` | 普通 | user_id | 用户地址列表查询 |

### 2.3 category 商品分类表

**⑧ 设计原因**：分类采用自关联树形结构（`parent_id` 指向父级，顶级为 0），支持多级分类且满足 3NF（`level` 可由层级推导，不冗余存储）。

| 字段 | 类型 | 空 | 默认值 | 说明 |
| --- | --- | --- | --- | --- |
| `parent_id` | bigint | 否 | 0 | 父分类 ID，0-顶级分类 |
| `name` | varchar(32) | 否 | - | 分类名称 |
| `icon` | varchar(255) | 是 | NULL | 分类图标 |
| `sort_order` | int | 否 | 0 | 排序值（越小越靠前） |
| `status` | tinyint | 否 | 1 | 状态：0-禁用 1-启用 |

**⑤ 索引设计**

| 索引名 | 类型 | 字段 | 说明 |
| --- | --- | --- | --- |
| `uk_parent_name` | 唯一 | parent_id, name | 同一父分类下名称唯一 |
| `idx_parent_id` | 普通 | parent_id | 分类树查询子节点 |

### 2.4 brand 品牌表

**⑧ 设计原因**：品牌为独立实体，商品通过 `brand_id` 引用，避免在商品表重复品牌信息。

| 字段 | 类型 | 空 | 默认值 | 说明 |
| --- | --- | --- | --- | --- |
| `name` | varchar(32) | 否 | - | 品牌名称 |
| `logo` | varchar(255) | 是 | NULL | 品牌 LOGO |
| `description` | varchar(255) | 是 | NULL | 品牌描述 |
| `sort_order` | int | 否 | 0 | 排序值（越小越靠前） |
| `status` | tinyint | 否 | 1 | 状态：0-禁用 1-启用 |

**⑤ 索引设计**

| 索引名 | 类型 | 字段 | 说明 |
| --- | --- | --- | --- |
| `uk_name` | 唯一 | name | 品牌名唯一 |
| `idx_status` | 普通 | status | 上架品牌列表查询 |

### 2.5 product 商品表

**⑧ 设计原因**：商品主体信息表；价格、库存等随规格变化的属性放到 `product_sku`，销量等聚合值由订单明细计算，商品列表页展示价通过 `MIN(sku.price)` 查询获得，保持 3NF。

| 字段 | 类型 | 空 | 默认值 | 说明 |
| --- | --- | --- | --- | --- |
| `category_id` | bigint | 否 | - | 分类 ID |
| `brand_id` | bigint | 是 | NULL | 品牌 ID |
| `name` | varchar(128) | 否 | - | 商品名称 |
| `subtitle` | varchar(255) | 是 | NULL | 副标题/卖点 |
| `main_image` | varchar(255) | 是 | NULL | 主图 URL |
| `detail` | longtext | 是 | NULL | 商品详情（富文本/HTML） |
| `status` | tinyint | 否 | 0 | 状态：0-下架 1-上架 2-草稿 |
| `is_hot` | tinyint | 否 | 0 | 是否热门：0-否 1-是 |
| `is_new` | tinyint | 否 | 0 | 是否新品：0-否 1-是 |
| `is_recommend` | tinyint | 否 | 0 | 是否推荐：0-否 1-是 |
| `sales` | int | 否 | 0 | 销量（排序用，业务侧维护） |

**⑤ 索引设计**

| 索引名 | 类型 | 字段 | 说明 |
| --- | --- | --- | --- |
| `idx_category_id` | 普通 | category_id | 分类下商品列表 |
| `idx_brand_id` | 普通 | brand_id | 品牌下商品列表 |
| `idx_status` | 普通 | status | 按上架状态过滤 |
| `idx_create_time` | 普通 | create_time | 新品/最新排序 |

### 2.6 product_sku 商品 SKU 表

**⑧ 设计原因**：规格、价格、库存都是 SKU 级属性，独立成表保证同商品多规格的数据完整性；`lock_stock` 为下单未支付占用的库存，用于防超卖（事务内维护，属操作性计数而非派生冗余）。

| 字段 | 类型 | 空 | 默认值 | 说明 |
| --- | --- | --- | --- | --- |
| `product_id` | bigint | 否 | - | 商品 ID |
| `sku_code` | varchar(64) | 否 | - | SKU 编码 |
| `name` | varchar(128) | 否 | - | SKU 标题 |
| `specs` | varchar(255) | 是 | NULL | 规格（JSON 串，如 `{"颜色":"黑色","内存":"128G"}`） |
| `price` | decimal(10,2) | 否 | - | 销售价 |
| `original_price` | decimal(10,2) | 是 | NULL | 划线价/原价 |
| `stock` | int | 否 | 0 | 库存 |
| `lock_stock` | int | 否 | 0 | 锁定库存 |
| `image` | varchar(255) | 是 | NULL | SKU 图片 URL |
| `status` | tinyint | 否 | 1 | 状态：0-停售 1-在售 |
| `version` | int | 否 | 0 | 乐观锁版本号（防止库存超卖） |

> 说明：`specs` 以 JSON 存储多规格维度，属于为扩展性保留的轻量设计；若后续规格体系复杂，可再规范化为 SKU 属性表。

**⑤ 索引设计**

| 索引名 | 类型 | 字段 | 说明 |
| --- | --- | --- | --- |
| `uk_sku_code` | 唯一 | sku_code | SKU 编码全局唯一 |
| `idx_product_id` | 普通 | product_id | 商品下 SKU 列表 |
| `idx_status` | 普通 | status | 在售 SKU 过滤 |

### 2.7 product_image 商品图片表

**⑧ 设计原因**：商品/SKU 图片数量不固定，独立成表；`sku_id` 为空表示商品级图片，支持主图、轮播、详情图多类型排序。

| 字段 | 类型 | 空 | 默认值 | 说明 |
| --- | --- | --- | --- | --- |
| `product_id` | bigint | 否 | - | 商品 ID |
| `sku_id` | bigint | 是 | NULL | SKU ID（NULL-商品级图片） |
| `type` | tinyint | 否 | 1 | 类型：1-主图 2-轮播图 3-详情图 |
| `image_url` | varchar(255) | 否 | - | 图片 URL |
| `sort_order` | int | 否 | 0 | 排序值（越小越靠前） |

**⑤ 索引设计**

| 索引名 | 类型 | 字段 | 说明 |
| --- | --- | --- | --- |
| `idx_product_id` | 普通 | product_id | 商品图片列表 |
| `idx_sku_id` | 普通 | sku_id | SKU 图片列表 |

### 2.8 cart 购物车表

**⑧ 设计原因**：购物车是用户与 SKU 的关联实体；唯一键 `(user_id, sku_id)` 保证同一用户同一 SKU 只保留一行，数量叠加更新。商品信息通过 `sku_id` 关联查询，不冗余 `product_id`。

| 字段 | 类型 | 空 | 默认值 | 说明 |
| --- | --- | --- | --- | --- |
| `user_id` | bigint | 否 | - | 用户 ID |
| `sku_id` | bigint | 否 | - | SKU ID |
| `quantity` | int | 否 | 1 | 数量 |
| `checked` | tinyint | 否 | 1 | 是否勾选：0-否 1-是 |

**⑤ 索引设计**

| 索引名 | 类型 | 字段 | 说明 |
| --- | --- | --- | --- |
| `uk_user_sku` | 唯一 | user_id, sku_id | 每人每 SKU 一行 |
| `idx_sku_id` | 普通 | sku_id | 反向查询 SKU 被哪些用户加入 |

### 2.9 orders 订单表

**⑧ 设计原因**：交易核心表。金额字段为下单时刻的**事实快照**（收货地址、优惠结果），确保订单历史可追溯；`user_coupon_id` 记录使用的券实例；状态流转字段（支付/发货/完成时间）按需填充。

| 字段 | 类型 | 空 | 默认值 | 说明 |
| --- | --- | --- | --- | --- |
| `order_no` | varchar(32) | 否 | - | 订单号 |
| `user_id` | bigint | 否 | - | 用户 ID |
| `user_coupon_id` | bigint | 是 | NULL | 使用的用户优惠券 ID |
| `total_amount` | decimal(10,2) | 否 | 0.00 | 商品总额 |
| `discount_amount` | decimal(10,2) | 否 | 0.00 | 优惠金额 |
| `freight_amount` | decimal(10,2) | 否 | 0.00 | 运费 |
| `pay_amount` | decimal(10,2) | 否 | 0.00 | 实付金额 |
| `status` | tinyint | 否 | 0 | 状态：0-待支付 1-待发货 2-已发货 3-已完成 4-已取消 5-已关闭 |
| `pay_type` | tinyint | 是 | NULL | 支付方式：1-微信 2-支付宝 |
| `pay_time` | datetime | 是 | NULL | 支付时间 |
| `delivery_time` | datetime | 是 | NULL | 发货时间 |
| `finish_time` | datetime | 是 | NULL | 完成时间 |
| `receiver_name` | varchar(32) | 否 | - | 收货人姓名（下单快照） |
| `receiver_phone` | varchar(20) | 否 | - | 收货人电话（下单快照） |
| `receiver_address` | varchar(255) | 否 | - | 收货地址（下单快照） |
| `remark` | varchar(255) | 是 | NULL | 订单备注 |

**⑤ 索引设计**

| 索引名 | 类型 | 字段 | 说明 |
| --- | --- | --- | --- |
| `uk_order_no` | 唯一 | order_no | 订单号全局唯一 |
| `idx_user_id` | 普通 | user_id | 用户订单列表 |
| `idx_status` | 普通 | status | 按状态批量处理（超时关单等） |
| `idx_create_time` | 普通 | create_time | 时间范围查询/报表 |

### 2.10 order_item 订单商品明细表

**⑧ 设计原因**：订单 N 条明细；商品名称、规格、图片、单价均为**下单快照**，商品后续改价、改名不影响历史订单；金额计算在应用层完成。

| 字段 | 类型 | 空 | 默认值 | 说明 |
| --- | --- | --- | --- | --- |
| `order_id` | bigint | 否 | - | 订单 ID |
| `sku_id` | bigint | 否 | - | SKU ID |
| `product_name` | varchar(128) | 否 | - | 商品名称（下单快照） |
| `sku_name` | varchar(128) | 否 | - | SKU 标题（下单快照） |
| `specs` | varchar(255) | 是 | NULL | 规格快照（JSON 串） |
| `image` | varchar(255) | 是 | NULL | 商品图片快照 |
| `price` | decimal(10,2) | 否 | - | 成交单价（下单快照） |
| `quantity` | int | 否 | - | 购买数量 |
| `total_amount` | decimal(10,2) | 否 | - | 小计金额 |

**⑤ 索引设计**

| 索引名 | 类型 | 字段 | 说明 |
| --- | --- | --- | --- |
| `idx_order_id` | 普通 | order_id | 订单明细查询 |
| `idx_sku_id` | 普通 | sku_id | 商品销售统计 |

### 2.11 payment 支付记录表

**⑧ 设计原因**：独立记录每笔支付尝试，支持支付回调对账、退款追踪；`payment_no` 为内部流水号，`transaction_id` 为第三方交易号，均需唯一约束。用户维度查询通过 `order_id` 关联订单获取，不冗余 `user_id`（保持 3NF）。

| 字段 | 类型 | 空 | 默认值 | 说明 |
| --- | --- | --- | --- | --- |
| `payment_no` | varchar(64) | 否 | - | 内部支付流水号 |
| `order_id` | bigint | 否 | - | 订单 ID |
| `pay_type` | tinyint | 否 | - | 支付方式：1-微信 2-支付宝 |
| `amount` | decimal(10,2) | 否 | - | 支付金额 |
| `status` | tinyint | 否 | 0 | 状态：0-待支付 1-支付成功 2-支付失败 3-已退款 |
| `transaction_id` | varchar(64) | 是 | NULL | 第三方交易号 |
| `pay_time` | datetime | 是 | NULL | 支付时间 |
| `error_message` | varchar(255) | 是 | NULL | 失败原因 |

**⑤ 索引设计**

| 索引名 | 类型 | 字段 | 说明 |
| --- | --- | --- | --- |
| `uk_payment_no` | 唯一 | payment_no | 内部流水唯一 |
| `uk_transaction_id` | 唯一 | transaction_id | 第三方交易号唯一（回调幂等） |
| `idx_order_id` | 普通 | order_id | 订单支付记录查询 |
| `idx_status` | 普通 | status | 待对账/超时记录扫描 |

### 2.12 favorite 商品收藏表

**⑧ 设计原因**：用户与商品的多对多收藏关系；唯一键 `(user_id, product_id)` 防止重复收藏。

| 字段 | 类型 | 空 | 默认值 | 说明 |
| --- | --- | --- | --- | --- |
| `user_id` | bigint | 否 | - | 用户 ID |
| `product_id` | bigint | 否 | - | 商品 ID |

**⑤ 索引设计**

| 索引名 | 类型 | 字段 | 说明 |
| --- | --- | --- | --- |
| `uk_user_product` | 唯一 | user_id, product_id | 防重复收藏 |
| `idx_product_id` | 普通 | product_id | 商品收藏数统计 |

### 2.13 browse_history 浏览记录表

**⑧ 设计原因**：用户浏览历史，每人每商品仅保留一行，重复浏览时更新 `browse_time`，避免历史表无限膨胀；浏览时间按需排序展示。

| 字段 | 类型 | 空 | 默认值 | 说明 |
| --- | --- | --- | --- | --- |
| `user_id` | bigint | 否 | - | 用户 ID |
| `product_id` | bigint | 否 | - | 商品 ID |
| `browse_time` | datetime | 否 | - | 浏览时间（重复浏览时更新） |

**⑤ 索引设计**

| 索引名 | 类型 | 字段 | 说明 |
| --- | --- | --- | --- |
| `uk_user_product` | 唯一 | user_id, product_id | 每人每商品一行 |
| `idx_product_id` | 普通 | product_id | 商品热度统计 |

### 2.14 coupon 优惠券表

**⑧ 设计原因**：优惠券**模板**表，定义券的规则与库存；用户领取的实体在 `user_coupon`。`scope_type` 标记适用范围（全场/分类/商品），具体范围明细表在后续阶段按需扩展。

| 字段 | 类型 | 空 | 默认值 | 说明 |
| --- | --- | --- | --- | --- |
| `name` | varchar(64) | 否 | - | 优惠券名称 |
| `type` | tinyint | 否 | 1 | 类型：1-满减券 2-折扣券 3-无门槛券 |
| `amount` | decimal(10,2) | 是 | NULL | 减免金额（满减/无门槛券） |
| `discount` | decimal(10,2) | 是 | NULL | 折扣（如 8.80 表示 8.8 折） |
| `min_amount` | decimal(10,2) | 否 | 0.00 | 使用门槛金额（0-无门槛） |
| `total_count` | int | 否 | - | 发行总量 |
| `per_user_limit` | int | 否 | 1 | 每人限领数量 |
| `start_time` | datetime | 否 | - | 生效时间 |
| `end_time` | datetime | 否 | - | 失效时间 |
| `scope_type` | tinyint | 否 | 1 | 适用范围：1-全场 2-指定分类 3-指定商品 |
| `status` | tinyint | 否 | 0 | 状态：0-未发布 1-已发布 2-已失效 |

**⑤ 索引设计**

| 索引名 | 类型 | 字段 | 说明 |
| --- | --- | --- | --- |
| `idx_status` | 普通 | status | 可用券列表 |
| `idx_end_time` | 普通 | end_time | 过期扫描任务 |

### 2.15 user_coupon 用户优惠券表

**⑧ 设计原因**：用户领取的券实例（一人可领多张同一券模板，故不做唯一约束）；状态独立维护，使用记录通过订单表 `user_coupon_id` 反向追溯。

| 字段 | 类型 | 空 | 默认值 | 说明 |
| --- | --- | --- | --- | --- |
| `user_id` | bigint | 否 | - | 用户 ID |
| `coupon_id` | bigint | 否 | - | 优惠券 ID |
| `status` | tinyint | 否 | 0 | 状态：0-未使用 1-已使用 2-已过期 |
| `used_time` | datetime | 是 | NULL | 使用时间 |

**⑤ 索引设计**

| 索引名 | 类型 | 字段 | 说明 |
| --- | --- | --- | --- |
| `idx_user_id` | 普通 | user_id | 用户券列表 |
| `idx_coupon_id` | 普通 | coupon_id | 券领取统计 |
| `idx_status` | 普通 | status | 过期/可用筛选 |

### 2.16 banner 轮播图表

**⑧ 设计原因**：首页运营位配置，按状态与排序展示；支持定时上下线（`start_time`/`end_time` 可空）。

| 字段 | 类型 | 空 | 默认值 | 说明 |
| --- | --- | --- | --- | --- |
| `title` | varchar(64) | 是 | NULL | 轮播图标题 |
| `image_url` | varchar(255) | 否 | - | 图片 URL |
| `link_url` | varchar(255) | 是 | NULL | 跳转链接 |
| `sort_order` | int | 否 | 0 | 排序值（越小越靠前） |
| `start_time` | datetime | 是 | NULL | 上架时间 |
| `end_time` | datetime | 是 | NULL | 下架时间 |
| `status` | tinyint | 否 | 1 | 状态：0-下线 1-上线 |

**⑤ 索引设计**

| 索引名 | 类型 | 字段 | 说明 |
| --- | --- | --- | --- |
| `idx_status` | 普通 | status | 首页查询上线轮播 |

### 2.17 notice 公告表

**⑧ 设计原因**：系统/活动公告，按状态与发布时间展示，内容用 `text` 存储正文。

| 字段 | 类型 | 空 | 默认值 | 说明 |
| --- | --- | --- | --- | --- |
| `title` | varchar(128) | 否 | - | 公告标题 |
| `content` | text | 否 | - | 公告内容 |
| `type` | tinyint | 否 | 1 | 类型：1-系统公告 2-活动公告 |
| `status` | tinyint | 否 | 0 | 状态：0-草稿 1-已发布 |
| `publish_time` | datetime | 是 | NULL | 发布时间 |

**⑤ 索引设计**

| 索引名 | 类型 | 字段 | 说明 |
| --- | --- | --- | --- |
| `idx_status` | 普通 | status | 已发布公告查询 |
| `idx_publish_time` | 普通 | publish_time | 按时间倒序展示 |

### 2.18 admin_user 管理员表

**⑧ 设计原因**：后台管理账号，与 C 端用户表分离，避免权限模型混淆；账号密码同样 BCrypt 存储。

| 字段 | 类型 | 空 | 默认值 | 说明 |
| --- | --- | --- | --- | --- |
| `username` | varchar(32) | 否 | - | 管理员用户名 |
| `password` | varchar(100) | 否 | - | 密码（BCrypt 加密） |
| `real_name` | varchar(32) | 是 | NULL | 真实姓名 |
| `phone` | varchar(20) | 是 | NULL | 手机号 |
| `email` | varchar(64) | 是 | NULL | 邮箱 |
| `avatar` | varchar(255) | 是 | NULL | 头像 URL |
| `status` | tinyint | 否 | 1 | 状态：0-禁用 1-启用 |
| `last_login_time` | datetime | 是 | NULL | 最近登录时间 |

**⑤ 索引设计**

| 索引名 | 类型 | 字段 | 说明 |
| --- | --- | --- | --- |
| `uk_username` | 唯一 | username | 登录唯一 |
| `uk_phone` | 唯一 | phone | 手机号唯一 |
| `idx_status` | 普通 | status | 启用账号筛选 |

### 2.19 role 角色表

**⑧ 设计原因**：RBAC 角色实体，`code` 为稳定编码（如 `SUPER_ADMIN`），用于代码中鉴权判断，`name` 仅作展示。

| 字段 | 类型 | 空 | 默认值 | 说明 |
| --- | --- | --- | --- | --- |
| `code` | varchar(32) | 否 | - | 角色编码（如 SUPER_ADMIN） |
| `name` | varchar(32) | 否 | - | 角色名称 |
| `description` | varchar(255) | 是 | NULL | 角色描述 |
| `status` | tinyint | 否 | 1 | 状态：0-禁用 1-启用 |

**⑤ 索引设计**

| 索引名 | 类型 | 字段 | 说明 |
| --- | --- | --- | --- |
| `uk_code` | 唯一 | code | 角色编码唯一 |

### 2.20 permission 权限表

**⑧ 设计原因**：菜单与接口权限统一建模（`type` 区分），`parent_id` 自关联形成权限树，`code` 为接口鉴权标识。

| 字段 | 类型 | 空 | 默认值 | 说明 |
| --- | --- | --- | --- | --- |
| `parent_id` | bigint | 否 | 0 | 父权限 ID，0-顶级 |
| `code` | varchar(64) | 否 | - | 权限标识（如 product:create） |
| `name` | varchar(64) | 否 | - | 权限名称 |
| `type` | tinyint | 否 | 1 | 类型：1-菜单 2-按钮/接口 |
| `path` | varchar(128) | 是 | NULL | 路由/接口路径 |
| `sort_order` | int | 否 | 0 | 排序值（越小越靠前） |
| `status` | tinyint | 否 | 1 | 状态：0-禁用 1-启用 |

**⑤ 索引设计**

| 索引名 | 类型 | 字段 | 说明 |
| --- | --- | --- | --- |
| `uk_code` | 唯一 | code | 权限标识唯一 |
| `idx_parent_id` | 普通 | parent_id | 权限树查询 |
| `idx_type` | 普通 | type | 按类型过滤 |

### 2.21 role_permission 角色权限关联表

**⑧ 设计原因**：角色与权限的 N:N 中间表，唯一键防止重复授权。

| 字段 | 类型 | 空 | 默认值 | 说明 |
| --- | --- | --- | --- | --- |
| `role_id` | bigint | 否 | - | 角色 ID |
| `permission_id` | bigint | 否 | - | 权限 ID |

**⑤ 索引设计**

| 索引名 | 类型 | 字段 | 说明 |
| --- | --- | --- | --- |
| `uk_role_permission` | 唯一 | role_id, permission_id | 防重复授权 |
| `idx_permission_id` | 普通 | permission_id | 反向查询权限被哪些角色拥有 |

### 2.22 admin_role 管理员角色关联表

**⑧ 设计原因**：管理员与角色的 N:N 中间表，支持一管理员多角色。

| 字段 | 类型 | 空 | 默认值 | 说明 |
| --- | --- | --- | --- | --- |
| `admin_user_id` | bigint | 否 | - | 管理员 ID |
| `role_id` | bigint | 否 | - | 角色 ID |

**⑤ 索引设计**

| 索引名 | 类型 | 字段 | 说明 |
| --- | --- | --- | --- |
| `uk_admin_role` | 唯一 | admin_user_id, role_id | 防重复分配 |
| `idx_role_id` | 普通 | role_id | 角色下管理员列表 |

### 2.23 ai_chat AI 聊天记录表

**⑧ 设计原因**：C 端 AI 助手对话记录，`session_id` 聚合一次会话的多轮消息，`role` 区分用户/AI 消息，`model` 记录使用的模型便于追溯。

| 字段 | 类型 | 空 | 默认值 | 说明 |
| --- | --- | --- | --- | --- |
| `user_id` | bigint | 是 | NULL | 用户 ID（未登录可为空） |
| `session_id` | varchar(64) | 否 | - | 会话 ID |
| `role` | tinyint | 否 | - | 角色：1-用户 2-AI |
| `content` | text | 否 | - | 对话内容 |
| `model` | varchar(32) | 是 | NULL | AI 模型名称 |

**⑤ 索引设计**

| 索引名 | 类型 | 字段 | 说明 |
| --- | --- | --- | --- |
| `idx_user_id` | 普通 | user_id | 用户会话列表 |
| `idx_session_id` | 普通 | session_id | 会话消息查询 |

### 2.24 ai_prompt AI 提示词配置表

**⑧ 设计原因**：客服、导购、售后等场景的 Prompt 由后台维护、应用按 `code` 动态加载，业务调整提示词无需发版改代码；`version` 记录修改版本便于追溯。

| 字段 | 类型 | 空 | 默认值 | 说明 |
| --- | --- | --- | --- | --- |
| `code` | varchar(64) | 否 | - | 提示词标识（如 CUSTOMER_SERVICE、SHOPPING_GUIDE、AFTER_SALE） |
| `name` | varchar(64) | 否 | - | 提示词名称（如 客服Prompt） |
| `content` | text | 否 | - | 提示词内容 |
| `description` | varchar(255) | 是 | NULL | 用途说明 |
| `version` | int | 否 | 1 | 版本号（修改后自增） |
| `status` | tinyint | 否 | 1 | 状态：0-禁用 1-启用 |

**⑤ 索引设计**

| 索引名 | 类型 | 字段 | 说明 |
| --- | --- | --- | --- |
| `uk_code` | 唯一 | code | 提示词标识唯一（应用加载入口） |
| `idx_status` | 普通 | status | 启用提示词查询 |

### 2.25 ai_model AI 模型配置表

**⑧ 设计原因**：模型供应商（DeepSeek、OpenAI、Claude、Gemini 等）与调用参数集中配置，后台通过 `is_default` 切换默认模型即可全局生效，无需改代码；`code` 为稳定标识，`model_name` 为供应商侧真实模型名。

| 字段 | 类型 | 空 | 默认值 | 说明 |
| --- | --- | --- | --- | --- |
| `code` | varchar(32) | 否 | - | 模型编码（如 DEEPSEEK、OPENAI、CLAUDE、GEMINI） |
| `name` | varchar(64) | 否 | - | 模型名称（展示用） |
| `model_name` | varchar(64) | 否 | - | 实际模型标识（如 deepseek-chat、gpt-4o） |
| `base_url` | varchar(255) | 是 | NULL | API 地址 |
| `api_key` | varchar(255) | 是 | NULL | API 密钥（建议加密存储或密钥管理注入） |
| `is_default` | tinyint | 否 | 0 | 是否默认模型：0-否 1-是（应用层保证仅一个默认） |
| `sort_order` | int | 否 | 0 | 排序值（越小越靠前） |
| `status` | tinyint | 否 | 1 | 状态：0-禁用 1-启用 |

> 说明：`is_default` 不建唯一索引（否则无法存在多条非默认记录），由应用层在切换时事务内保证仅一个默认模型。

**⑤ 索引设计**

| 索引名 | 类型 | 字段 | 说明 |
| --- | --- | --- | --- |
| `uk_code` | 唯一 | code | 模型编码唯一 |
| `idx_status` | 普通 | status | 启用模型列表 |
| `idx_is_default` | 普通 | is_default | 默认模型查询 |

### 2.26 login_log 登录日志表

**⑧ 设计原因**：记录用户登录成功/失败明细（账号、IP、User-Agent、结果），用于安全审计与登录行为分析；`user_id` 可空，登录失败且账号不存在时也能完整记录。

| 字段 | 类型 | 空 | 默认值 | 说明 |
| --- | --- | --- | --- | --- |
| `user_id` | bigint | 是 | NULL | 用户 ID（登录失败且用户不存在时为空） |
| `username` | varchar(64) | 否 | - | 登录用户名 |
| `login_type` | tinyint | 否 | 1 | 登录方式：1-密码登录 |
| `ip` | varchar(64) | 是 | NULL | 登录 IP |
| `user_agent` | varchar(255) | 是 | NULL | User-Agent |
| `status` | tinyint | 否 | 0 | 状态：0-失败 1-成功 |
| `message` | varchar(255) | 是 | NULL | 结果描述 |
| `login_time` | datetime | 否 | CURRENT_TIMESTAMP | 登录时间 |

**⑤ 索引设计**

| 索引名 | 类型 | 字段 | 说明 |
| --- | --- | --- | --- |
| `idx_user_id` | 普通 | user_id | 用户登录历史查询 |
| `idx_login_time` | 普通 | login_time | 按时间范围审计 |

---

## 3. ⑥ 唯一索引汇总

| 表 | 索引名 | 字段 | 作用 |
| --- | --- | --- | --- |
| user | uk_username | username | 登录账号唯一 |
| user | uk_phone | phone | 手机号唯一 |
| user | uk_email | email | 邮箱唯一 |
| category | uk_parent_name | parent_id, name | 同父分类下名称唯一 |
| brand | uk_name | name | 品牌名唯一 |
| product_sku | uk_sku_code | sku_code | SKU 编码唯一 |
| cart | uk_user_sku | user_id, sku_id | 每人每 SKU 一行 |
| orders | uk_order_no | order_no | 订单号唯一 |
| payment | uk_payment_no | payment_no | 内部流水号唯一 |
| payment | uk_transaction_id | transaction_id | 第三方交易号唯一（回调幂等） |
| favorite | uk_user_product | user_id, product_id | 防重复收藏 |
| browse_history | uk_user_product | user_id, product_id | 每人每商品一行 |
| admin_user | uk_username | username | 管理员账号唯一 |
| admin_user | uk_phone | phone | 管理员手机号唯一 |
| role | uk_code | code | 角色编码唯一 |
| permission | uk_code | code | 权限标识唯一 |
| role_permission | uk_role_permission | role_id, permission_id | 防重复授权 |
| admin_role | uk_admin_role | admin_user_id, role_id | 防重复分配 |
| ai_prompt | uk_code | code | 提示词标识唯一 |
| ai_model | uk_code | code | 模型编码唯一 |

## 4. ⑦ 逻辑外键关系汇总

| 子表.字段 | 目标表.字段 | 说明 |
| --- | --- | --- |
| user_address.user_id | user.id | 地址归属用户 |
| cart.user_id | user.id | 购物车归属用户 |
| cart.sku_id | product_sku.id | 购物车条目对应 SKU |
| favorite.user_id | user.id | 收藏归属用户 |
| favorite.product_id | product.id | 收藏的商品 |
| browse_history.user_id | user.id | 浏览记录归属用户 |
| browse_history.product_id | product.id | 浏览的商品 |
| ai_chat.user_id | user.id | 对话归属用户（可空） |
| product.category_id | category.id | 商品所属分类 |
| product.brand_id | brand.id | 商品所属品牌（可空） |
| product_sku.product_id | product.id | SKU 所属商品 |
| product_image.product_id | product.id | 图片所属商品 |
| product_image.sku_id | product_sku.id | 图片所属 SKU（可空） |
| orders.user_id | user.id | 订单归属用户 |
| orders.user_coupon_id | user_coupon.id | 订单使用的券实例（可空） |
| order_item.order_id | orders.id | 明细所属订单 |
| order_item.sku_id | product_sku.id | 明细对应的 SKU |
| payment.order_id | orders.id | 支付记录对应订单 |
| user_coupon.user_id | user.id | 券实例归属用户 |
| user_coupon.coupon_id | coupon.id | 券实例所属模板 |
| role_permission.role_id | role.id | 权限绑定角色 |
| role_permission.permission_id | permission.id | 角色绑定权限 |
| admin_role.admin_user_id | admin_user.id | 角色分配给管理员 |
| admin_role.role_id | role.id | 管理员分配的角色 |

> AI 域 `ai_prompt`、`ai_model` 为独立配置实体，本阶段不建立逻辑外键。

## 5. ⑨ 需要建立普通索引的字段汇总

| 表 | 普通索引字段 | 支撑的典型查询 |
| --- | --- | --- |
| user_address | user_id | 用户地址列表 |
| category | parent_id | 分类树子节点 |
| brand | status | 启用品牌列表 |
| product | category_id / brand_id / status / create_time | 分类、品牌、状态过滤与新品排序 |
| product_sku | product_id / status | SKU 列表、在售过滤 |
| product_image | product_id / sku_id | 商品图、SKU 图 |
| cart | sku_id | SKU 反向关联 |
| orders | user_id / status / create_time | 用户订单、状态任务、时间报表 |
| order_item | order_id / sku_id | 订单明细、商品销售统计 |
| payment | order_id / status | 订单支付记录、对账扫描 |
| favorite | product_id | 商品收藏数 |
| browse_history | product_id | 商品热度 |
| coupon | status / end_time | 可用券、过期扫描 |
| user_coupon | user_id / coupon_id / status | 用户券、领取统计、过期筛选 |
| banner | status | 首页上线轮播 |
| notice | status / publish_time | 公告展示 |
| admin_user | status | 启用账号筛选 |
| permission | parent_id / type | 权限树、类型过滤 |
| role_permission | permission_id | 权限反向查询 |
| admin_role | role_id | 角色下管理员 |
| ai_chat | user_id / session_id | 用户会话、会话消息 |
| ai_prompt | status | 启用提示词查询 |
| ai_model | status / is_default | 启用模型列表、默认模型查询 |
| login_log | user_id / login_time | 用户登录历史、时间范围审计 |

> 说明：`user`、`role` 等以唯一索引即可覆盖查询的表，不再额外建普通索引。

## 6. ⑩ 建表 SQL

完整建表脚本见 [`sql/smart_mall.sql`](../sql/smart_mall.sql)（共 26 张表，仅 CREATE TABLE，无初始化数据）。

执行方式：

```sql
source sql/smart_mall.sql;
```

或直接导入：

```bash
mysql -uroot -p < sql/smart_mall.sql
```
