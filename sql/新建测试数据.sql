-- ============================================================
-- 电商运营系统 - 当前日期测试数据补充脚本
-- 执行前请确保已执行原始 init.sql
-- 日期基于执行时的当天，使用 CURDATE() / NOW() 动态生成
-- ============================================================

USE ecommerce_ops;

-- ============================================================
-- 一、近7日订单数据（让销售趋势图有数据）
-- ============================================================

INSERT INTO order_info (order_no, customer_name, customer_phone, customer_addr,
    total_amount, discount_amount, pay_amount, status, promotion_id,
    channel_source, paid_at, shipped_at, completed_at, created_at) VALUES

-- 今天的订单（PENDING / PAID）
(CONCAT('ORDTEST', DATE_FORMAT(NOW(),'%Y%m%d'), '001'), '刘晓明', '13900001001', '北京市海淀区中关村大街1号',
  199.00, 0.00, 199.00, 'PAID', NULL, 'WECHAT',
  DATE_SUB(NOW(), INTERVAL 2 HOUR), NULL, NULL,
  DATE_SUB(NOW(), INTERVAL 3 HOUR)),

(CONCAT('ORDTEST', DATE_FORMAT(NOW(),'%Y%m%d'), '002'), '陈小雨', '13900002002', '上海市静安区南京西路88号',
  258.00, 50.00, 208.00, 'PAID', 1, 'DOUYIN',
  DATE_SUB(NOW(), INTERVAL 1 HOUR), NULL, NULL,
  DATE_SUB(NOW(), INTERVAL 90 MINUTE)),

(CONCAT('ORDTEST', DATE_FORMAT(NOW(),'%Y%m%d'), '003'), '王大力', '13900003003', '广州市越秀区中山路12号',
  89.00, 0.00, 89.00, 'PENDING', NULL, 'XIAOHONGSHU',
  NULL, NULL, NULL,
  DATE_SUB(NOW(), INTERVAL 30 MINUTE)),

(CONCAT('ORDTEST', DATE_FORMAT(NOW(),'%Y%m%d'), '004'), '李梦琪', '13900004004', '深圳市福田区华强北路33号',
  348.00, 50.00, 298.00, 'PAID', 1, 'WECHAT',
  DATE_SUB(NOW(), INTERVAL 45 MINUTE), NULL, NULL,
  DATE_SUB(NOW(), INTERVAL 1 HOUR)),

(CONCAT('ORDTEST', DATE_FORMAT(NOW(),'%Y%m%d'), '005'), '张文博', '13900005005', '杭州市滨江区网商路699号',
  159.00, 0.00, 159.00, 'PAID', NULL, 'DIRECT',
  DATE_SUB(NOW(), INTERVAL 20 MINUTE), NULL, NULL,
  DATE_SUB(NOW(), INTERVAL 40 MINUTE)),

-- 昨天的订单
(CONCAT('ORDTEST', DATE_FORMAT(DATE_SUB(CURDATE(),INTERVAL 1 DAY),'%Y%m%d'), '001'), '赵小强', '13900006006', '成都市武侯区天府大道100号',
  199.00, 15.00, 184.00, 'COMPLETED', 4, 'WECHAT',
  DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 20 HOUR), DATE_SUB(NOW(), INTERVAL 16 HOUR),
  DATE_ADD(CURDATE(), INTERVAL -1 DAY)),

(CONCAT('ORDTEST', DATE_FORMAT(DATE_SUB(CURDATE(),INTERVAL 1 DAY),'%Y%m%d'), '002'), '孙丽娜', '13900007007', '武汉市洪山区珞瑜路111号',
  318.00, 50.00, 268.00, 'COMPLETED', 1, 'DOUYIN',
  DATE_SUB(NOW(), INTERVAL 23 HOUR), DATE_SUB(NOW(), INTERVAL 22 HOUR), DATE_SUB(NOW(), INTERVAL 18 HOUR),
  DATE_ADD(CURDATE(), INTERVAL -1 DAY)),

