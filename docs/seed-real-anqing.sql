-- ============================================================
-- 安庆市休闲场馆 —— 种子数据
-- 影响表：venue / session / reservation / verify_code / comment
-- 不影响：user（5 个账号全部保留）
-- 可重复执行：脚本开头会清空上述 5 张表
-- 字符集：UTF-8，执行时必须带 --default-character-set=utf8mb4
-- ============================================================

SET NAMES utf8mb4;

-- ---------- 1. 清空业务数据（保留 user） ----------
DELETE FROM comment;
DELETE FROM verify_code;
DELETE FROM reservation;
DELETE FROM `session`;
DELETE FROM venue;

-- ---------- 2. 场馆：20 家（安庆市区） ----------
INSERT INTO venue (name, address, intro, status, create_time) VALUES
                                                                  ('菱湖全民健身中心·羽毛球馆', '安庆市迎江区菱湖南路 88 号', '12 片标准木地板场地，配更衣室、淋浴间与器材租借，馆内免费停车。', 1, NOW()),
                                                                  ('迎江区全民健身游泳馆', '安庆市迎江区人民路 266 号', '50 米标准泳池 + 25 米训练池，恒温 28℃，配救生员与儿童浅水区。', 1, NOW()),
                                                                  ('宜秀体育中心·篮球馆', '安庆市宜秀区大龙山路 9 号', '2 片室内标准篮球场，木质地板，可承办业余联赛，提供球衣租借。', 1, NOW()),
                                                                  ('振风塔乒乓球俱乐部', '安庆市迎江区沿江东路 12 号', '18 张比赛级球台，教练驻场，支持单打双打，晚间需提前预约。', 1, NOW()),
                                                                  ('大观工人文化宫台球俱乐部', '安庆市大观区龙山路 45 号', '12 张中式八球台，环境安静，提供球杆与巧粉，学生凭证件享优惠。', 1, NOW()),
                                                                  ('菱湖公园·静心瑜伽馆', '安庆市迎江区菱湖公园东门内侧', '瑜伽、普拉提小班课，每班限 12 人，提供瑜伽垫与更衣柜。', 1, NOW()),
                                                                  ('安庆师范大学体育馆·羽毛球', '安庆市宜秀区集贤北路 1318 号', '8 片塑胶场地，校内对外开放，需从西门登记进入。', 1, NOW()),
                                                                  ('皖江大道·悦动健身中心', '安庆市迎江区皖江大道 66 号', '器械区、操课房、动感单车房，支持按次入场与月卡。', 1, NOW()),
                                                                  ('碧桂园·恒温泳池', '安庆市宜秀区天柱山路 18 号', '小区会所恒温泳池，25 米 4 泳道，水温恒定 29℃。', 1, NOW()),
                                                                  ('人民路·星牌台球会所', '安庆市迎江区人民路 188 号', '20 张斯诺克与中式台球台，24 小时营业，含独立包间。', 1, NOW()),
                                                                  ('集贤关·攀岩运动馆', '安庆市宜秀区集贤关路 3 号', '抱石墙 + 顶绳区，最高 8 米，提供全套护具与入门教学。', 1, NOW()),
                                                                  ('龙山路·羽毛球训练营', '安庆市大观区龙山路 102 号', '6 片场地，主打青少年培训，周末开设亲子场。', 1, NOW()),
                                                                  ('迎江寺旁·太极养生馆', '安庆市迎江区沿江东路 6 号', '陈式太极拳、八段锦课程，晨练班 6:30 开始。', 1, NOW()),
                                                                  ('德宽路·青年篮球场', '安庆市大观区德宽路 55 号', '3 片室外塑胶球场，夜间灯光开放至 22:00，免费停车。', 1, NOW()),
                                                                  ('华中东路·乒乓球训练中心', '安庆市迎江区华中东路 20 号', '24 张球台，专业地胶，可预约陪练。', 1, NOW()),
                                                                  ('大龙山·户外拓展基地', '安庆市宜秀区大龙山镇杨桥村', '高空断桥、信任背摔、真人 CS，团队活动需提前 3 天预约。', 1, NOW()),
                                                                  ('吾悦广场·滑板轮滑公园', '安庆市迎江区皖江大道吾悦广场 4F', '室内滑板场与轮滑道，提供护具与教练指导。', 1, NOW()),
                                                                  ('宜城路·拳击格斗馆', '安庆市大观区宜城路 33 号', '拳击、泰拳、体能课，含沙袋区与标准擂台。', 1, NOW()),
                                                                  ('纺织南路·桌游剧本杀馆', '安庆市迎江区纺织南路 9 号', '6 个主题包间，含剧本杀、狼人杀、密室逃脱。', 1, NOW()),
                                                                  ('双井街·传统武术馆', '安庆市大观区双井街 12 号', '少儿武术、散打、女子防身术课程。', 1, NOW());

