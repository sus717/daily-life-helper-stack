CREATE TABLE IF NOT EXISTS health_checkin_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL DEFAULT 1,
    checkin_date DATE NOT NULL,
    item_id BIGINT NOT NULL COMMENT '打卡项目ID',
    item_name VARCHAR(50) COMMENT '打卡项目名称（冗余）',
    checked INT DEFAULT 0 COMMENT '是否打卡：0-未打卡，1-已打卡',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_user_date_item (user_id, checkin_date, item_id),
    INDEX idx_checkin_date (checkin_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='健康打卡记录表';

ALTER TABLE health_checkin_record ADD COLUMN IF NOT EXISTS item_name VARCHAR(50) COMMENT '打卡项目名称（冗余）' AFTER item_id;

INSERT INTO health_checkin_record (user_id, checkin_date, item_id, checked) VALUES
(1, '2026-06-30', 1, 1),
(1, '2026-06-30', 2, 0),
(1, '2026-06-30', 3, 0),
(1, '2026-06-30', 4, 0),
(1, '2026-06-30', 5, 0),
(1, '2026-06-30', 6, 0),
(1, '2026-06-30', 7, 0);