(CONCAT('ORDTEST', DATE_FORMAT(DATE_SUB(CURDATE(),INTERVAL 1 DAY),'%Y%m%d'), '003'), '林海涛', '13900008008', '南京市玄武区中山路200号',
  89.00, 0.00, 89.00, 'SHIPPED', NULL, 'XIAOHONGSHU',
  DATE_SUB(NOW(), INTERVAL 22 HOUR), DATE_SUB(NOW(), INTERVAL 20 HOUR), NULL,
  DATE_ADD(CURDATE(), INTERVAL -1 DAY)),

-- 前天
(CONCAT('ORDTEST', DATE_FORMAT(DATE_SUB(CURDATE(),INTERVAL 2 DAY),'%Y%m%d'), '001'), '周晓燕', '13900009009', '西安市雁塔区高新路5号',
  448.00, 50.00, 398.00, 'COMPLETED', 1, 'WECHAT',
  DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 44 HOUR), DATE_SUB(NOW(), INTERVAL 40 HOUR),
  DATE_ADD(CURDATE(), INTERVAL -2 DAY)),

(CONCAT('ORDTEST', DATE_FORMAT(DATE_SUB(CURDATE(),INTERVAL 2 DAY),'%Y%m%d'), '002'), '吴建国', '13900010010', '重庆市渝中区解放碑1号',
  69.00, 0.00, 69.00, 'COMPLETED', NULL, 'DOUYIN',
  DATE_SUB(NOW(), INTERVAL 47 HOUR), DATE_SUB(NOW(), INTERVAL 46 HOUR), DATE_SUB(NOW(), INTERVAL 42 HOUR),
  DATE_ADD(CURDATE(), INTERVAL -2 DAY)),

-- 3天前
(CONCAT('ORDTEST', DATE_FORMAT(DATE_SUB(CURDATE(),INTERVAL 3 DAY),'%Y%m%d'), '001'), '郑志远', '13900011011', '长沙市岳麓区麓谷大道88号',
  358.00, 50.00, 308.00, 'COMPLETED', 1, 'DIRECT',
  DATE_SUB(NOW(), INTERVAL 71 HOUR), DATE_SUB(NOW(), INTERVAL 69 HOUR), DATE_SUB(NOW(), INTERVAL 65 HOUR),
  DATE_ADD(CURDATE(), INTERVAL -3 DAY)),

(CONCAT('ORDTEST', DATE_FORMAT(DATE_SUB(CURDATE(),INTERVAL 3 DAY),'%Y%m%d'), '002'), '王芳芳', '13900012012', '青岛市市南区香港中路77号',
  159.00, 20.00, 139.00, 'COMPLETED', 1, 'WECHAT',
  DATE_SUB(NOW(), INTERVAL 72 HOUR), DATE_SUB(NOW(), INTERVAL 70 HOUR), DATE_SUB(NOW(), INTERVAL 66 HOUR),
  DATE_ADD(CURDATE(), INTERVAL -3 DAY)),

(CONCAT('ORDTEST', DATE_FORMAT(DATE_SUB(CURDATE(),INTERVAL 3 DAY),'%Y%m%d'), '003'), '陈建华', '13900013013', '厦门市思明区湖滨路33号',
  49.00, 0.00, 49.00, 'COMPLETED', 3, 'XIAOHONGSHU',
  DATE_SUB(NOW(), INTERVAL 74 HOUR), NULL, DATE_SUB(NOW(), INTERVAL 64 HOUR),
  DATE_ADD(CURDATE(), INTERVAL -3 DAY)),

-- 4天前
(CONCAT('ORDTEST', DATE_FORMAT(DATE_SUB(CURDATE(),INTERVAL 4 DAY),'%Y%m%d'), '001'), '刘建平', '13900014014', '合肥市蜀山区天鹅湖路8号',
  199.00, 0.00, 159.20, 'COMPLETED', 2, 'DOUYIN',
  DATE_SUB(NOW(), INTERVAL 96 HOUR), DATE_SUB(NOW(), INTERVAL 94 HOUR), DATE_SUB(NOW(), INTERVAL 90 HOUR),
  DATE_ADD(CURDATE(), INTERVAL -4 DAY)),