-- ---------- 3. 场次：明天起 7 天 × 每天 3 场 ----------
INSERT INTO `session` (venue_id, start_time, end_time, total_quota, remain_quota, status)
SELECT v.id,
    TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL d.n DAY), MAKETIME(h.h, 0, 0)),
    TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL d.n DAY), MAKETIME(h.h + 2, 0, 0)),
    CASE WHEN h.h = 19 THEN 20 ELSE 30 END,
       CASE WHEN h.h = 19 THEN 20 ELSE 30 END,
       1
FROM venue v
CROSS JOIN (
  SELECT 1 AS n UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4
  UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7
) d
CROSS JOIN (
  SELECT 10 AS h UNION ALL SELECT 14 UNION ALL SELECT 19
) h;

-- ---------- 4. 取几个变量，避免写死 ID ----------
SET @u1 = COALESCE((SELECT id FROM `user` WHERE username = 'zhangsan'), (SELECT MIN(id) FROM `user`));
SET @u2 = COALESCE((SELECT id FROM `user` WHERE username = 'huanghui'), (SELECT MIN(id) FROM `user`));
SET @u3 = COALESCE((SELECT id FROM `user` WHERE username = 'ohyul'),    (SELECT MIN(id) FROM `user`));
SET @u4 = COALESCE((SELECT id FROM `user` WHERE username = 'woojin'),   (SELECT MIN(id) FROM `user`));
SET @u5 = COALESCE((SELECT id FROM `user` WHERE username = 'Louis'),    (SELECT MIN(id) FROM `user`));

SET @s1  = (SELECT id FROM `session` WHERE venue_id = 1  AND start_time > NOW() ORDER BY start_time LIMIT 1);
SET @s2  = (SELECT id FROM `session` WHERE venue_id = 2  AND start_time > NOW() ORDER BY start_time LIMIT 1);
SET @s3  = (SELECT id FROM `session` WHERE venue_id = 3  AND start_time > NOW() ORDER BY start_time LIMIT 1);
SET @s4  = (SELECT id FROM `session` WHERE venue_id = 4  AND start_time > NOW() ORDER BY start_time LIMIT 1);
SET @s5  = (SELECT id FROM `session` WHERE venue_id = 6  AND start_time > NOW() ORDER BY start_time LIMIT 1);
SET @s6  = (SELECT id FROM `session` WHERE venue_id = 8  AND start_time > NOW() ORDER BY start_time LIMIT 1);
SET @s7  = (SELECT id FROM `session` WHERE venue_id = 10 AND start_time > NOW() ORDER BY start_time LIMIT 1);
SET @s8  = (SELECT id FROM `session` WHERE venue_id = 12 AND start_time > NOW() ORDER BY start_time LIMIT 1);

-- ---------- 5. 预约 + 核销码 ----------
-- 5.1 已核销 3 条
INSERT INTO reservation (user_id, session_id, status, create_time, expire_time)
VALUES (@u1, @s1, 1, NOW() - INTERVAL 2 DAY, NOW() - INTERVAL 1 DAY);
SET @r = LAST_INSERT_ID();
INSERT INTO verify_code (code, reservation_id, is_used, create_time, use_time)
VALUES (CONCAT('AQDEMO', LPAD(1, 26, '0')), @r, 1, NOW() - INTERVAL 2 DAY, NOW() - INTERVAL 1 DAY);

