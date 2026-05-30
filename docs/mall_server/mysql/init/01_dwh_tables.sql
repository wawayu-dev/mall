CREATE DATABASE IF NOT EXISTS mall_dwh DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE mall_dwh;

SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS dwh_visit_detail (
  id BIGINT NOT NULL AUTO_INCREMENT,
  dt DATE NOT NULL,
  event_time DATETIME NOT NULL,
  event_id VARCHAR(64) NOT NULL,
  event_type VARCHAR(64) NOT NULL,
  behavior_type INT DEFAULT NULL,
  target_id VARCHAR(64) DEFAULT NULL,
  url VARCHAR(1024) DEFAULT NULL,
  referrer VARCHAR(1024) DEFAULT NULL,
  session_id VARCHAR(128) DEFAULT NULL,
  session_id2 VARCHAR(128) DEFAULT NULL,
  user_key VARCHAR(128) NOT NULL,
  user_id VARCHAR(64) DEFAULT NULL,
  member_id BIGINT DEFAULT NULL,
  device_id VARCHAR(128) DEFAULT NULL,
  ip VARCHAR(64) DEFAULT NULL,
  ua VARCHAR(1024) DEFAULT NULL,
  browser VARCHAR(64) DEFAULT NULL,
  device VARCHAR(64) DEFAULT NULL,
  os VARCHAR(64) DEFAULT NULL,
  channel VARCHAR(64) DEFAULT NULL,
  campaign VARCHAR(64) DEFAULT NULL,
  utm_source VARCHAR(128) DEFAULT NULL,
  utm_medium VARCHAR(128) DEFAULT NULL,
  utm_campaign VARCHAR(128) DEFAULT NULL,
  utm_term VARCHAR(128) DEFAULT NULL,
  utm_content VARCHAR(128) DEFAULT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_event_id (event_id),
  KEY idx_dt_event_type (dt, event_type),
  KEY idx_dt_user_key (dt, user_key),
  KEY idx_dt_session_id2 (dt, session_id2),
  KEY idx_dt_target_id (dt, target_id(16))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数仓-访问明细（清洗后埋点事件）';

CREATE TABLE IF NOT EXISTS dwh_session_summary (
  id BIGINT NOT NULL AUTO_INCREMENT,
  dt DATE NOT NULL,
  user_key VARCHAR(128) NOT NULL,
  session_id2 VARCHAR(128) NOT NULL,
  session_start DATETIME NOT NULL,
  session_end DATETIME NOT NULL,
  duration_seconds BIGINT NOT NULL,
  event_count BIGINT NOT NULL,
  pv BIGINT NOT NULL,
  ip_count BIGINT NOT NULL,
  entry_url VARCHAR(1024) DEFAULT NULL,
  exit_url VARCHAR(1024) DEFAULT NULL,
  channel VARCHAR(64) DEFAULT NULL,
  campaign VARCHAR(64) DEFAULT NULL,
  user_id VARCHAR(64) DEFAULT NULL,
  device_id VARCHAR(128) DEFAULT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_dt_session (dt, user_key, session_id2),
  KEY idx_dt_user_key (dt, user_key),
  KEY idx_dt_channel (dt, channel)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数仓-会话汇总';

CREATE TABLE IF NOT EXISTS dwh_page_agg_hourly (
  id BIGINT NOT NULL AUTO_INCREMENT,
  dt DATE NOT NULL,
  hour TINYINT NOT NULL,
  page VARCHAR(255) NOT NULL,
  pv BIGINT NOT NULL,
  uv BIGINT NOT NULL,
  ip BIGINT NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_dt_hour_page (dt, hour, page),
  KEY idx_dt (dt),
  KEY idx_dt_page (dt, page)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数仓-页面访问聚合（小时）';

CREATE TABLE IF NOT EXISTS dwh_product_agg_hourly (
  id BIGINT NOT NULL AUTO_INCREMENT,
  dt DATE NOT NULL,
  hour TINYINT NOT NULL,
  product_id BIGINT NOT NULL,
  pv BIGINT NOT NULL,
  uv BIGINT NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_dt_hour_product (dt, hour, product_id),
  KEY idx_dt (dt),
  KEY idx_dt_product (dt, product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数仓-商品访问聚合（小时）';

CREATE TABLE IF NOT EXISTS dwh_conversion_agg_hourly (
  id BIGINT NOT NULL AUTO_INCREMENT,
  dt DATE NOT NULL,
  hour TINYINT NOT NULL,
  conversion_type VARCHAR(64) NOT NULL,
  channel VARCHAR(64) DEFAULT NULL,
  campaign VARCHAR(64) DEFAULT NULL,
  conversions BIGINT NOT NULL,
  converted_users BIGINT NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_dt_hour_type_channel (dt, hour, conversion_type, channel, campaign),
  KEY idx_dt (dt),
  KEY idx_dt_type (dt, conversion_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数仓-转化聚合（小时）';

CREATE TABLE IF NOT EXISTS dwh_user_profile_daily (
  id BIGINT NOT NULL AUTO_INCREMENT,
  dt DATE NOT NULL,
  user_key VARCHAR(128) NOT NULL,
  first_seen_dt DATE DEFAULT NULL,
  last_seen_dt DATE DEFAULT NULL,
  sessions_30d BIGINT NOT NULL,
  pv_30d BIGINT NOT NULL,
  active_days_30d BIGINT NOT NULL,
  loyalty_score INT NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_dt_user_key (dt, user_key),
  KEY idx_dt (dt)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数仓-用户画像/忠诚度（日快照）';

CREATE TABLE IF NOT EXISTS dwh_inventory_snapshot (
  id BIGINT NOT NULL AUTO_INCREMENT,
  dt DATE NOT NULL,
  product_id BIGINT NOT NULL,
  stock INT NOT NULL,
  publish_status TINYINT NOT NULL,
  price DECIMAL(10,2) DEFAULT NULL,
  updated_at DATETIME DEFAULT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_dt_product (dt, product_id),
  KEY idx_dt (dt),
  KEY idx_dt_stock (dt, stock)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数仓-商品库存快照（日）';