(CONCAT('ORDTEST', DATE_FORMAT(DATE_SUB(CURDATE(),INTERVAL 4 DAY),'%Y%m%d'), '002'), '张丽霞', '13900015015', '济南市历下区泉城路66号',
  248.00, 50.00, 198.00, 'COMPLETED', 1, 'WECHAT',
  DATE_SUB(NOW(), INTERVAL 97 HOUR), DATE_SUB(NOW(), INTERVAL 95 HOUR), DATE_SUB(NOW(), INTERVAL 91 HOUR),
  DATE_ADD(CURDATE(), INTERVAL -4 DAY)),

-- 5天前
(CONCAT('ORDTEST', DATE_FORMAT(DATE_SUB(CURDATE(),INTERVAL 5 DAY),'%Y%m%d'), '001'), '李志强', '13900016016', '郑州市金水区花园路11号',
  89.00, 0.00, 89.00, 'COMPLETED', NULL, 'WECHAT',
  DATE_SUB(NOW(), INTERVAL 120 HOUR), DATE_SUB(NOW(), INTERVAL 118 HOUR), DATE_SUB(NOW(), INTERVAL 114 HOUR),
  DATE_ADD(CURDATE(), INTERVAL -5 DAY)),

(CONCAT('ORDTEST', DATE_FORMAT(DATE_SUB(CURDATE(),INTERVAL 5 DAY),'%Y%m%d'), '002'), '王雪梅', '13900017017', '福州市鼓楼区湖东路22号',
  129.00, 15.00, 114.00, 'COMPLETED', 4, 'XIAOHONGSHU',
  DATE_SUB(NOW(), INTERVAL 121 HOUR), DATE_SUB(NOW(), INTERVAL 119 HOUR), DATE_SUB(NOW(), INTERVAL 115 HOUR),
  DATE_ADD(CURDATE(), INTERVAL -5 DAY)),

(CONCAT('ORDTEST', DATE_FORMAT(DATE_SUB(CURDATE(),INTERVAL 5 DAY),'%Y%m%d'), '003'), '陈明亮', '13900018018', '宁波市鄞州区环城南路5号',
  358.00, 50.00, 308.00, 'COMPLETED', 1, 'DOUYIN',
  DATE_SUB(NOW(), INTERVAL 122 HOUR), DATE_SUB(NOW(), INTERVAL 120 HOUR), DATE_SUB(NOW(), INTERVAL 116 HOUR),
  DATE_ADD(CURDATE(), INTERVAL -5 DAY)),

-- 6天前
(CONCAT('ORDTEST', DATE_FORMAT(DATE_SUB(CURDATE(),INTERVAL 6 DAY),'%Y%m%d'), '001'), '赵建伟', '13900019019', '苏州市姑苏区人民路300号',
  39.00, 0.00, 39.00, 'COMPLETED', NULL, 'DIRECT',
  DATE_SUB(NOW(), INTERVAL 144 HOUR), DATE_SUB(NOW(), INTERVAL 142 HOUR), DATE_SUB(NOW(), INTERVAL 140 HOUR),
  DATE_ADD(CURDATE(), INTERVAL -6 DAY)),

(CONCAT('ORDTEST', DATE_FORMAT(DATE_SUB(CURDATE(),INTERVAL 6 DAY),'%Y%m%d'), '002'), '孙晓峰', '13900020020', '无锡市梁溪区中山路100号',
  178.00, 20.00, 158.00, 'COMPLETED', 1, 'WECHAT',
  DATE_SUB(NOW(), INTERVAL 145 HOUR), DATE_SUB(NOW(), INTERVAL 143 HOUR), DATE_SUB(NOW(), INTERVAL 141 HOUR),
  DATE_ADD(CURDATE(), INTERVAL -6 DAY));


-- ============================================================
-- 二、新订单的订单明细（对应上面新增的订单）
-- ============================================================

