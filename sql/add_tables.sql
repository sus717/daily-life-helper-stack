CREATE TABLE IF NOT EXISTS health_checkin_item (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL DEFAULT 1,
    name VARCHAR(50) NOT NULL,
    icon VARCHAR(50) DEFAULT NULL,
    color VARCHAR(20) DEFAULT NULL,
    sort_order INT DEFAULT 0,
    is_active INT NOT NULL DEFAULT 1,
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS health_checkin_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL DEFAULT 1,
    checkin_date DATE NOT NULL,
    item_id BIGINT NOT NULL,
    item_name VARCHAR(50) DEFAULT NULL,
    checked INT NOT NULL DEFAULT 0,
    INDEX idx_user_date (user_id, checkin_date),
    INDEX idx_item_id (item_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS shopping_item (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL DEFAULT 1,
    name VARCHAR(100) NOT NULL,
    category_id BIGINT,
    amount INT NOT NULL DEFAULT 1,
    price INT NOT NULL DEFAULT 0,
    checked INT NOT NULL DEFAULT 0,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_category_id (category_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO health_checkin_item (user_id, name, icon, color, sort_order, is_active) VALUES
(1, '饮水', 'Pouring', '#4A90D9', 1, 1),
(1, '睡眠', 'Moon', '#6B5A7C', 2, 1),
(1, '运动', 'Football', '#6BC46B', 3, 1),
(1, '体重', 'Odometer', '#F5A623', 4, 1),
(1, '早餐', 'Sunny', '#FFB6C1', 5, 1),
(1, '午餐', 'Sunny', '#FFA07A', 6, 1),
(1, '晚餐', 'Moon', '#98D8C8', 7, 1);