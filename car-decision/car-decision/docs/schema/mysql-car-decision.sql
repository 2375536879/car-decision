-- MySQL schema for car-decision database
-- NOTE: Do NOT enable runtime auto-init; import manually.

-- Users table
CREATE TABLE IF NOT EXISTS users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(50) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  name VARCHAR(100),
  phone VARCHAR(30),
  budget_min INT,
  budget_max INT,
  preferred_body_type VARCHAR(50),
  admin TINYINT(1) NOT NULL DEFAULT 0,
  points INT NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Consultations table
CREATE TABLE IF NOT EXISTS consultations (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  budget_min INT,
  budget_max INT,
  body_type VARCHAR(50),
  scenes VARCHAR(100),
  fuel_type VARCHAR(50),
  brand_preference VARCHAR(100),
  result_text LONGTEXT,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_consult_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Feedbacks table (user feedback to consultation/advice)
CREATE TABLE IF NOT EXISTS feedbacks (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  consultation_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  rating TINYINT,              -- 1-5 star or simple score
  comment TEXT,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_fb_consult FOREIGN KEY (consultation_id) REFERENCES consultations(id) ON DELETE CASCADE,
  CONSTRAINT fk_fb_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Points transactions (earn/spend)
CREATE TABLE IF NOT EXISTS points_transactions (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  change_amount INT NOT NULL,   -- positive for earn, negative for spend
  reason VARCHAR(200),
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_pt_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Gift catalog (redeemable items)
CREATE TABLE IF NOT EXISTS gifts (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(100) NOT NULL,
  description VARCHAR(255),
  cost_points INT NOT NULL,
  stock INT NOT NULL DEFAULT 0,
  active TINYINT(1) NOT NULL DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Gift redemptions
CREATE TABLE IF NOT EXISTS gift_redemptions (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  gift_id BIGINT NOT NULL,
  status VARCHAR(30) NOT NULL DEFAULT 'PENDING', -- PENDING/APPROVED/REJECTED/FULFILLED
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_gr_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  CONSTRAINT fk_gr_gift FOREIGN KEY (gift_id) REFERENCES gifts(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Useful indexes for analytics
CREATE INDEX IF NOT EXISTS idx_consult_user ON consultations(user_id);
CREATE INDEX IF NOT EXISTS idx_consult_created ON consultations(created_at);
CREATE INDEX IF NOT EXISTS idx_consult_body ON consultations(body_type);
CREATE INDEX IF NOT EXISTS idx_consult_scenes ON consultations(scenes);
CREATE INDEX IF NOT EXISTS idx_consult_fuel ON consultations(fuel_type);