-- 获取刚插入订单的ID区间（假设原来最大ID是18，新数据从19开始）
-- 今天的5笔订单
INSERT INTO order_item (order_id, product_id, product_name, product_price, quantity, subtotal)
SELECT id, 3, '蓝牙5.3降噪耳机', 199.00, 1, 199.00 FROM order_info WHERE order_no = CONCAT('ORDTEST', DATE_FORMAT(NOW(),'%Y%m%d'), '001');
INSERT INTO order_item (order_id, product_id, product_name, product_price, quantity, subtotal)
SELECT id, 3, '蓝牙5.3降噪耳机', 199.00, 1, 199.00 FROM order_info WHERE order_no = CONCAT('ORDTEST', DATE_FORMAT(NOW(),'%Y%m%d'), '002');
INSERT INTO order_item (order_id, product_id, product_name, product_price, quantity, subtotal)
SELECT id, 7, '折叠式手机支架', 29.00, 2, 58.00 FROM order_info WHERE order_no = CONCAT('ORDTEST', DATE_FORMAT(NOW(),'%Y%m%d'), '002');
INSERT INTO order_item (order_id, product_id, product_name, product_price, quantity, subtotal)
SELECT id, 1, '超薄无线充电器', 89.00, 1, 89.00 FROM order_info WHERE order_no = CONCAT('ORDTEST', DATE_FORMAT(NOW(),'%Y%m%d'), '003');
INSERT INTO order_item (order_id, product_id, product_name, product_price, quantity, subtotal)
SELECT id, 3, '蓝牙5.3降噪耳机', 199.00, 1, 199.00 FROM order_info WHERE order_no = CONCAT('ORDTEST', DATE_FORMAT(NOW(),'%Y%m%d'), '004');
INSERT INTO order_item (order_id, product_id, product_name, product_price, quantity, subtotal)
SELECT id, 4, '智能运动手环', 159.00, 1, 159.00 FROM order_info WHERE order_no = CONCAT('ORDTEST', DATE_FORMAT(NOW(),'%Y%m%d'), '004');
INSERT INTO order_item (order_id, product_id, product_name, product_price, quantity, subtotal)
SELECT id, 4, '智能运动手环', 159.00, 1, 159.00 FROM order_info WHERE order_no = CONCAT('ORDTEST', DATE_FORMAT(NOW(),'%Y%m%d'), '005');

-- ============================================================
-- 三、更新销售日报（近7天，让分析页面有趋势数据）
-- ============================================================

-- 先删除已有当前日期附近可能存在的记录（避免冲突）
DELETE FROM sales_daily_report WHERE report_date >= DATE_SUB(CURDATE(), INTERVAL 7 DAY);

INSERT INTO sales_daily_report (report_date, total_orders, total_amount, total_cost, total_profit, new_customers, return_customers, avg_order_value, top_product_id, channel_stats) VALUES
(DATE_SUB(CURDATE(), INTERVAL 6 DAY), 2, 394.00, 155.00, 239.00, 2, 0, 197.00, 1, '{"DIRECT":1,"WECHAT":1}'),
(DATE_SUB(CURDATE(), INTERVAL 5 DAY), 3, 586.20, 218.00, 368.20, 3, 0, 195.40, 3, '{"WECHAT":1,"XIAOHONGSHU":1,"DOUYIN":1}'),
(DATE_SUB(CURDATE(), INTERVAL 4 DAY), 2, 554.20, 202.00, 352.20, 2, 1, 277.10, 3, '{"WECHAT":1,"DOUYIN":1}'),
(DATE_SUB(CURDATE(), INTERVAL 3 DAY), 3, 694.00, 265.00, 429.00, 3, 0, 231.33, 1, '{"DIRECT":1,"WECHAT":1,"XIAOHONGSHU":1}'),
(DATE_SUB(CURDATE(), INTERVAL 2 DAY), 2, 564.00, 215.00, 349.00, 2, 1, 282.00, 3, '{"WECHAT":1,"DOUYIN":1}'),
(DATE_SUB(CURDATE(), INTERVAL 1 DAY), 3, 640.00, 245.00, 395.00, 3, 0, 213.33, 3, '{"WECHAT":1,"DOUYIN":1,"XIAOHONGSHU":1}'),
(CURDATE(),                            5, 953.00, 357.00, 596.00, 5, 0, 190.60, 3, '{"WECHAT":2,"DOUYIN":1,"XIAOHONGSHU":1,"DIRECT":1}');


