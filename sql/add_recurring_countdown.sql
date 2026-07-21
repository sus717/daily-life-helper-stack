USE daily_life_helper;

CREATE TABLE IF NOT EXISTS life_recurring_task (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    name VARCHAR(100) NOT NULL COMMENT '任务名称',
    period VARCHAR(10) NOT NULL COMMENT '周期：daily/weekly/monthly/yearly',
    next_date DATE NOT NULL COMMENT '下次执行日期',
    last_executed DATE DEFAULT NULL COMMENT '最后执行日期',
    is_active TINYINT DEFAULT 1 COMMENT '是否启用：1-是，0-否',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_next_date (next_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='周期任务表';

CREATE TABLE IF NOT EXISTS life_countdown (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    name VARCHAR(100) NOT NULL COMMENT '倒计时名称',
    target_date DATE NOT NULL COMMENT '目标日期',
    type VARCHAR(20) DEFAULT 'custom' COMMENT '类型：exam/anniversary/contract/custom',
    remark VARCHAR(500) DEFAULT NULL COMMENT '备注',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_target_date (target_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='倒计时表';

INSERT INTO life_recurring_task (name, period, next_date, last_executed) VALUES
('每周打扫卫生', 'weekly', '2024-02-03', '2024-01-27'),
('每月缴纳房租', 'monthly', '2024-02-01', '2024-01-01'),
('每周健身', 'weekly', '2024-02-04', '2024-01-28'),
('每年体检', 'yearly', '2024-06-15', '2023-06-15'),
('每日喝水', 'daily', CURDATE(), CURDATE());

INSERT INTO life_countdown (name, target_date, type, remark) VALUES
('考试', '2024-03-15', 'exam', '期末考试'),
('结婚纪念日', '2024-05-20', 'anniversary', '三周年'),
('租房合同到期', '2024-06-30', 'contract', '需要提前续约');
