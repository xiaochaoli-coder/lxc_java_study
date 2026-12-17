-- 社区。Flyway V4。

CREATE TABLE game (
  id           BIGINT       NOT NULL,
  name         VARCHAR(30)  NOT NULL,
  cover_url    VARCHAR(512) NOT NULL DEFAULT '',
  intro        VARCHAR(500) NOT NULL DEFAULT '',
  platforms    VARCHAR(100) NOT NULL COMMENT '逗号分隔，至少一个',
  version_name VARCHAR(32)  NOT NULL DEFAULT '',
  developer    VARCHAR(50)  NOT NULL DEFAULT '',
  publisher    VARCHAR(50)  NOT NULL DEFAULT '',
  status       TINYINT      NOT NULL DEFAULT 1 COMMENT '1 上架 0 下架',
  sort_no      INT          NOT NULL DEFAULT 0,
  create_time  BIGINT       NOT NULL,
  update_time  BIGINT       NOT NULL,
  PRIMARY KEY (id),
  KEY idx_game_status (status, sort_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='游戏';

CREATE TABLE game_application (
  id           BIGINT       NOT NULL,
  user_id      VARCHAR(32)  NOT NULL,
  name         VARCHAR(30)  NOT NULL,
  platforms    VARCHAR(100) NOT NULL,
  status       VARCHAR(16)  NOT NULL COMMENT 'PENDING ACCEPTED REJECTED',
  reason       VARCHAR(200) NOT NULL DEFAULT '',
  game_id      BIGINT       NOT NULL DEFAULT 0,
  create_time  BIGINT       NOT NULL,
  update_time  BIGINT       NOT NULL,
  PRIMARY KEY (id),
  KEY idx_game_app_status (status, create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='游戏收录申请';

CREATE TABLE community_post (
  id              BIGINT        NOT NULL,
  author_id       VARCHAR(32)   NOT NULL,
  form            VARCHAR(16)   NOT NULL,
  category        VARCHAR(16)   NOT NULL,
  official        TINYINT       NOT NULL DEFAULT 0,
  title           VARCHAR(50)   NOT NULL DEFAULT '',
  content         MEDIUMTEXT    NOT NULL,
  game_id         BIGINT        NOT NULL DEFAULT 0,
  version_text    VARCHAR(32)   NOT NULL DEFAULT '',
  platforms       VARCHAR(100)  NOT NULL DEFAULT '',
  status          VARCHAR(16)   NOT NULL,
  reason          VARCHAR(200)  NOT NULL DEFAULT '',
  comment_open    TINYINT       NOT NULL DEFAULT 1,
  featured        TINYINT       NOT NULL DEFAULT 0,
  profile_pinned  TINYINT       NOT NULL DEFAULT 0,
  repost_of       BIGINT        NOT NULL DEFAULT 0,
  like_count      INT           NOT NULL DEFAULT 0,
  comment_count   INT           NOT NULL DEFAULT 0,
  repost_count    INT           NOT NULL DEFAULT 0,
  view_count      INT           NOT NULL DEFAULT 0,
  favorite_count  INT           NOT NULL DEFAULT 0,
  create_time     BIGINT        NOT NULL,
  update_time     BIGINT        NOT NULL,
  publish_time    BIGINT        NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  KEY idx_post_feed (status, publish_time),
  KEY idx_post_author (author_id, status, create_time),
  KEY idx_post_game (game_id, status, publish_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='帖子';

CREATE TABLE community_post_media (
  id         BIGINT       NOT NULL,
  post_id    BIGINT       NOT NULL,
  media_type VARCHAR(8)   NOT NULL COMMENT 'IMAGE VIDEO COVER',
  url        VARCHAR(512) NOT NULL,
  sort_no    INT          NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  KEY idx_post_media (post_id, sort_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='帖子媒体';

CREATE TABLE community_topic (
  id          BIGINT       NOT NULL,
  name        VARCHAR(30)  NOT NULL,
  pinned      TINYINT      NOT NULL DEFAULT 0,
  post_count  INT          NOT NULL DEFAULT 0,
  create_time BIGINT       NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_topic_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='话题';

CREATE TABLE community_post_topic (
  post_id  BIGINT NOT NULL,
  topic_id BIGINT NOT NULL,
  PRIMARY KEY (post_id, topic_id),
  KEY idx_topic_post (topic_id, post_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='帖子话题';

CREATE TABLE community_post_mention (
  post_id     BIGINT      NOT NULL,
  user_id     VARCHAR(32) NOT NULL,
  notified    TINYINT     NOT NULL DEFAULT 0,
  PRIMARY KEY (post_id, user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='帖子提及';

CREATE TABLE community_comment (
  id               BIGINT       NOT NULL,
  post_id          BIGINT       NOT NULL,
  user_id          VARCHAR(32)  NOT NULL,
  parent_id        BIGINT       NOT NULL DEFAULT 0,
  reply_to_user_id VARCHAR(32)  NOT NULL DEFAULT '',
  content          VARCHAR(500) NOT NULL,
  image_url        VARCHAR(512) NOT NULL DEFAULT '',
  accepted         TINYINT      NOT NULL DEFAULT 0,
  like_count       INT          NOT NULL DEFAULT 0,
  deleted          TINYINT      NOT NULL DEFAULT 0,
  create_time      BIGINT       NOT NULL,
  PRIMARY KEY (id),
  KEY idx_comment_post (post_id, parent_id, create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='评论';

CREATE TABLE community_post_like (
  id          BIGINT      NOT NULL,
  post_id     BIGINT      NOT NULL,
  user_id     VARCHAR(32) NOT NULL,
  create_time BIGINT      NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_post_like (post_id, user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='帖子点赞';

CREATE TABLE community_comment_like (
  id          BIGINT      NOT NULL,
  comment_id  BIGINT      NOT NULL,
  user_id     VARCHAR(32) NOT NULL,
  create_time BIGINT      NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_comment_like (comment_id, user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='评论点赞';

CREATE TABLE community_favorite (
  id          BIGINT      NOT NULL,
  post_id     BIGINT      NOT NULL,
  user_id     VARCHAR(32) NOT NULL,
  create_time BIGINT      NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_favorite (user_id, post_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='收藏';

CREATE TABLE community_follow (
  id          BIGINT      NOT NULL,
  user_id     VARCHAR(32) NOT NULL,
  target_id   VARCHAR(32) NOT NULL,
  create_time BIGINT      NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_follow (user_id, target_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='关注';

CREATE TABLE community_report (
  id           BIGINT       NOT NULL,
  reporter_id  VARCHAR(32)  NOT NULL,
  target_type  VARCHAR(16)  NOT NULL COMMENT 'POST COMMENT',
  target_id    BIGINT       NOT NULL,
  reason       VARCHAR(50)  NOT NULL,
  detail       VARCHAR(200) NOT NULL DEFAULT '',
  status       VARCHAR(16)  NOT NULL COMMENT 'PENDING VALID INVALID',
  result_text  VARCHAR(200) NOT NULL DEFAULT '',
  create_time  BIGINT       NOT NULL,
  update_time  BIGINT       NOT NULL,
  PRIMARY KEY (id),
  KEY idx_report_target (target_type, target_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='举报';

CREATE TABLE community_banner (
  id          BIGINT       NOT NULL,
  image_url   VARCHAR(512) NOT NULL,
  link_url    VARCHAR(512) NOT NULL DEFAULT '',
  sort_no     INT          NOT NULL DEFAULT 0,
  enabled     TINYINT      NOT NULL DEFAULT 1,
  create_time BIGINT       NOT NULL,
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='广告';

CREATE TABLE community_pin (
  post_id  BIGINT NOT NULL,
  sort_no  INT    NOT NULL,
  PRIMARY KEY (post_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='运营置顶';

CREATE TABLE community_board_ban (
  user_id      VARCHAR(32) NOT NULL,
  period       VARCHAR(16) NOT NULL COMMENT 'WEEK MONTH QUARTER',
  period_start CHAR(8)     NOT NULL,
  PRIMARY KEY (user_id, period, period_start)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='当期取消上榜';

CREATE TABLE community_setting (
  setting_key   VARCHAR(32) NOT NULL,
  setting_value VARCHAR(32) NOT NULL,
  PRIMARY KEY (setting_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='社区开关';

INSERT INTO community_setting (setting_key, setting_value) VALUES
  ('board_week', '1'),
  ('board_month', '1'),
  ('board_quarter', '1');