INSERT INTO reservation (user_id, session_id, status, create_time, expire_time)
VALUES (@u2, @s2, 1, NOW() - INTERVAL 3 DAY, NOW() - INTERVAL 2 DAY);
SET @r = LAST_INSERT_ID();
INSERT INTO verify_code (code, reservation_id, is_used, create_time, use_time)
VALUES (CONCAT('AQDEMO', LPAD(2, 26, '0')), @r, 1, NOW() - INTERVAL 3 DAY, NOW() - INTERVAL 2 DAY);

INSERT INTO reservation (user_id, session_id, status, create_time, expire_time)
VALUES (@u3, @s3, 1, NOW() - INTERVAL 4 DAY, NOW() - INTERVAL 3 DAY);
SET @r = LAST_INSERT_ID();
INSERT INTO verify_code (code, reservation_id, is_used, create_time, use_time)
VALUES (CONCAT('AQDEMO', LPAD(3, 26, '0')), @r, 1, NOW() - INTERVAL 4 DAY, NOW() - INTERVAL 3 DAY);

-- 5.2 待核销 3 条（2 小时内有效，可直接拿去核销）
INSERT INTO reservation (user_id, session_id, status, create_time, expire_time)
VALUES (@u4, @s4, 0, NOW(), NOW() + INTERVAL 2 HOUR);
SET @r = LAST_INSERT_ID();
INSERT INTO verify_code (code, reservation_id, is_used, create_time, use_time)
VALUES (CONCAT('AQDEMO', LPAD(4, 26, '0')), @r, 0, NOW(), NULL);

INSERT INTO reservation (user_id, session_id, status, create_time, expire_time)
VALUES (@u5, @s5, 0, NOW(), NOW() + INTERVAL 2 HOUR);
SET @r = LAST_INSERT_ID();
INSERT INTO verify_code (code, reservation_id, is_used, create_time, use_time)
VALUES (CONCAT('AQDEMO', LPAD(5, 26, '0')), @r, 0, NOW(), NULL);

INSERT INTO reservation (user_id, session_id, status, create_time, expire_time)
VALUES (@u1, @s6, 0, NOW(), NOW() + INTERVAL 2 HOUR);
SET @r = LAST_INSERT_ID();
INSERT INTO verify_code (code, reservation_id, is_used, create_time, use_time)
VALUES (CONCAT('AQDEMO', LPAD(6, 26, '0')), @r, 0, NOW(), NULL);

-- 5.3 超时释放 1 条
INSERT INTO reservation (user_id, session_id, status, create_time, expire_time)
VALUES (@u2, @s7, 2, NOW() - INTERVAL 2 HOUR, NOW() - INTERVAL 1 HOUR);
SET @r = LAST_INSERT_ID();
INSERT INTO verify_code (code, reservation_id, is_used, create_time, use_time)
VALUES (CONCAT('AQDEMO', LPAD(7, 26, '0')), @r, 2, NOW() - INTERVAL 2 HOUR, NULL);

-- 5.4 已取消 1 条
INSERT INTO reservation (user_id, session_id, status, create_time, expire_time)
VALUES (@u3, @s8, 3, NOW() - INTERVAL 1 HOUR, NOW() + INTERVAL 2 HOUR);
SET @r = LAST_INSERT_ID();
INSERT INTO verify_code (code, reservation_id, is_used, create_time, use_time)
VALUES (CONCAT('AQDEMO', LPAD(8, 26, '0')), @r, 2, NOW() - INTERVAL 1 HOUR, NULL);

