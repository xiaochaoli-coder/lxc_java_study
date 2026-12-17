-- 用户模块。Flyway V1。在空库上执行，不迁移旧表。

CREATE TABLE account_user (
  id                     BIGINT        NOT NULL,
  user_id                VARCHAR(32)   NOT NULL,
  login_name             VARCHAR(20)   NOT NULL,
  password_hash          VARCHAR(100)  NOT NULL,
  username               VARCHAR(20)   NOT NULL,
  icon                   VARCHAR(512)  NOT NULL DEFAULT '',
  introduction           VARCHAR(100)  NOT NULL DEFAULT '',
  background_image       VARCHAR(512)  NOT NULL DEFAULT '',
  email                  VARCHAR(254)  NOT NULL,
  phone                  VARCHAR(11)   NULL,
  role_code              VARCHAR(16)   NOT NULL DEFAULT 'USER',
  status                 TINYINT       NOT NULL DEFAULT 1 COMMENT '1 正常 2 禁用 3 下线',
  comment_ban_end_time   BIGINT        NOT NULL DEFAULT 0,
  review_exempt          TINYINT       NOT NULL DEFAULT 0,
  norm_accepted          TINYINT       NOT NULL DEFAULT 0,
  invite_code            VARCHAR(16)   NOT NULL,
  invited_by_user_id     VARCHAR(32)   NULL,
  locale                 VARCHAR(8)    NULL,
  theme                  VARCHAR(8)    NULL,
  must_change_password   TINYINT       NOT NULL DEFAULT 0,
  fans_count             BIGINT        NOT NULL DEFAULT 0,
  follow_count           BIGINT        NOT NULL DEFAULT 0,
  like_count             BIGINT        NOT NULL DEFAULT 0,
  reposts_count          BIGINT        NOT NULL DEFAULT 0,
  token_version          INT           NOT NULL DEFAULT 0,
  login_fail_count       INT           NOT NULL DEFAULT 0,
  lock_until             BIGINT        NOT NULL DEFAULT 0,
  create_time            BIGINT        NOT NULL,
  update_time            BIGINT        NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_account_user_uid (user_id),
  UNIQUE KEY uk_account_login_name (login_name),
  UNIQUE KEY uk_account_email (email),
  UNIQUE KEY uk_account_phone (phone),
  UNIQUE KEY uk_account_invite_code (invite_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户';

CREATE TABLE account_session (
  id                BIGINT      NOT NULL,
  user_id           VARCHAR(32) NOT NULL,
  refresh_hash      CHAR(64)    NOT NULL,
  expires_at        BIGINT      NOT NULL,
  revoked           TINYINT     NOT NULL DEFAULT 0,
  create_time       BIGINT      NOT NULL,
  last_access_time  BIGINT      NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_refresh_hash (refresh_hash),
  KEY idx_session_user (user_id, revoked)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='登录会话';

CREATE TABLE account_permission (
  user_id          VARCHAR(32) NOT NULL,
  permission_code  VARCHAR(32) NOT NULL,
  create_time      BIGINT      NOT NULL,
  PRIMARY KEY (user_id, permission_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='运营权限包';

CREATE TABLE account_verify_code (
  id          BIGINT       NOT NULL,
  channel     VARCHAR(8)   NOT NULL COMMENT 'EMAIL SMS',
  target      VARCHAR(254) NOT NULL,
  scene       VARCHAR(16)  NOT NULL,
  code_hash   CHAR(64)     NOT NULL,
  expires_at  BIGINT       NOT NULL,
  fail_count  INT          NOT NULL DEFAULT 0,
  used        TINYINT      NOT NULL DEFAULT 0,
  create_time BIGINT       NOT NULL,
  PRIMARY KEY (id),
  KEY idx_verify_target (channel, target, scene, create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='验证码';

CREATE TABLE account_address (
  id           BIGINT       NOT NULL,
  user_id      VARCHAR(32)  NOT NULL,
  receiver     VARCHAR(20)  NOT NULL,
  phone        VARCHAR(11)  NOT NULL,
  province     VARCHAR(32)  NOT NULL,
  city         VARCHAR(32)  NOT NULL,
  district     VARCHAR(32)  NOT NULL,
  detail       VARCHAR(100) NOT NULL,
  is_default   TINYINT      NOT NULL DEFAULT 0,
  create_time  BIGINT       NOT NULL,
  update_time  BIGINT       NOT NULL,
  PRIMARY KEY (id),
  KEY idx_address_user (user_id, update_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='收货地址';

SET @seed_time = 1793059200000;

INSERT INTO account_user (
  id, user_id, login_name, password_hash, username, email, role_code, invite_code, status, create_time, update_time
) VALUES
  (1000, 'u_admin', 'admin',
   '$2b$10$bZWJZVOObvyfPRBz9IyWBu5H69nEFk9z2Qclkb2OUMZvFs6RfYLYu',
   '管理员', 'admin@example.com', 'ADMIN', 'INVADMIN', 1, @seed_time, @seed_time),
  (1001, 'u_1001', 'user1001',
   '$2b$10$Datt7hZjl2wZAwwAiYcSKOyX4ssEjmi2TAUKbpmrJMGJwHupOREn2',
   '示例用户', 'user1001@example.com', 'USER', 'INV1001', 1, @seed_time, @seed_time);
