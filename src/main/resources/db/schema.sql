-- 建表脚本（换机可复现）

-- ============================================================
-- 城市休闲场馆在线预约与核销平台 —— 建表脚本（MySQL 8+/9.x）
-- 用法：mysql -uroot -p < schema.sql
-- 说明：放在 resources/db/ 下，Spring Boot 不会自动执行（只做版本留档 + 换机重建）
-- ============================================================

CREATE DATABASE IF NOT EXISTS venue_booking DEFAULT CHARACTER SET utf8mb4;
USE venue_booking;

CREATE TABLE IF NOT EXISTS `user` (
                                      id          BIGINT       NOT NULL AUTO_INCREMENT,
                                      username    VARCHAR(50)  NOT NULL,
    password    VARCHAR(100) NOT NULL COMMENT 'BCrypt 密文',
    phone       VARCHAR(20)  NULL,
    role        TINYINT      NOT NULL DEFAULT 0 COMMENT '0 用户 / 1 商家 / 2 管理员',
    create_time DATETIME     NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户';

CREATE TABLE IF NOT EXISTS venue (
                                     id          BIGINT       NOT NULL AUTO_INCREMENT,
                                     name        VARCHAR(100) NOT NULL,
    address     VARCHAR(200) NULL,
    intro       VARCHAR(500) NULL,
    category    VARCHAR(32)  NULL COMMENT '运动分类',
    merchant_id BIGINT       NULL COMMENT '归属商家 user.id，NULL=平台直营',
    status      TINYINT      NULL DEFAULT 1 COMMENT '1 营业 / 0 停业',
    create_time DATETIME     NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_merchant (merchant_id)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='场馆';

CREATE TABLE IF NOT EXISTS `session` (
                                         id           BIGINT   NOT NULL AUTO_INCREMENT,
                                         venue_id     BIGINT   NOT NULL,
                                         start_time   DATETIME NOT NULL,
                                         end_time     DATETIME NOT NULL,
                                         total_quota  INT      NOT NULL,
                                         remain_quota INT      NOT NULL,
                                         status       TINYINT  NULL DEFAULT 1 COMMENT '1 可预约 / 0 停售',
                                         PRIMARY KEY (id),
    KEY idx_venue (venue_id),
    KEY idx_start (start_time)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='场次';

CREATE TABLE IF NOT EXISTS reservation (
                                           id             BIGINT   NOT NULL AUTO_INCREMENT,
                                           user_id        BIGINT   NOT NULL,
                                           session_id     BIGINT   NOT NULL,
                                           verify_code_id BIGINT   NULL,
                                           status         TINYINT  NULL DEFAULT 0 COMMENT '0 待核销 / 1 已核销 / 2 超时释放 / 3 已取消',
                                           create_time    DATETIME NULL DEFAULT CURRENT_TIMESTAMP,
                                           expire_time    DATETIME NULL,
                                           PRIMARY KEY (id),
    KEY idx_user_session (user_id, session_id),
    KEY idx_session (session_id),
    KEY idx_create_time (create_time)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约订单';

CREATE TABLE IF NOT EXISTS verify_code (
                                           id             BIGINT      NOT NULL AUTO_INCREMENT,
                                           code           VARCHAR(32) NOT NULL,
    reservation_id BIGINT      NOT NULL,
    is_used        TINYINT     NULL DEFAULT 0 COMMENT '0 未用 / 1 已核销 / 2 已作废',
    create_time    DATETIME    NULL DEFAULT CURRENT_TIMESTAMP,
    use_time       DATETIME    NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_code (code),
    KEY idx_reservation (reservation_id),
    KEY idx_use_time (use_time)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='核销码';

CREATE TABLE IF NOT EXISTS comment (
                                       id          BIGINT       NOT NULL AUTO_INCREMENT,
                                       user_id     BIGINT       NOT NULL,
                                       venue_id    BIGINT       NOT NULL,
                                       content     VARCHAR(500) NULL,
    rating      TINYINT      NULL COMMENT '1~5 星',
    create_time DATETIME     NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_venue (venue_id)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='场馆评价';