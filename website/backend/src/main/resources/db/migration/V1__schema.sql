CREATE TABLE categories (
  id VARCHAR(120) PRIMARY KEY,
  name VARCHAR(60) NOT NULL UNIQUE,
  display_order INT NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE images (
  id VARCHAR(36) PRIMARY KEY,
  media_type VARCHAR(32) NOT NULL,
  bytes MEDIUMBLOB NOT NULL,
  created_at DATETIME(6) NOT NULL,
  INDEX ix_images_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE articles (
  id VARCHAR(120) PRIMARY KEY,
  slug VARCHAR(120) NOT NULL UNIQUE,
  title VARCHAR(180) NOT NULL,
  body MEDIUMTEXT NOT NULL,
  excerpt VARCHAR(2000) NOT NULL,
  image_id VARCHAR(36) NOT NULL,
  alt VARCHAR(250) NOT NULL,
  author VARCHAR(100) NOT NULL,
  article_date DATE NOT NULL,
  status VARCHAR(16) NOT NULL,
  CONSTRAINT fk_article_image FOREIGN KEY (image_id) REFERENCES images(id),
  INDEX ix_article_status_date (status, article_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE article_categories (
  article_id VARCHAR(120) NOT NULL,
  category_id VARCHAR(120) NOT NULL,
  PRIMARY KEY (article_id, category_id),
  CONSTRAINT fk_tag_article FOREIGN KEY (article_id) REFERENCES articles(id) ON DELETE CASCADE,
  CONSTRAINT fk_tag_category FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE CASCADE,
  INDEX ix_article_category (category_id, article_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE analytics_events (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  event_day DATE NOT NULL,
  occurred_at DATETIME(6) NOT NULL,
  event_type VARCHAR(8) NOT NULL,
  visitor VARCHAR(36) NOT NULL,
  pharmacy VARCHAR(8),
  INDEX ix_analytics_day (event_day, event_type, pharmacy, visitor),
  INDEX ix_analytics_occurred (occurred_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE contact_messages (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(100) NOT NULL,
  email VARCHAR(254) NOT NULL,
  message TEXT NOT NULL,
  received_at DATETIME(6) NOT NULL,
  INDEX ix_contact_received (received_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE content_imports (
  id VARCHAR(64) PRIMARY KEY,
  imported_at DATETIME(6) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
