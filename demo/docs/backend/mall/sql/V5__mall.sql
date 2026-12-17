-- 商城。Flyway V5。金额单位为分。

CREATE TABLE mall_category (
  id          BIGINT      NOT NULL,
  name        VARCHAR(20) NOT NULL,
  sort_no     INT         NOT NULL DEFAULT 0,
  visible     TINYINT     NOT NULL DEFAULT 1,
  create_time BIGINT      NOT NULL,
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品分类';

CREATE TABLE mall_product (
  id              BIGINT        NOT NULL,
  category_id     BIGINT        NOT NULL,
  game_id         BIGINT        NOT NULL DEFAULT 0,
  title           VARCHAR(80)   NOT NULL,
  subtitle        VARCHAR(80)   NOT NULL DEFAULT '',
  detail          MEDIUMTEXT    NOT NULL,
  ship_note       VARCHAR(100)  NOT NULL DEFAULT '',
  status          TINYINT       NOT NULL DEFAULT 0 COMMENT '1 在售 0 下架',
  deduct_percent  INT           NULL COMMENT 'NULL 表示使用全站上限',
  sort_no         INT           NOT NULL DEFAULT 0,
  sale_count      INT           NOT NULL DEFAULT 0,
  on_sale_time    BIGINT        NOT NULL DEFAULT 0,
  create_time     BIGINT        NOT NULL,
  update_time     BIGINT        NOT NULL,
  PRIMARY KEY (id),
  KEY idx_product_list (status, category_id, sale_count)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品';

CREATE TABLE mall_product_image (
  id         BIGINT       NOT NULL,
  product_id BIGINT       NOT NULL,
  image_type VARCHAR(16)  NOT NULL COMMENT 'MAIN GALLERY DETAIL',
  url        VARCHAR(512) NOT NULL,
  sort_no    INT          NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  KEY idx_product_image (product_id, image_type, sort_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品图片';

CREATE TABLE mall_sku (
  id               BIGINT      NOT NULL,
  product_id       BIGINT      NOT NULL,
  spec_text        VARCHAR(50) NOT NULL DEFAULT '',
  price            INT         NOT NULL,
  origin_price     INT         NOT NULL DEFAULT 0,
  sku_code         VARCHAR(32) NOT NULL DEFAULT '',
  stock_sellable   INT         NOT NULL DEFAULT 0,
  stock_locked     INT         NOT NULL DEFAULT 0,
  stock_sold       INT         NOT NULL DEFAULT 0,
  limit_per_user   INT         NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  KEY idx_sku_product (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品规格';

CREATE TABLE mall_cart (
  id          BIGINT      NOT NULL,
  user_id     VARCHAR(32) NOT NULL,
  sku_id      BIGINT      NOT NULL,
  quantity    INT         NOT NULL,
  update_time BIGINT      NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_cart (user_id, sku_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='购物车';

CREATE TABLE mall_freight (
  id            TINYINT NOT NULL,
  freight_fen   INT     NOT NULL,
  free_over_fen INT     NOT NULL,
  update_time   BIGINT  NOT NULL,
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='运费';

CREATE TABLE mall_pay_channel (
  channel VARCHAR(16) NOT NULL,
  enabled TINYINT     NOT NULL,
  PRIMARY KEY (channel)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='支付开关';

CREATE TABLE mall_order (
  id                  BIGINT       NOT NULL,
  order_no            VARCHAR(32)  NOT NULL,
  user_id             VARCHAR(32)  NOT NULL,
  status              VARCHAR(16)  NOT NULL,
  goods_amount        INT          NOT NULL,
  freight_amount      INT          NOT NULL,
  buff_amount         INT          NOT NULL DEFAULT 0,
  pay_amount          INT          NOT NULL,
  buff_used           INT          NOT NULL DEFAULT 0,
  buff_per_yuan       INT          NOT NULL,
  pay_channel         VARCHAR(16)  NOT NULL DEFAULT '',
  address_snapshot    VARCHAR(500) NOT NULL,
  pay_deadline        BIGINT       NOT NULL,
  close_reason        VARCHAR(50)  NOT NULL DEFAULT '',
  ship_carrier        VARCHAR(20)  NOT NULL DEFAULT '',
  ship_no             VARCHAR(40)  NOT NULL DEFAULT '',
  ship_time           BIGINT       NOT NULL DEFAULT 0,
  finish_time         BIGINT       NOT NULL DEFAULT 0,
  after_sale_deadline BIGINT       NOT NULL DEFAULT 0,
  auto_confirm_notified TINYINT    NOT NULL DEFAULT 0,
  create_time         BIGINT       NOT NULL,
  update_time         BIGINT       NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_order_no (order_no),
  KEY idx_order_user (user_id, create_time),
  KEY idx_order_status (status, pay_deadline)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单';

CREATE TABLE mall_order_item (
  id            BIGINT      NOT NULL,
  order_id      BIGINT      NOT NULL,
  product_id    BIGINT      NOT NULL,
  sku_id        BIGINT      NOT NULL,
  title         VARCHAR(80) NOT NULL,
  spec_text     VARCHAR(50) NOT NULL DEFAULT '',
  image_url     VARCHAR(512) NOT NULL DEFAULT '',
  price         INT         NOT NULL,
  quantity      INT         NOT NULL,
  buff_used     INT         NOT NULL DEFAULT 0,
  refunded_qty  INT         NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  KEY idx_order_item (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单商品';

CREATE TABLE mall_payment (
  id             BIGINT      NOT NULL,
  order_id       BIGINT      NOT NULL,
  channel        VARCHAR(16) NOT NULL,
  channel_no     VARCHAR(64) NOT NULL DEFAULT '',
  status         VARCHAR(16) NOT NULL,
  amount         INT         NOT NULL,
  create_time    BIGINT      NOT NULL,
  update_time    BIGINT      NOT NULL,
  PRIMARY KEY (id),
  KEY idx_payment_order (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='支付单';

CREATE TABLE mall_after_sale (
  id            BIGINT       NOT NULL,
  order_id      BIGINT       NOT NULL,
  user_id       VARCHAR(32)  NOT NULL,
  type          VARCHAR(16)  NOT NULL,
  status        VARCHAR(16)  NOT NULL,
  reason        VARCHAR(20)  NOT NULL,
  detail        VARCHAR(200) NOT NULL DEFAULT '',
  image_urls    VARCHAR(2000) NOT NULL DEFAULT '',
  refund_cash   INT          NOT NULL DEFAULT 0,
  refund_buff   INT          NOT NULL DEFAULT 0,
  refund_freight TINYINT     NOT NULL DEFAULT 0,
  reject_reason VARCHAR(200) NOT NULL DEFAULT '',
  return_carrier VARCHAR(20) NOT NULL DEFAULT '',
  return_no     VARCHAR(40)  NOT NULL DEFAULT '',
  create_time   BIGINT       NOT NULL,
  update_time   BIGINT       NOT NULL,
  PRIMARY KEY (id),
  KEY idx_after_sale_order (order_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='售后';

CREATE TABLE mall_review (
  id          BIGINT        NOT NULL,
  order_item_id BIGINT      NOT NULL,
  user_id     VARCHAR(32)   NOT NULL,
  product_id  BIGINT        NOT NULL,
  stars       TINYINT       NOT NULL,
  content     VARCHAR(500)  NOT NULL DEFAULT '',
  image_urls  VARCHAR(2000) NOT NULL DEFAULT '',
  hidden      TINYINT       NOT NULL DEFAULT 0,
  create_time BIGINT        NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_review_item (order_item_id),
  KEY idx_review_product (product_id, hidden, create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='评价';

INSERT INTO mall_freight (id, freight_fen, free_over_fen, update_time)
VALUES (1, 800, 9900, 1793059200000);

INSERT INTO mall_pay_channel (channel, enabled) VALUES ('WECHAT', 1), ('ALIPAY', 1);

INSERT INTO mall_category (id, name, sort_no, visible, create_time) VALUES
  (1, '手办模型', 60, 1, 1793059200000),
  (2, '服饰配饰', 50, 1, 1793059200000),
  (3, '日用周边', 40, 1, 1793059200000),
  (4, '海报画册', 30, 1, 1793059200000),
  (5, '数码配件', 20, 1, 1793059200000),
  (6, '套装', 10, 1, 1793059200000);
