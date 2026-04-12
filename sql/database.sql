-- ============================================================
-- 电商运营管理系统 - MySQL 数据库脚本
-- 创建数据库、表结构、索引、模拟数据
-- ============================================================

CREATE DATABASE IF NOT EXISTS ecommerce_ops DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE ecommerce_ops;

-- -----------------------------------------------------------
-- 1. 系统用户表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(50)  NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    nickname    VARCHAR(100),
    avatar      VARCHAR(255),
    role        VARCHAR(20)  NOT NULL DEFAULT 'OPERATOR' COMMENT 'ADMIN / OPERATOR / VIEWER',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '1=启用 0=禁用',
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- -----------------------------------------------------------
-- 2. 商品分类表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS product_category;
CREATE TABLE product_category (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    parent_id   BIGINT       DEFAULT 0 COMMENT '0=顶级分类',
    sort_order  INT          DEFAULT 0,
    status      TINYINT      NOT NULL DEFAULT 1,
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- -----------------------------------------------------------
-- 3. 商品表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS product;
CREATE TABLE product (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(200) NOT NULL,
    category_id   BIGINT       NOT NULL,
    description   TEXT,
    price         DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    cost_price    DECIMAL(10,2) DEFAULT 0.00 COMMENT '成本价',
    stock         INT           NOT NULL DEFAULT 0,
    sales_count   INT           NOT NULL DEFAULT 0 COMMENT '累计销量',
    main_image    VARCHAR(500),
    images        JSON          COMMENT '图片列表JSON',
    tags          VARCHAR(500)  COMMENT '标签，逗号分隔',
    status        TINYINT       NOT NULL DEFAULT 1 COMMENT '1=上架 0=下架',
    created_at    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_category (category_id),
    INDEX idx_status (status)
) ENGINE=InnoDB;

-- -----------------------------------------------------------
-- 4. 订单表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `order_info`;
CREATE TABLE order_info (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_no        VARCHAR(64)   NOT NULL UNIQUE,
    customer_name   VARCHAR(100),
    customer_phone  VARCHAR(20),
    customer_addr   VARCHAR(500),
    total_amount    DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    discount_amount DECIMAL(12,2) DEFAULT 0.00,
    pay_amount      DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    status          VARCHAR(20)   NOT NULL DEFAULT 'PENDING'
                    COMMENT 'PENDING/PAID/SHIPPED/COMPLETED/CANCELLED',
    promotion_id    BIGINT        DEFAULT NULL COMMENT '关联促销活动',
    channel_source  VARCHAR(50)   DEFAULT NULL COMMENT '渠道来源: WECHAT/DOUYIN/XIAOHONGSHU/DIRECT',
    remark          VARCHAR(500),
    paid_at         DATETIME,
    shipped_at      DATETIME,
    completed_at    DATETIME,
    created_at      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_status (status),
    INDEX idx_created (created_at)
) ENGINE=InnoDB;

-- -----------------------------------------------------------
-- 5. 订单明细表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS order_item;
CREATE TABLE order_item (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id      BIGINT        NOT NULL,
    product_id    BIGINT        NOT NULL,
    product_name  VARCHAR(200),
    product_price DECIMAL(10,2) NOT NULL,
    quantity      INT           NOT NULL DEFAULT 1,
    subtotal      DECIMAL(12,2) NOT NULL,
    created_at    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_order (order_id),
    INDEX idx_product (product_id)
) ENGINE=InnoDB;

-- -----------------------------------------------------------
-- 6. 营销活动/促销表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS promotion;
CREATE TABLE promotion (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    name            VARCHAR(200)  NOT NULL,
    type            VARCHAR(30)   NOT NULL
                    COMMENT 'FULL_REDUCE=满减 / DISCOUNT=折扣 / FLASH_SALE=限时秒杀 / COUPON=优惠券 / BUNDLE=组合促销',
    description     TEXT,
    rules           JSON          COMMENT '促销规则JSON，如{"threshold":100,"reduce":20}',
    start_time      DATETIME      NOT NULL,
    end_time        DATETIME      NOT NULL,
    status          VARCHAR(20)   NOT NULL DEFAULT 'DRAFT'
                    COMMENT 'DRAFT/ACTIVE/PAUSED/ENDED',
    target_products JSON          COMMENT '适用商品ID列表',
    budget          DECIMAL(12,2) DEFAULT 0.00 COMMENT '预算',
    used_budget     DECIMAL(12,2) DEFAULT 0.00 COMMENT '已用预算',
    created_by      BIGINT,
    created_at      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_status (status),
    INDEX idx_time (start_time, end_time)
) ENGINE=InnoDB;

-- -----------------------------------------------------------
-- 7. 优惠券表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS coupon;
CREATE TABLE coupon (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    promotion_id    BIGINT        NOT NULL,
    code            VARCHAR(50)   NOT NULL UNIQUE,
    discount_type   VARCHAR(20)   NOT NULL COMMENT 'AMOUNT=金额 / PERCENT=百分比',
    discount_value  DECIMAL(10,2) NOT NULL,
    min_purchase    DECIMAL(10,2) DEFAULT 0.00 COMMENT '最低消费',
    total_count     INT           NOT NULL DEFAULT 0 COMMENT '发放总量',
    used_count      INT           NOT NULL DEFAULT 0,
    status          TINYINT       NOT NULL DEFAULT 1,
    expire_at       DATETIME,
    created_at      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- -----------------------------------------------------------
-- 8. AI营销文案表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS marketing_content;
CREATE TABLE marketing_content (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id      BIGINT        DEFAULT NULL,
    promotion_id    BIGINT        DEFAULT NULL,
    title           VARCHAR(200),
    content         TEXT          NOT NULL,
    content_type    VARCHAR(30)   NOT NULL
                    COMMENT 'PRODUCT_DESC=商品描述 / AD_COPY=广告文案 / SOCIAL_POST=社交媒体贴文 / EMAIL=邮件营销',
    keywords        VARCHAR(500)  COMMENT '关键词',
    ai_model        VARCHAR(50)   DEFAULT 'claude' COMMENT '生成模型',
    status          VARCHAR(20)   NOT NULL DEFAULT 'DRAFT'
                    COMMENT 'DRAFT/PUBLISHED/ARCHIVED',
    publish_channel VARCHAR(50)   COMMENT '发布渠道',
    created_by      BIGINT,
    created_at      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_product (product_id),
    INDEX idx_type (content_type)
) ENGINE=InnoDB;

-- -----------------------------------------------------------
-- 9. 自媒体渠道表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS media_channel;
CREATE TABLE media_channel (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    name            VARCHAR(100)  NOT NULL,
    platform        VARCHAR(50)   NOT NULL
                    COMMENT 'WECHAT/DOUYIN/XIAOHONGSHU/WEIBO/KUAISHOU/BILIBILI',
    account_name    VARCHAR(200),
    account_id      VARCHAR(200),
    followers_count INT           DEFAULT 0,
    api_config      JSON          COMMENT 'API对接配置',
    status          TINYINT       NOT NULL DEFAULT 1,
    created_at      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- -----------------------------------------------------------
-- 10. 渠道内容发布记录
-- -----------------------------------------------------------
DROP TABLE IF EXISTS channel_post;
CREATE TABLE channel_post (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    channel_id      BIGINT        NOT NULL,
    content_id      BIGINT        COMMENT '关联marketing_content',
    title           VARCHAR(200),
    content         TEXT,
    post_url        VARCHAR(500),
    views_count     INT           DEFAULT 0,
    likes_count     INT           DEFAULT 0,
    comments_count  INT           DEFAULT 0,
    shares_count    INT           DEFAULT 0,
    conversions     INT           DEFAULT 0 COMMENT '转化数',
    status          VARCHAR(20)   NOT NULL DEFAULT 'DRAFT'
                    COMMENT 'DRAFT/PUBLISHED/SCHEDULED',
    published_at    DATETIME,
    created_at      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_channel (channel_id),
    INDEX idx_published (published_at)
) ENGINE=InnoDB;

-- -----------------------------------------------------------
-- 11. 销售分析日报表（ETL汇总表，加速查询）
-- -----------------------------------------------------------
DROP TABLE IF EXISTS sales_daily_report;
CREATE TABLE sales_daily_report (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    report_date     DATE          NOT NULL,
    total_orders    INT           NOT NULL DEFAULT 0,
    total_amount    DECIMAL(14,2) NOT NULL DEFAULT 0.00,
    total_cost      DECIMAL(14,2) DEFAULT 0.00,
    total_profit    DECIMAL(14,2) DEFAULT 0.00,
    new_customers   INT           DEFAULT 0,
    return_customers INT          DEFAULT 0,
    avg_order_value DECIMAL(10,2) DEFAULT 0.00,
    top_product_id  BIGINT,
    channel_stats   JSON          COMMENT '各渠道订单JSON',
    created_at      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_date (report_date)
) ENGINE=InnoDB;

-- -----------------------------------------------------------
-- 12. 外部API同步日志表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS api_sync_log;
CREATE TABLE api_sync_log (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    sync_type       VARCHAR(50)   NOT NULL COMMENT 'PRICE_SYNC/STOCK_SYNC/ORDER_SYNC',
    direction       VARCHAR(10)   NOT NULL COMMENT 'INBOUND/OUTBOUND',
    request_data    JSON,
    response_data   JSON,
    status          VARCHAR(20)   NOT NULL COMMENT 'SUCCESS/FAILED/PARTIAL',
    error_message   TEXT,
    records_count   INT           DEFAULT 0,
    created_at      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_type (sync_type),
    INDEX idx_created (created_at)
) ENGINE=InnoDB;


-- ============================================================
-- 模拟数据
-- ============================================================

-- 用户 (密码: 123456 BCrypt加密)
INSERT INTO sys_user (username, password, nickname, role) VALUES
('admin',    '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '系统管理员', 'ADMIN'),
('operator1','$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '运营小王',   'OPERATOR'),
('operator2','$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '运营小李',   'OPERATOR');

-- 商品分类
INSERT INTO product_category (id, name, parent_id, sort_order) VALUES
(1, '数码配件',   0, 1),
(2, '生活家居',   0, 2),
(3, '运动户外',   0, 3),
(4, '充电设备',   1, 1),
(5, '手机周边',   1, 2),
(6, '杯壶餐具',   2, 1),
(7, '收纳整理',   2, 2);

-- 商品
INSERT INTO product (id, name, category_id, description, price, cost_price, stock, sales_count, tags, status) VALUES
(1, '超薄无线充电器',     4, 'Qi协议兼容，15W快充，超薄设计仅6mm厚度，支持iPhone/Android',   89.00,  35.00, 500, 156, '超薄设计,无线快充,多设备兼容', 1),
(2, '便携保温杯500ml',   6, '316不锈钢内胆，12小时保温，简约设计',                        69.00,  28.00, 800, 132, '保温杯,316不锈钢,便携', 1),
(3, '蓝牙5.3降噪耳机',   1, '主动降噪ANC，40小时续航，LDAC高清音质',                      199.00, 72.00, 300,  98, '蓝牙耳机,降噪,长续航', 1),
(4, '智能运动手环',       3, '心率血氧监测，14天续航，50米防水，NFC门禁',                   159.00, 55.00, 400,  87, '智能手环,运动监测,NFC', 1),
(5, '磁吸手机支架',       5, '强力磁吸不伤机，车载桌面两用，360°旋转',                      39.00,  12.00, 1000, 75, '手机支架,磁吸,车载', 1),
(6, '桌面收纳盒三件套',   7, '竹木+布艺材质，北欧简约风，多规格组合',                       49.00,  18.00, 600,  45, '收纳,北欧风,桌面整理', 1),
(7, '折叠式手机支架',     5, '铝合金+硅胶防滑，可调角度0-180°，仅重80g',                    29.00,   8.00, 1200, 210, '手机支架,折叠,轻便', 1),
(8, 'Type-C快充数据线1m', 4, '100W PD快充，480Mbps传输，编织线材耐弯折',                    19.90,   5.00, 2000, 320, '数据线,快充,Type-C', 1);

-- 营销活动
INSERT INTO promotion (id, name, type, description, rules, start_time, end_time, status, target_products, budget) VALUES
(1, '双11超值满减',    'FULL_REDUCE', '全场满100减20，满200减50',
   '{"tiers":[{"threshold":100,"reduce":20},{"threshold":200,"reduce":50}]}',
   '2025-11-01 00:00:00', '2025-11-11 23:59:59', 'ACTIVE', '[1,2,3,4,5,6,7,8]', 10000.00),

(2, '数码配件8折',     'DISCOUNT',    '数码分类全场8折',
   '{"discount":0.8}',
   '2025-11-05 00:00:00', '2025-11-07 23:59:59', 'ACTIVE', '[1,3,4,5,7,8]', 5000.00),

(3, '无线充电器限时秒杀', 'FLASH_SALE', '限量100件，秒杀价49元',
   '{"flash_price":49.00,"limit_qty":100,"per_user_limit":1}',
   '2025-11-04 20:00:00', '2025-11-04 22:00:00', 'ENDED', '[1]', 2000.00),

(4, '新人专享优惠券',   'COUPON',      '新用户注册送15元无门槛券',
   '{"coupon_amount":15,"min_purchase":0}',
   '2025-10-01 00:00:00', '2025-12-31 23:59:59', 'ACTIVE', NULL, 8000.00),

(5, '保温杯+充电器组合装', 'BUNDLE',   '保温杯+无线充电器套餐价129元（原价158）',
   '{"bundle_products":[1,2],"bundle_price":129.00}',
   '2025-11-01 00:00:00', '2025-11-30 23:59:59', 'ACTIVE', '[1,2]', 3000.00);

-- 优惠券
INSERT INTO coupon (promotion_id, code, discount_type, discount_value, min_purchase, total_count, used_count, expire_at) VALUES
(4, 'NEW2025A', 'AMOUNT',  15.00, 0,    500, 123, '2025-12-31 23:59:59'),
(4, 'NEW2025B', 'AMOUNT',  15.00, 0,    500,  87, '2025-12-31 23:59:59'),
(1, 'DOUBLE11', 'AMOUNT',  20.00, 100,  1000, 256, '2025-11-11 23:59:59'),
(2, 'DIGI80',   'PERCENT', 80.00, 50,   800,  98,  '2025-11-07 23:59:59');

-- 订单 (近7天)
INSERT INTO order_info (order_no, customer_name, customer_phone, customer_addr, total_amount, discount_amount, pay_amount, status, promotion_id, channel_source, paid_at, created_at) VALUES
('ORD20251029001', '张三', '13800001111', '北京市朝阳区xx路1号',  178.00, 20.00, 158.00, 'COMPLETED', 1, 'WECHAT',      '2025-10-29 10:15:00', '2025-10-29 10:10:00'),
('ORD20251029002', '李四', '13800002222', '上海市浦东新区yy路2号', 89.00,  0.00,  89.00,  'COMPLETED', NULL, 'DOUYIN',    '2025-10-29 14:30:00', '2025-10-29 14:25:00'),
('ORD20251030001', '王五', '13800003333', '广州市天河区zz路3号',  258.00, 50.00, 208.00, 'COMPLETED', 1, 'XIAOHONGSHU', '2025-10-30 09:20:00', '2025-10-30 09:15:00'),
('ORD20251030002', '赵六', '13800004444', '深圳市南山区aa路4号',  129.00, 0.00,  129.00, 'COMPLETED', 5, 'DIRECT',      '2025-10-30 16:00:00', '2025-10-30 15:55:00'),
('ORD20251031001', '孙七', '13800005555', '杭州市西湖区bb路5号',  199.00, 15.00, 184.00, 'COMPLETED', 4, 'WECHAT',      '2025-10-31 11:45:00', '2025-10-31 11:40:00'),
('ORD20251031002', '周八', '13800006666', '成都市武侯区cc路6号',  89.00,  0.00,  71.20,  'COMPLETED', 2, 'DOUYIN',      '2025-10-31 20:10:00', '2025-10-31 20:05:00'),
('ORD20251101001', '吴九', '13800007777', '武汉市洪山区dd路7号',  358.00, 50.00, 308.00, 'COMPLETED', 1, 'WECHAT',      '2025-11-01 08:30:00', '2025-11-01 08:25:00'),
('ORD20251101002', '郑十', '13800008888', '南京市鼓楼区ee路8号',  69.00,  0.00,  69.00,  'SHIPPED',   NULL, 'XIAOHONGSHU','2025-11-01 13:20:00', '2025-11-01 13:15:00'),
('ORD20251102001', '钱一', '13800009999', '西安市雁塔区ff路9号',  448.00, 50.00, 398.00, 'COMPLETED', 1, 'WECHAT',      '2025-11-02 10:00:00', '2025-11-02 09:55:00'),
('ORD20251102002', '冯二', '13800010000', '重庆市渝北区gg路10号', 159.00, 20.00, 139.00, 'COMPLETED', 1, 'DOUYIN',      '2025-11-02 15:30:00', '2025-11-02 15:25:00'),
('ORD20251103001', '陈三', '13800011111', '长沙市岳麓区hh路11号', 288.00, 50.00, 238.00, 'SHIPPED',   1, 'DIRECT',      '2025-11-03 09:10:00', '2025-11-03 09:05:00'),
('ORD20251103002', '褚四', '13800012222', '青岛市市南区ii路12号', 49.00,  0.00,  49.00,  'COMPLETED', 3, 'WECHAT',      '2025-11-03 20:05:00', '2025-11-03 20:00:00'),
('ORD20251103003', '卫五', '13800013333', '大连市中山区jj路13号', 199.00, 0.00,  159.20, 'PAID',      2, 'XIAOHONGSHU', '2025-11-03 22:00:00', '2025-11-03 21:55:00'),
('ORD20251104001', '蒋六', '13800014444', '厦门市思明区kk路14号', 178.00, 20.00, 158.00, 'PAID',      1, 'DOUYIN',      '2025-11-04 08:00:00', '2025-11-04 07:55:00'),
('ORD20251104002', '沈七', '13800015555', '合肥市蜀山区ll路15号', 318.00, 50.00, 268.00, 'PENDING',   1, 'WECHAT',      '2025-11-04 09:30:00', '2025-11-04 09:25:00'),
('ORD20251104003', '韩八', '13800016666', '济南市历下区mm路16号', 89.00,  0.00,  89.00,  'PENDING',   NULL, 'DIRECT',    NULL, '2025-11-04 10:15:00'),
('ORD20251104004', '杨九', '13800017777', '郑州市金水区nn路17号', 129.00, 15.00, 114.00, 'PENDING',   4, 'WECHAT',      NULL, '2025-11-04 10:45:00'),
('ORD20251104005', '朱十', '13800018888', '福州市鼓楼区oo路18号', 39.00,  0.00,  39.00,  'PENDING',   NULL, 'DOUYIN',    NULL, '2025-11-04 11:00:00');

-- 订单明细
INSERT INTO order_item (order_id, product_id, product_name, product_price, quantity, subtotal) VALUES
(1, 1, '超薄无线充电器',     89.00, 2, 178.00),
(2, 1, '超薄无线充电器',     89.00, 1, 89.00),
(3, 3, '蓝牙5.3降噪耳机',   199.00, 1, 199.00),
(3, 7, '折叠式手机支架',     29.00,  2, 58.00),
(4, 1, '超薄无线充电器',     89.00,  1, 89.00),
(4, 2, '便携保温杯500ml',   69.00,  1, 69.00),
(5, 3, '蓝牙5.3降噪耳机',   199.00, 1, 199.00),
(6, 1, '超薄无线充电器',     89.00,  1, 89.00),
(7, 3, '蓝牙5.3降噪耳机',   199.00, 1, 199.00),
(7, 4, '智能运动手环',       159.00, 1, 159.00),
(8, 2, '便携保温杯500ml',   69.00,  1, 69.00),
(9, 3, '蓝牙5.3降噪耳机',   199.00, 1, 199.00),
(9, 1, '超薄无线充电器',     89.00,  1, 89.00),
(9, 4, '智能运动手环',       159.00, 1, 159.00),
(10, 4, '智能运动手环',      159.00, 1, 159.00),
(11, 3, '蓝牙5.3降噪耳机',  199.00, 1, 199.00),
(11, 1, '超薄无线充电器',    89.00,  1, 89.00),
(12, 1, '超薄无线充电器',    49.00,  1, 49.00),
(13, 3, '蓝牙5.3降噪耳机',  199.00, 1, 199.00),
(14, 1, '超薄无线充电器',    89.00,  2, 178.00),
(15, 3, '蓝牙5.3降噪耳机',  199.00, 1, 199.00),
(15, 2, '便携保温杯500ml',  69.00,  1, 69.00),
(15, 7, '折叠式手机支架',    29.00,  1, 29.00),
(16, 1, '超薄无线充电器',    89.00,  1, 89.00),
(17, 1, '超薄无线充电器',    89.00,  1, 89.00),
(17, 5, '磁吸手机支架',      39.00,  1, 39.00),
(18, 5, '磁吸手机支架',      39.00,  1, 39.00);

-- 自媒体渠道
INSERT INTO media_channel (id, name, platform, account_name, followers_count, status) VALUES
(1, '官方微信公众号',   'WECHAT',      '好物精选店',    52000, 1),
(2, '抖音旗舰店',       'DOUYIN',      '好物精选官方',  128000, 1),
(3, '小红书种草号',     'XIAOHONGSHU', '每日好物推荐',  36000, 1),
(4, '微博官方号',       'WEIBO',       '好物精选',      18000, 1),
(5, 'B站评测号',        'BILIBILI',    '好物开箱测评',  8500, 1);

-- AI营销文案
INSERT INTO marketing_content (product_id, promotion_id, title, content, content_type, keywords, status, publish_channel) VALUES
(1, NULL, '告别线缆束缚，充电就该这么轻松', '还在为找不到充电线而烦恼？这款超薄无线充电器，仅6mm厚度，放在桌面几乎感觉不到它的存在。支持15W快充，iPhone和Android通吃。放上手机的瞬间，充电就开始了——科技改变生活，从告别线缆开始。', 'PRODUCT_DESC', '超薄设计,无线快充,多设备兼容', 'PUBLISHED', 'WECHAT'),
(1, 1, '双11必抢！无线充电器到手仅需69元', '双11大促火热进行中！原价89元的超薄无线充电器，满100减20到手仅需69元！15W快充+超薄设计，给你的桌面做个减法。数量有限，手慢无！', 'AD_COPY', '双11,限时优惠,无线充电', 'PUBLISHED', 'DOUYIN'),
(2, NULL, '一杯温暖，陪你走过四季', '316不锈钢内胆，12小时持久保温。无论是清晨的第一杯咖啡，还是午后的养生花茶，这款便携保温杯都能帮你锁住最佳温度。简约设计，500ml大容量，上班通勤、户外出行，一杯在手，温暖相随。', 'PRODUCT_DESC', '保温杯,316不锈钢,便携', 'PUBLISHED', 'XIAOHONGSHU'),
(3, 2, '数码8折季 | 降噪耳机159.2到手', '蓝牙5.3+主动降噪，通勤党的救赎来了！40小时超长续航，LDAC高清音质，让你沉浸在自己的世界里。数码配件8折活动限时开启，原价199现在只要159.2，错过等一年！', 'AD_COPY', '降噪耳机,蓝牙5.3,折扣', 'DRAFT', 'DOUYIN'),
(NULL, 1, '双11购物攻略：这样买最划算！', '双11来了，如何用最少的钱买到最多的好物？攻略来了！满100减20，满200减50，凑单技巧：无线充电器(89)+保温杯(69)=158元，减20到手138元，比单买省了20块！更多组合等你来发现~', 'SOCIAL_POST', '双11,购物攻略,省钱', 'PUBLISHED', 'WECHAT');

-- 渠道发布记录
INSERT INTO channel_post (channel_id, content_id, title, content, views_count, likes_count, comments_count, shares_count, conversions, status, published_at) VALUES
(1, 1, '告别线缆束缚，充电就该这么轻松', '还在为找不到充电线而烦恼？...', 8500, 320, 45, 128, 35, 'PUBLISHED', '2025-10-28 10:00:00'),
(2, 2, '双11必抢！无线充电器到手仅需69元', '双11大促火热进行中！...', 52000, 2800, 560, 1200, 186, 'PUBLISHED', '2025-11-01 12:00:00'),
(3, 3, '一杯温暖，陪你走过四季', '316不锈钢内胆，12小时持久保温...', 12000, 890, 123, 340, 52, 'PUBLISHED', '2025-10-30 18:00:00'),
(1, 5, '双11购物攻略：这样买最划算！', '双11来了，如何用最少的钱...', 15000, 560, 89, 420, 78, 'PUBLISHED', '2025-11-01 08:00:00');

-- 销售日报
INSERT INTO sales_daily_report (report_date, total_orders, total_amount, total_cost, total_profit, new_customers, avg_order_value, top_product_id, channel_stats) VALUES
('2025-10-29', 2, 9230.00, 3800.00, 5430.00, 2, 4615.00, 1, '{"WECHAT":1,"DOUYIN":1}'),
('2025-10-30', 2, 9520.00, 4100.00, 5420.00, 2, 4760.00, 3, '{"XIAOHONGSHU":1,"DIRECT":1}'),
('2025-10-31', 2, 9050.00, 3600.00, 5450.00, 2, 4525.00, 3, '{"WECHAT":1,"DOUYIN":1}'),
('2025-11-01', 2, 10800.00, 4500.00, 6300.00, 2, 5400.00, 3, '{"WECHAT":1,"XIAOHONGSHU":1}'),
('2025-11-02', 2, 12500.00, 5200.00, 7300.00, 2, 6250.00, 3, '{"WECHAT":1,"DOUYIN":1}'),
('2025-11-03', 3, 12800.00, 5400.00, 7400.00, 3, 4266.67, 1, '{"DIRECT":1,"WECHAT":1,"XIAOHONGSHU":1}'),
('2025-11-04', 5, 14560.00, 5800.00, 8760.00, 5, 2912.00, 1, '{"WECHAT":3,"DOUYIN":2}');

-- API同步日志
INSERT INTO api_sync_log (sync_type, direction, status, records_count, created_at) VALUES
('PRICE_SYNC', 'OUTBOUND', 'SUCCESS', 8,  '2025-11-04 02:00:00'),
('STOCK_SYNC', 'INBOUND',  'SUCCESS', 8,  '2025-11-04 02:05:00'),
('ORDER_SYNC', 'OUTBOUND', 'SUCCESS', 18, '2025-11-04 02:10:00'),
('STOCK_SYNC', 'INBOUND',  'FAILED',  0,  '2025-11-03 02:05:00');