-- ---------- 6. 评论 8 条 ----------
INSERT INTO comment (user_id, venue_id, content, rating, create_time) VALUES
                                                                          (@u1, 1, '场地很干净，木地板弹性不错，晚上人多建议提前一天约。', 5, NOW() - INTERVAL 5 DAY),
                                                                          (@u1, 2, '泳池水质好，救生员一直在岗，带孩子来也放心。', 4, NOW() - INTERVAL 3 DAY),
                                                                          (@u2, 2, '水温合适，更衣柜有点紧张，建议早到十分钟。', 4, NOW() - INTERVAL 4 DAY),
                                                                          (@u2, 3, '篮球馆灯光足，木地板防滑，打全场很舒服。', 5, NOW() - INTERVAL 2 DAY),
                                                                          (@u3, 3, '周末场地比较抢手，提前三天看才有空位。', 3, NOW() - INTERVAL 6 DAY),
                                                                          (@u3, 1, '停车方便，器材租借 10 块钱，性价比可以。', 4, NOW() - INTERVAL 1 DAY),
                                                                          (@u4, 4, '球台平整，巧粉和球杆都免费，老板人不错。', 5, NOW() - INTERVAL 2 DAY),
                                                                          (@u5, 6, '小班课人不多，教练会纠正动作，体验很好。', 5, NOW() - INTERVAL 3 DAY);

-- ---------- 7. 按订单重算剩余名额，保证数据自洽 ----------
UPDATE `session` s
SET s.remain_quota = s.total_quota - (
    SELECT COUNT(*) FROM reservation r
    WHERE r.session_id = s.id AND r.status IN (0, 1)
);

-- ---------- 8. 自检 ----------
SELECT (SELECT COUNT(*) FROM venue)       AS 场馆数,
       (SELECT COUNT(*) FROM `session`)   AS 场次数,
       (SELECT COUNT(*) FROM reservation) AS 预约数,
       (SELECT COUNT(*) FROM verify_code) AS 核销码数,
       (SELECT COUNT(*) FROM comment)     AS 评论数,
       (SELECT COUNT(*) FROM `user`)      AS 用户数_应仍为5;

SELECT v.name AS 场馆, s.start_time AS 开始, s.remain_quota AS 余量, s.total_quota AS 总量
FROM `session` s JOIN venue v ON v.id = s.venue_id
ORDER BY s.start_time LIMIT 5;

SELECT r.id AS 订单, u.username AS 用户, r.status AS 状态,
       vc.code AS 核销码, r.expire_time AS 过期时间
FROM reservation r
         JOIN `user` u ON u.id = r.user_id
         LEFT JOIN verify_code vc ON vc.reservation_id = r.id
ORDER BY r.id;

UPDATE venue SET category = CASE
                                WHEN name LIKE '%羽毛球%'                                THEN '羽毛球'
                                WHEN name LIKE '%游泳%' OR name LIKE '%泳池%'             THEN '游泳'
                                WHEN name LIKE '%篮球%'                                  THEN '篮球'
                                WHEN name LIKE '%乒乓%'                                  THEN '乒乓球'
                                WHEN name LIKE '%台球%' OR name LIKE '%斯诺克%'           THEN '台球'
                                WHEN name LIKE '%瑜伽%' OR name LIKE '%太极%' OR name LIKE '%养生%' OR name LIKE '%普拉提%' THEN '瑜伽养生'
                                WHEN name LIKE '%健身%' OR name LIKE '%器械%'             THEN '健身'
                                WHEN name LIKE '%攀岩%' OR name LIKE '%拓展%' OR name LIKE '%抱石%' THEN '攀岩拓展'
                                WHEN name LIKE '%滑板%' OR name LIKE '%轮滑%'             THEN '滑板轮滑'
                                WHEN name LIKE '%拳击%' OR name LIKE '%格斗%' OR name LIKE '%散打%' OR name LIKE '%泰拳%' THEN '拳击格斗'
                                WHEN name LIKE '%桌游%' OR name LIKE '%剧本%' OR name LIKE '%密室%' OR name LIKE '%狼人%' THEN '桌游剧本'
                                WHEN name LIKE '%武术%' OR name LIKE '%防身%'             THEN '武术'
                                ELSE '综合场馆'
    END;


UPDATE venue SET merchant_id = (SELECT id FROM user WHERE username = 'shangjia')
WHERE name IN ('菱湖全民健身中心·羽毛球馆', '迎江区全民健身游泳馆', '宜秀体育中心·篮球馆');