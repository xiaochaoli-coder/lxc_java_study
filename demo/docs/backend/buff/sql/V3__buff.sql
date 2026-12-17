-- Buff 中心。Flyway V3。

CREATE TABLE buff_account (
  user_id        VARCHAR(32)  NOT NULL,
  available      BIGINT       NOT NULL DEFAULT 0,
  pending        BIGINT       NOT NULL DEFAULT 0,
  order_hold     BIGINT       NOT NULL DEFAULT 0,
  clawback       BIGINT       NOT NULL DEFAULT 0,
  frozen         TINYINT      NOT NULL DEFAULT 0,
  frozen_reason  VARCHAR(200) NOT NULL DEFAULT '',
  create_time    BIGINT       NOT NULL,
  update_time    BIGINT       NOT NULL,
  PRIMARY KEY (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Buff 账户';

CREATE TABLE buff_lot (
  id           BIGINT       NOT NULL,
  user_id      VARCHAR(32)  NOT NULL,
  amount_left  BIGINT       NOT NULL,
  expire_at    BIGINT       NOT NULL DEFAULT 0,
  state        VARCHAR(16)  NOT NULL,
  source       VARCHAR(32)  NOT NULL,
  source_id    VARCHAR(64)  NOT NULL DEFAULT '',
  order_id     BIGINT       NOT NULL DEFAULT 0,
  reminded     TINYINT      NOT NULL DEFAULT 0 COMMENT '到期前提醒已发送',
  create_time  BIGINT       NOT NULL,
  PRIMARY KEY (id),
  KEY idx_lot_user (user_id, state, expire_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Buff 批次';

CREATE TABLE buff_ledger (
  id               BIGINT       NOT NULL,
  user_id          VARCHAR(32)  NOT NULL,
  amount           BIGINT       NOT NULL,
  available_after  BIGINT       NOT NULL,
  scene            VARCHAR(32)  NOT NULL,
  params_json      VARCHAR(500) NOT NULL DEFAULT '',
  ref_type         VARCHAR(16)  NOT NULL DEFAULT 'NONE',
  ref_id           VARCHAR(64)  NOT NULL DEFAULT '',
  create_time      BIGINT       NOT NULL,
  PRIMARY KEY (id),
  KEY idx_ledger_user (user_id, create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Buff 流水';

CREATE TABLE buff_rule (
  id              TINYINT      NOT NULL,
  buff_per_yuan   INT          NOT NULL,
  deduct_percent  INT          NOT NULL,
  expire_days     INT          NOT NULL,
  tip_min         INT          NOT NULL,
  tip_options     VARCHAR(64)  NOT NULL,
  tip_out_daily   INT          NOT NULL,
  tip_in_daily    INT          NOT NULL,
  update_time     BIGINT       NOT NULL,
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Buff 全局规则';

CREATE TABLE buff_reward_rule (
  action_code   VARCHAR(32) NOT NULL,
  amount        INT         NOT NULL,
  daily_limit   INT         NOT NULL,
  once_per_biz  TINYINT     NOT NULL,
  PRIMARY KEY (action_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Buff 奖励规则';

CREATE TABLE buff_grant (
  id           BIGINT       NOT NULL,
  user_id      VARCHAR(32)  NOT NULL,
  action_code  VARCHAR(32)  NOT NULL,
  biz_id       VARCHAR(64)  NOT NULL,
  amount       INT          NOT NULL,
  clawed       TINYINT      NOT NULL DEFAULT 0,
  create_time  BIGINT       NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_grant_once (user_id, action_code, biz_id),
  KEY idx_grant_user_day (user_id, action_code, create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='已发放奖励';

CREATE TABLE buff_sign_in (
  user_id   VARCHAR(32) NOT NULL,
  sign_day  CHAR(8)     NOT NULL,
  streak    INT         NOT NULL,
  PRIMARY KEY (user_id, sign_day)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='签到';

INSERT INTO buff_rule (
  id, buff_per_yuan, deduct_percent, expire_days, tip_min, tip_options, tip_out_daily, tip_in_daily, update_time
) VALUES (1, 100, 30, 365, 10, '10,50,100', 200, 500, 1793059200000);

INSERT INTO buff_reward_rule (action_code, amount, daily_limit, once_per_biz) VALUES
  ('SIGN_IN', 5, 1, 0),
  ('SIGN_IN_BONUS', 20, 1, 0),
  ('POST_MEDIA', 10, 3, 1),
  ('POST_ARTICLE', 20, 2, 1),
  ('GUIDE_EXTRA', 10, 3, 1),
  ('FEATURED', 50, 0, 1),
  ('POST_LIKED', 1, 20, 0),
  ('COMMENT', 1, 10, 0),
  ('COMMENT_LIKED', 1, 10, 0),
  ('ANSWER', 30, 5, 0),
  ('INVITE', 30, 0, 1);
