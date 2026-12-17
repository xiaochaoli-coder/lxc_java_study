-- 管理后台操作日志。Flyway V6。

CREATE TABLE admin_operation_log (
  id           BIGINT        NOT NULL,
  operator_id  VARCHAR(32)   NOT NULL,
  action       VARCHAR(32)   NOT NULL,
  target_type  VARCHAR(16)   NOT NULL,
  target_id    VARCHAR(64)   NOT NULL,
  reason       VARCHAR(200)  NOT NULL DEFAULT '',
  detail_json  VARCHAR(1000) NOT NULL DEFAULT '',
  create_time  BIGINT        NOT NULL,
  PRIMARY KEY (id),
  KEY idx_log_operator (operator_id, create_time),
  KEY idx_log_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='后台操作日志';
