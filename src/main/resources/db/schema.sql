-- H2 schema in MySQL compatibility mode

CREATE TABLE IF NOT EXISTS merchant (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    phone VARCHAR(20),
    status TINYINT DEFAULT 1,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS `user` (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    merchant_id BIGINT NOT NULL,
    username VARCHAR(50) NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'ADMIN',
    status TINYINT DEFAULT 1,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_merchant_username UNIQUE (merchant_id, username)
);

CREATE TABLE IF NOT EXISTS category (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    merchant_id BIGINT NOT NULL,
    name VARCHAR(50) NOT NULL,
    parent_id BIGINT DEFAULT 0,
    sort INT DEFAULT 0,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_cat_merchant ON category(merchant_id);

CREATE TABLE product (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    merchant_id BIGINT NOT NULL,
    category_id BIGINT,
    name VARCHAR(200) NOT NULL,
    description TEXT,
    cover_image VARCHAR(500),
    status VARCHAR(20) NOT NULL DEFAULT 'ON_SHELF',
    original_price DECIMAL(12,2) NOT NULL DEFAULT 0,
    selling_price DECIMAL(12,2) NOT NULL DEFAULT 0,
    cost_price DECIMAL(12,2) NOT NULL DEFAULT 0,
    stock INT NOT NULL DEFAULT 0,
    unit VARCHAR(20) DEFAULT '件',
    sales_volume INT DEFAULT 0,
    sort INT DEFAULT 0,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_prod_merchant ON product(merchant_id);
CREATE INDEX idx_prod_merchant_cat ON product(merchant_id, category_id);
CREATE INDEX idx_prod_merchant_status ON product(merchant_id, status);

CREATE TABLE IF NOT EXISTS sku (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL,
    merchant_id BIGINT NOT NULL,
    spec_name VARCHAR(50) NOT NULL,
    spec_value VARCHAR(100) NOT NULL,
    price DECIMAL(12,2),
    stock INT
);
CREATE INDEX idx_sku_product ON sku(product_id);
CREATE INDEX idx_sku_merchant ON sku(merchant_id);

CREATE TABLE IF NOT EXISTS promotion (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    merchant_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    type VARCHAR(30) NOT NULL,
    rule_config TEXT,
    start_time DATETIME NOT NULL,
    end_time DATETIME NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'NOT_STARTED',
    priority INT DEFAULT 0,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_promo_merchant ON promotion(merchant_id);
CREATE INDEX idx_promo_time ON promotion(start_time, end_time);

CREATE TABLE IF NOT EXISTS promotion_product (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    promotion_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    CONSTRAINT uk_promo_product UNIQUE (promotion_id, product_id)
);
CREATE INDEX idx_pp_promotion ON promotion_product(promotion_id);

CREATE TABLE IF NOT EXISTS coupon (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    merchant_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    type VARCHAR(20) NOT NULL,
    rule_config TEXT,
    total_count INT NOT NULL DEFAULT 0,
    received_count INT DEFAULT 0,
    used_count INT DEFAULT 0,
    start_time DATETIME NOT NULL,
    end_time DATETIME NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_coupon_merchant ON coupon(merchant_id);

CREATE TABLE IF NOT EXISTS `package` (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    merchant_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    type VARCHAR(20) NOT NULL,
    combo_config TEXT,
    tier_config TEXT,
    combo_price DECIMAL(12,2),
    status TINYINT DEFAULT 1,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_pkg_merchant ON `package`(merchant_id);

CREATE TABLE IF NOT EXISTS revenue_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    merchant_id BIGINT NOT NULL,
    order_no VARCHAR(50),
    product_id BIGINT,
    product_name VARCHAR(200),
    quantity INT NOT NULL DEFAULT 1,
    unit_price DECIMAL(12,2) NOT NULL,
    total_amount DECIMAL(12,2) NOT NULL,
    cost DECIMAL(12,2) DEFAULT 0,
    profit DECIMAL(12,2) DEFAULT 0,
    source VARCHAR(20) NOT NULL DEFAULT 'MANUAL',
    record_time DATETIME NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_rr_merchant ON revenue_record(merchant_id);
CREATE INDEX idx_rr_merchant_time ON revenue_record(merchant_id, record_time);
CREATE INDEX idx_rr_merchant_product ON revenue_record(merchant_id, product_id);

CREATE TABLE IF NOT EXISTS daily_revenue (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    merchant_id BIGINT NOT NULL,
    record_date DATE NOT NULL,
    total_amount DECIMAL(14,2) NOT NULL DEFAULT 0,
    total_cost DECIMAL(14,2) NOT NULL DEFAULT 0,
    total_profit DECIMAL(14,2) NOT NULL DEFAULT 0,
    order_count INT NOT NULL DEFAULT 0,
    CONSTRAINT uk_merchant_date UNIQUE (merchant_id, record_date)
);

-- Seed data
MERGE INTO merchant (id, name, phone) KEY(id) VALUES (1, '测试商家', '13800000000');
MERGE INTO `user` (merchant_id, username, password, role) KEY(merchant_id, username) VALUES (1, 'admin', 'admin', 'ADMIN');