-- ============================================================
-- 四、新增促销活动（当前有效的，让促销页面有进行中的数据）
-- ============================================================

INSERT INTO promotion (name, type, description, rules, start_time, end_time, status, target_products, budget) VALUES
('春季焕新满减活动',   'FULL_REDUCE',
  '全场满100减20，满200减50，满300减80',
  '满100元减20元，满200元减50元，满300元减80元，全场通用，不与其他优惠叠加',
  DATE_SUB(NOW(), INTERVAL 3 DAY),
  DATE_ADD(NOW(), INTERVAL 7 DAY),
  'ACTIVE', NULL, 5000.00),

('数码配件限时折扣',   'DISCOUNT',
  '耳机、手环等数码品类全场85折',
  '数码品类8.5折，限时7天',
  DATE_SUB(NOW(), INTERVAL 1 DAY),
  DATE_ADD(NOW(), INTERVAL 6 DAY),
  'ACTIVE', '[1,3,4,5,7,8]', 3000.00),

('新品首发秒杀',       'FLASH_SALE',
  '智能运动手环限量50件秒杀价99元',
  '限量50件，秒杀价99元，每人限购1件',
  DATE_ADD(NOW(), INTERVAL 1 DAY),
  DATE_ADD(NOW(), INTERVAL 2 DAY),
  'DRAFT', '[4]', 1500.00),

('会员专享折上折',     'DISCOUNT',
  '注册会员额外享受9折优惠',
  '注册会员享9折，可与满减叠加使用',
  DATE_ADD(NOW(), INTERVAL 3 DAY),
  DATE_ADD(NOW(), INTERVAL 30 DAY),
  'DRAFT', NULL, 10000.00);


-- ============================================================
-- 五、新增渠道发布记录（让渠道管理页面有数据）
-- ============================================================

INSERT INTO channel_post (channel_id, content_id, title, content, views_count, likes_count, comments_count, shares_count, conversions, status, published_at) VALUES
(2, 2, '春季必买！数码好物大盘点', '春天到了，给自己添置几件实用好物吧！', 38000, 1800, 320, 890, 142, 'PUBLISHED', DATE_SUB(NOW(), INTERVAL 2 DAY)),
(3, 3, '我的桌面好物分享 | 超薄无线充电器', '分享一下最近入手的桌面好物！', 18500, 1200, 210, 560, 89, 'PUBLISHED', DATE_SUB(NOW(), INTERVAL 3 DAY)),
(1, 1, '春季好物推荐 | 充电就该这么轻松', '整理了一期春季好物推荐，无线充电器必须上榜！', 9200, 420, 68, 185, 41, 'PUBLISHED', DATE_SUB(NOW(), INTERVAL 4 DAY)),
(4, NULL, '双重好物 | 保温杯+耳机组合推荐', '今天来给大家安利两件神器，一个充电一个喝水，生活品质直接拉满！', 6800, 280, 45, 120, 28, 'PUBLISHED', DATE_SUB(NOW(), INTERVAL 1 DAY)),
(5, 3, '开箱测评：便携保温杯真的值吗？', '最近测评了这款316不锈钢保温杯', 22000, 950, 180, 380, 65, 'PUBLISHED', DATE_SUB(NOW(), INTERVAL 5 DAY));


-- ============================================================
-- 六、验证查询（可选，确认数据插入成功）
-- ============================================================

-- 今日订单统计
SELECT '今日订单' as label, COUNT(*) as cnt, SUM(pay_amount) as total
FROM order_info
WHERE DATE(created_at) = CURDATE();

-- 近7日每天订单数
SELECT DATE(created_at) as dt, COUNT(*) as cnt, SUM(pay_amount) as total
FROM order_info
WHERE created_at >= DATE_SUB(CURDATE(), INTERVAL 6 DAY)
GROUP BY DATE(created_at)
ORDER BY dt;

-- 进行中的活动
SELECT name, type, status, start_time, end_time
FROM promotion
WHERE status = 'ACTIVE';