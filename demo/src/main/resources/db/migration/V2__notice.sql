-- 统一通知。Flyway V2，在用户表之后执行。

CREATE TABLE site_notice (
  id             BIGINT        NOT NULL,
  user_id        VARCHAR(32)   NOT NULL,
  category       VARCHAR(16)   NOT NULL COMMENT 'INTERACTION BUFF TRADE',
  event_code     VARCHAR(32)   NOT NULL,
  params_json    VARCHAR(2000) NOT NULL,
  link_type      VARCHAR(16)   NOT NULL,
  link_id        VARCHAR(64)   NOT NULL DEFAULT '',
  aggregate_key  VARCHAR(64)   NULL,
  read_flag      TINYINT       NOT NULL DEFAULT 0 COMMENT '0 未读 1 已读',
  create_time    BIGINT        NOT NULL,
  update_time    BIGINT        NOT NULL,
  read_time      BIGINT        NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  UNIQUE KEY uk_notice_aggregate (user_id, aggregate_key),
  KEY idx_notice_user (user_id, category, read_flag, update_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='全站通知';
