CREATE TABLE IF NOT EXISTS health_checkin_item (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL DEFAULT 1,
    name VARCHAR(50) NOT NULL COMMENT '打卡项目名称',
    icon VARCHAR(50) DEFAULT 'circle' COMMENT '图标名称',
    color VARCHAR(20) DEFAULT '#6B5A7C' COMMENT '颜色',
    sort_order INT DEFAULT 0 COMMENT '排序',
    is_active TINYINT DEFAULT 1 COMMENT '是否启用',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_user_name (user_id, name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='健康打卡项目表';

INSERT INTO health_checkin_item (user_id, name, icon, color, sort_order) VALUES
(1, '饮水', 'Pouring', '#4A90D9', 1),
(1, '睡眠', 'Moon', '#7C6A8B', 2),
(1, '运动', 'Football', '#5CB85C', 3),
(1, '体重', 'Odometer', '#F0AD4E', 4),
(1, '早餐', 'Sunny', '#FF6B6B', 5),
(1, '午餐', 'Sunny', '#FF6B6B', 6),
(1, '晚餐', 'Moon', '#4ECDC4', 7);