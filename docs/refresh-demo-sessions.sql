-- ============================================================
-- 演示数据保鲜：把全部场次整体平移到"明天起 7 天"
-- 可反复执行；不删任何数据（user / venue / reservation / verify_code / comment 全部保留）
-- 用法：mysql -uroot -p --default-character-set=utf8mb4 -D venue_booking < docs/refresh-demo-sessions.sql
-- ============================================================
USE venue_booking;

-- ① 想让第一天是"今天"，把下面的 INTERVAL 1 DAY 改成 INTERVAL 0 DAY
SET @first_day := DATE_ADD(CURDATE(), INTERVAL 1 DAY);

-- ② 算出需要往前推几天（用 MIN 而不是 MAX，保证最早那批落在 @first_day）
SELECT @shift := DATEDIFF(@first_day, DATE(MIN(start_time))) FROM `session`;

-- ③ 只允许"往后平移"，绝不往回挪（防止重复执行把数据越推越远 / 推回过去）
SET @shift := GREATEST(@shift, 0);

-- ④ 平移
UPDATE `session`
SET start_time = DATE_ADD(start_time, INTERVAL @shift DAY),
    end_time   = DATE_ADD(end_time,   INTERVAL @shift DAY)
WHERE @shift <> 0;

-- ⑤ 验证：第一行应该 > 0，第二行日期应从明天开始、共 7 天
SELECT COUNT(*) AS 可预约场次
FROM `session`
WHERE status = 1 AND remain_quota > 0 AND start_time > NOW();

SELECT DATE(start_time) AS 日期, COUNT(*) AS 场次数
FROM `session`
GROUP BY DATE(start_time)
ORDER BY 日期;