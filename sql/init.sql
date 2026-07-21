-- ============================================================
-- 日常便民生活管家系统 - 数据库初始化脚本
-- 包含所有表结构（含user_id字段）和测试数据
-- 执行方式：mysql -u root -p < init.sql
-- ============================================================

CREATE DATABASE IF NOT EXISTS daily_life_helper DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE daily_life_helper;

-- 删除表（按依赖反序）
DROP TABLE IF EXISTS shopping_item;
DROP TABLE IF EXISTS health_checkin_record;
DROP TABLE IF EXISTS health_checkin_item;
DROP TABLE IF EXISTS life_period_record;
DROP TABLE IF EXISTS life_medical_record;
DROP TABLE IF EXISTS life_medical_exam;
DROP TABLE IF EXISTS life_countdown;
DROP TABLE IF EXISTS life_recurring_task;
DROP TABLE IF EXISTS life_collect;
DROP TABLE IF EXISTS life_expiring;
DROP TABLE IF EXISTS life_todo;
DROP TABLE IF EXISTS life_bill;
DROP TABLE IF EXISTS life_budget;
DROP TABLE IF EXISTS life_category;
DROP TABLE IF EXISTS life_user;

-- ============================================================
-- 1. 用户表
-- ============================================================
CREATE TABLE life_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    username VARCHAR(50) NOT NULL COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码（MD5加密）',
    email VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    phone VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    nickname VARCHAR(50) DEFAULT NULL COMMENT '昵称',
    avatar VARCHAR(500) DEFAULT NULL COMMENT '头像',
    status TINYINT DEFAULT 1 COMMENT '状态：1-正常，0-禁用',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_username (username),
    UNIQUE KEY uk_email (email),
    UNIQUE KEY uk_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ============================================================
-- 2. 分类管理表（含user_id，支持用户自定义分类）
-- ============================================================
CREATE TABLE life_category (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    user_id BIGINT DEFAULT NULL COMMENT '用户ID（NULL表示系统默认分类）',
    name VARCHAR(50) NOT NULL COMMENT '分类名称',
    module VARCHAR(20) NOT NULL COMMENT '所属模块：bill/expiring/collect/todo',
    parent_id BIGINT DEFAULT NULL COMMENT '父分类ID（0或NULL表示一级分类）',
    sort_order INT DEFAULT 0 COMMENT '排序号',
    is_default TINYINT DEFAULT 1 COMMENT '是否默认分类：1-是，0-否',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_user_module_name (user_id, module, name, parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分类管理表';

-- ============================================================
-- 3. 收支记账表
-- ============================================================
CREATE TABLE life_bill (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    user_id BIGINT DEFAULT NULL COMMENT '用户ID',
    money DECIMAL(10,2) NOT NULL COMMENT '金额',
    type VARCHAR(10) NOT NULL COMMENT '类型：收入/支出',
    category_id BIGINT NOT NULL COMMENT '分类ID（二级分类）',
    remark VARCHAR(500) DEFAULT NULL COMMENT '备注',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '记账时间',
    KEY idx_user_id (user_id),
    KEY idx_type (type),
    KEY idx_category_id (category_id),
    KEY idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收支记账表';

-- ============================================================
-- 4. 预算管理表
-- ============================================================
CREATE TABLE life_budget (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    user_id BIGINT DEFAULT NULL COMMENT '用户ID',
    amount DECIMAL(10,2) NOT NULL COMMENT '预算金额',
    period VARCHAR(10) NOT NULL COMMENT '预算周期：week/month/year',
    category_id BIGINT DEFAULT NULL COMMENT '关联分类ID（可选）',
    start_date DATE NOT NULL COMMENT '预算开始日期',
    end_date DATE NOT NULL COMMENT '预算结束日期',
    used_amount DECIMAL(10,2) DEFAULT 0 COMMENT '已使用金额',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_user_id (user_id),
    UNIQUE KEY uk_period_date (period, start_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预算管理表';

-- ============================================================
-- 5. 临期物品管理表
-- ============================================================
CREATE TABLE life_expiring (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    user_id BIGINT DEFAULT NULL COMMENT '用户ID',
    name VARCHAR(100) NOT NULL COMMENT '物品名称',
    category_id BIGINT NOT NULL COMMENT '分类ID',
    expire_date DATE NOT NULL COMMENT '过期日期',
    remark VARCHAR(500) DEFAULT NULL COMMENT '备注',
    is_notified TINYINT DEFAULT 0 COMMENT '是否已提醒：1-是，0-否',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_user_id (user_id),
    KEY idx_expire_date (expire_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='临期物品管理表';

-- ============================================================
-- 6. 待办日程表
-- ============================================================
CREATE TABLE life_todo (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    user_id BIGINT DEFAULT NULL COMMENT '用户ID',
    content VARCHAR(500) NOT NULL COMMENT '待办内容',
    deadline TIMESTAMP DEFAULT NULL COMMENT '截止时间',
    priority VARCHAR(10) DEFAULT '中' COMMENT '优先级：低/中/高',
    quadrant INT DEFAULT NULL COMMENT '四象限：1-重要紧急，2-重要不紧急，3-紧急不重要，4-不重要不紧急（NULL表示未分类）',
    is_finish TINYINT DEFAULT 0 COMMENT '是否完成：0-未完成，1-已完成',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    KEY idx_user_id (user_id),
    KEY idx_deadline (deadline),
    KEY idx_is_finish (is_finish),
    KEY idx_quadrant (quadrant)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='待办日程表';

-- ============================================================
-- 7. 生活收藏表
-- ============================================================
CREATE TABLE life_collect (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    user_id BIGINT DEFAULT NULL COMMENT '用户ID',
    title VARCHAR(100) NOT NULL COMMENT '标题',
    url VARCHAR(500) DEFAULT NULL COMMENT '链接',
    description VARCHAR(500) DEFAULT NULL COMMENT '描述',
    category_id BIGINT DEFAULT NULL COMMENT '分类ID',
    source VARCHAR(100) DEFAULT NULL COMMENT '来源',
    is_top TINYINT DEFAULT 0 COMMENT '是否置顶：1-是，0-否',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    KEY idx_user_id (user_id),
    KEY idx_category_id (category_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='生活收藏表';

-- ============================================================
-- 8. 周期任务表
-- ============================================================
CREATE TABLE life_recurring_task (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    user_id BIGINT DEFAULT NULL COMMENT '用户ID',
    name VARCHAR(100) NOT NULL COMMENT '任务名称',
    period VARCHAR(10) NOT NULL COMMENT '周期：daily/weekly/monthly/yearly',
    next_date DATE NOT NULL COMMENT '下次执行日期',
    last_executed DATE DEFAULT NULL COMMENT '最后执行日期',
    is_active TINYINT DEFAULT 1 COMMENT '是否启用：1-是，0-否',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_user_id (user_id),
    KEY idx_next_date (next_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='周期任务表';

-- ============================================================
-- 9. 倒计时表
-- ============================================================
CREATE TABLE life_countdown (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    user_id BIGINT DEFAULT NULL COMMENT '用户ID',
    name VARCHAR(100) NOT NULL COMMENT '倒计时名称',
    target_date DATE NOT NULL COMMENT '目标日期',
    type VARCHAR(20) DEFAULT 'custom' COMMENT '类型：exam/anniversary/contract/custom',
    remark VARCHAR(500) DEFAULT NULL COMMENT '备注',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_user_id (user_id),
    KEY idx_target_date (target_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='倒计时表';

-- ============================================================
-- 10. 体检报告表
-- ============================================================
CREATE TABLE life_medical_exam (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    user_id BIGINT DEFAULT NULL COMMENT '用户ID',
    title VARCHAR(100) NOT NULL COMMENT '报告标题',
    exam_date DATE NOT NULL COMMENT '体检日期',
    hospital VARCHAR(100) DEFAULT NULL COMMENT '体检医院',
    summary VARCHAR(500) DEFAULT NULL COMMENT '体检总结',
    follow_up_date DATE DEFAULT NULL COMMENT '复查日期',
    file_path VARCHAR(500) DEFAULT NULL COMMENT '文件路径',
    file_name VARCHAR(200) DEFAULT NULL COMMENT '文件名',
    file_type VARCHAR(50) DEFAULT NULL COMMENT '文件类型',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_user_id (user_id),
    KEY idx_exam_date (exam_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='体检报告表';

-- ============================================================
-- 11. 就医记录表
-- ============================================================
CREATE TABLE life_medical_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    user_id BIGINT DEFAULT NULL COMMENT '用户ID',
    diagnosis VARCHAR(100) NOT NULL COMMENT '诊断结果',
    visit_date DATE NOT NULL COMMENT '就诊日期',
    hospital VARCHAR(100) DEFAULT NULL COMMENT '就诊医院',
    doctor VARCHAR(50) DEFAULT NULL COMMENT '主治医生',
    treatment VARCHAR(500) DEFAULT NULL COMMENT '治疗方案',
    follow_up_date DATE DEFAULT NULL COMMENT '复查日期',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_user_id (user_id),
    KEY idx_visit_date (visit_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='就医记录表';

-- ============================================================
-- 12. 生理期记录表
-- ============================================================
CREATE TABLE life_period_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    user_id BIGINT DEFAULT NULL COMMENT '用户ID',
    start_date DATE NOT NULL COMMENT '开始日期',
    end_date DATE NOT NULL COMMENT '结束日期',
    pain_level VARCHAR(20) DEFAULT NULL COMMENT '痛经程度：none-无痛，light-轻微，medium-中度，severe-严重',
    remark VARCHAR(500) DEFAULT NULL COMMENT '备注',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_user_id (user_id),
    KEY idx_start_date (start_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='生理期记录表';

-- ============================================================
-- 13. 健康打卡项目表
-- ============================================================
CREATE TABLE health_checkin_item (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    user_id INT NOT NULL DEFAULT 1 COMMENT '用户ID',
    name VARCHAR(50) NOT NULL COMMENT '打卡项目名称',
    icon VARCHAR(50) DEFAULT 'circle' COMMENT '图标名称',
    color VARCHAR(20) DEFAULT '#6B5A7C' COMMENT '颜色',
    sort_order INT DEFAULT 0 COMMENT '排序',
    is_active TINYINT DEFAULT 1 COMMENT '是否启用',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_user_name (user_id, name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='健康打卡项目表';

-- ============================================================
-- 13. 健康打卡记录表
-- ============================================================
CREATE TABLE health_checkin_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    user_id INT NOT NULL DEFAULT 1 COMMENT '用户ID',
    checkin_date DATE NOT NULL COMMENT '打卡日期',
    item_id BIGINT NOT NULL COMMENT '打卡项目ID',
    item_name VARCHAR(50) DEFAULT NULL COMMENT '打卡项目名称（冗余）',
    checked INT DEFAULT 0 COMMENT '是否打卡：0-未打卡，1-已打卡',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_user_date_item (user_id, checkin_date, item_id),
    INDEX idx_checkin_date (checkin_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='健康打卡记录表';

-- ============================================================
-- 14. 购物清单表
-- ============================================================
CREATE TABLE shopping_item (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    user_id INT NOT NULL DEFAULT 1 COMMENT '用户ID',
    name VARCHAR(100) NOT NULL COMMENT '商品名称',
    category_id BIGINT DEFAULT NULL COMMENT '分类ID',
    amount INT NOT NULL DEFAULT 1 COMMENT '数量',
    price INT NOT NULL DEFAULT 0 COMMENT '单价（分）',
    checked INT NOT NULL DEFAULT 0 COMMENT '是否已购买：0-未购买，1-已购买',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_user_id (user_id),
    INDEX idx_category_id (category_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='购物清单表';

-- ============================================================
-- 测试数据：用户
-- ============================================================
INSERT INTO life_user (username, password, nickname, status) VALUES
('admin', 'e10adc3949ba59abbe56e057f20f883e', '管理员', 1),
('user', 'e10adc3949ba59abbe56e057f20f883e', '普通用户', 1);

-- ============================================================
-- 测试数据：分类（系统默认分类，user_id为NULL）
-- ============================================================
INSERT INTO life_category (user_id, name, module, parent_id, sort_order, is_default) VALUES
-- 收入一级分类
(NULL, '生活费', 'bill', 0, 1, 1),
(NULL, '工资', 'bill', 0, 2, 1),
(NULL, '存款收益', 'bill', 0, 3, 1),
(NULL, '投资收益', 'bill', 0, 4, 1),
(NULL, '人情世故', 'bill', 0, 5, 1),
(NULL, '其他收入', 'bill', 0, 6, 1),
-- 支出一级分类
(NULL, '衣', 'bill', 0, 1, 1),
(NULL, '食', 'bill', 0, 2, 1),
(NULL, '住', 'bill', 0, 3, 1),
(NULL, '行', 'bill', 0, 4, 1),
(NULL, '投资理财', 'bill', 0, 5, 1),
(NULL, '医疗保健', 'bill', 0, 6, 1),
-- 工资子分类
(NULL, '主业', 'bill', 2, 1, 1),
(NULL, '兼职', 'bill', 2, 2, 1),
(NULL, '副业', 'bill', 2, 3, 1),
-- 存款收益子分类
(NULL, '银行', 'bill', 3, 1, 1),
(NULL, '余额宝', 'bill', 3, 2, 1),
(NULL, '零钱通', 'bill', 3, 3, 1),
-- 投资收益子分类
(NULL, '基金收益', 'bill', 4, 1, 1),
(NULL, '新债收益', 'bill', 4, 2, 1),
-- 人情世故子分类
(NULL, '礼金', 'bill', 5, 1, 1),
(NULL, '送礼', 'bill', 5, 2, 1),
(NULL, '聚餐', 'bill', 5, 3, 1),
(NULL, '娱乐', 'bill', 5, 4, 1),
-- 其他收入子分类
(NULL, '意外之喜', 'bill', 6, 1, 1),
-- 衣子分类
(NULL, '服装', 'bill', 7, 1, 1),
(NULL, '鞋子', 'bill', 7, 2, 1),
(NULL, '袜子', 'bill', 7, 3, 1),
(NULL, '内衣裤', 'bill', 7, 4, 1),
(NULL, '首饰', 'bill', 7, 5, 1),
(NULL, '包', 'bill', 7, 6, 1),
(NULL, '化妆品', 'bill', 7, 7, 1),
(NULL, '护肤品', 'bill', 7, 8, 1),
-- 食子分类
(NULL, '早餐', 'bill', 8, 1, 1),
(NULL, '午餐', 'bill', 8, 2, 1),
(NULL, '晚饭', 'bill', 8, 3, 1),
(NULL, '夜宵', 'bill', 8, 4, 1),
(NULL, '零食', 'bill', 8, 5, 1),
(NULL, '奶茶', 'bill', 8, 6, 1),
(NULL, '水果', 'bill', 8, 7, 1),
-- 住子分类
(NULL, '电费', 'bill', 9, 1, 1),
(NULL, '水费', 'bill', 9, 2, 1),
(NULL, '房租', 'bill', 9, 3, 1),
(NULL, '话费', 'bill', 9, 4, 1),
(NULL, '日常用品', 'bill', 9, 5, 1),
-- 行子分类
(NULL, '公交车', 'bill', 10, 1, 1),
(NULL, '地铁', 'bill', 10, 2, 1),
(NULL, '打车', 'bill', 10, 3, 1),
(NULL, '共享单车', 'bill', 10, 4, 1),
(NULL, '动车', 'bill', 10, 5, 1),
(NULL, '飞机', 'bill', 10, 6, 1),
(NULL, '轮船', 'bill', 10, 7, 1),
(NULL, '客运大巴', 'bill', 10, 8, 1),
-- 投资理财子分类
(NULL, '基金本金', 'bill', 11, 1, 1),
(NULL, '基金亏损', 'bill', 11, 2, 1),
-- 医疗保健子分类
(NULL, '就诊', 'bill', 12, 1, 1),
(NULL, '药品', 'bill', 12, 2, 1),
(NULL, '检查费', 'bill', 12, 3, 1),
-- 临期管理分类
(NULL, '食品', 'expiring', 0, 1, 1),
(NULL, '药品', 'expiring', 0, 2, 1),
(NULL, '化妆品', 'expiring', 0, 3, 1),
(NULL, '优惠券', 'expiring', 0, 4, 1),
-- 生活收藏分类
(NULL, '好物', 'collect', 0, 1, 1),
(NULL, '美食', 'collect', 0, 2, 1),
(NULL, '学习', 'collect', 0, 3, 1),
(NULL, '省钱小妙招', 'collect', 0, 4, 1),
(NULL, '音乐', 'collect', 0, 5, 1),
(NULL, '其他', 'collect', 0, 6, 1);

-- ============================================================
-- 测试数据：收支记账（user_id=1）
-- ============================================================
INSERT INTO life_bill (user_id, money, type, category_id, remark, create_time) VALUES
(1, 8000.00, '收入', 13, '本月工资', '2024-01-15 09:00:00'),
(1, 2000.00, '收入', 14, '兼职收入', '2024-01-20 10:00:00'),
(1, 150.00, '收入', 16, '银行利息', '2024-01-01 00:00:00'),
(1, 80.00, '收入', 18, '余额宝收益', '2024-01-05 00:00:00'),
(1, 500.00, '收入', 21, '朋友结婚礼金', '2024-01-10 12:00:00'),
(1, 300.00, '支出', 26, '买衣服', '2024-01-08 14:00:00'),
(1, 200.00, '支出', 27, '买鞋子', '2024-01-12 15:00:00'),
(1, 15.00, '支出', 34, '早餐', '2024-01-18 07:00:00'),
(1, 25.00, '支出', 35, '午餐', '2024-01-18 12:00:00'),
(1, 30.00, '支出', 36, '晚饭', '2024-01-18 18:00:00'),
(1, 1500.00, '支出', 43, '房租', '2024-01-01 09:00:00'),
(1, 150.00, '支出', 41, '水电费', '2024-01-05 10:00:00'),
(1, 100.00, '支出', 44, '话费充值', '2024-01-10 11:00:00'),
(1, 20.00, '支出', 46, '地铁充值', '2024-01-15 08:00:00'),
(1, 50.00, '支出', 47, '打车', '2024-01-16 20:00:00'),
(1, 1000.00, '支出', 54, '基金定投', '2024-01-02 09:00:00'),
(1, 200.00, '支出', 23, '聚餐', '2024-01-14 19:00:00'),
(1, 100.00, '支出', 56, '看病买药', '2024-01-17 10:00:00'),
(1, 3500.00, '收入', 13, '工资', '2024-01-15 00:00:00'),
(1, 500.00, '收入', 19, '基金收益', '2024-01-20 00:00:00'),
(1, 800.00, '支出', 26, '服装', '2024-01-10 00:00:00'),
(1, 300.00, '支出', 32, '化妆品', '2024-01-12 00:00:00'),
(1, 200.00, '支出', 33, '护肤品', '2024-01-18 00:00:00'),
(1, 600.00, '支出', 39, '奶茶', '2024-01-05 00:00:00'),
(1, 200.00, '支出', 40, '水果', '2024-01-15 00:00:00'),
(1, 800.00, '支出', 46, '公交地铁', '2024-01-01 00:00:00'),
(1, 300.00, '支出', 48, '共享单车', '2024-01-10 00:00:00'),
(1, 500.00, '支出', 54, '基金', '2024-01-18 00:00:00'),
(1, 500.00, '支出', 22, '送礼', '2024-01-20 00:00:00');

-- ============================================================
-- 测试数据：待办日程（user_id=1）
-- ============================================================
INSERT INTO life_todo (user_id, content, deadline, priority, quadrant, is_finish) VALUES
(1, '完成项目报告', '2024-01-20 18:00', '高', 1, 0),
(1, '准备会议材料', '2024-01-20 10:00', '高', 1, 0),
(1, '学习Vue3新特性', '2024-01-25 23:59', '中', 2, 0),
(1, '阅读技术书籍', '2024-01-30 23:59', '中', 2, 0),
(1, '回复邮件', '2024-01-20 16:00', '低', 3, 0),
(1, '整理桌面文件', '2024-01-21 12:00', '低', 3, 0),
(1, '看电影放松', '2024-01-22 20:00', '低', 4, 0),
(1, '购物', '2024-01-23 15:00', '低', 4, 0),
(1, '健身运动', '2024-01-20 19:00', '中', 2, 0),
(1, '写日记', '2024-01-20 22:00', '低', 4, 0),
(1, '完成周报', '2024-01-21 12:00', '高', 1, 0),
(1, '准备面试', '2024-01-25 10:00', '高', 2, 0),
(1, '联系老朋友', '2024-01-22 14:00', '低', 4, 0),
(1, '计划旅行', '2024-01-28 23:59', '中', 2, 0),
(1, '整理相册', '2024-01-24 18:00', '低', 4, 0);

-- ============================================================
-- 测试数据：生活收藏（user_id=1）
-- ============================================================
INSERT INTO life_collect (user_id, title, url, description, category_id, source, is_top) VALUES
(1, 'Vue3官方文档', 'https://vuejs.org/', 'Vue3官方中文文档，学习Vue必备', 65, NULL, 0),
(1, 'Element Plus', 'https://element-plus.org/', 'Vue3组件库', 65, NULL, 1),
(1, '番茄炒蛋做法', 'https://example.com/tomato-egg', '简单美味的家常菜', 64, '下厨房', 0),
(1, '红烧肉秘方', 'https://example.com/pork', '经典红烧肉做法', 64, NULL, 0),
(1, '高效学习方法', 'https://example.com/learning', '费曼学习法详解', 65, NULL, 1),
(1, '时间管理技巧', 'https://example.com/time', '四象限时间管理法', 65, NULL, 0),
(1, '省钱攻略', 'https://example.com/saving', '日常省钱小技巧', 66, NULL, 0),
(1, '优惠券领取', 'https://example.com/coupon', '各大平台优惠券汇总', 66, NULL, 0),
(1, '好听的音乐推荐', 'https://example.com/music', '治愈系音乐列表', 67, NULL, 0),
(1, '效率工具推荐', 'https://example.com/tools', '提升效率的神器', 63, NULL, 1),
(1, '阅读书单', 'https://example.com/books', '值得一读的书籍推荐', 65, NULL, 0),
(1, '电影推荐', 'https://example.com/movies', '高分电影合集', 63, NULL, 0),
(1, '理财入门', 'https://example.com/finance', '小白理财入门指南', 65, NULL, 0),
(1, '健康饮食', 'https://example.com/health', '健康饮食习惯', 64, NULL, 0),
(1, '旅行攻略', 'https://example.com/travel', '国内旅游攻略', 63, NULL, 0);

-- ============================================================
-- 测试数据：临期物品（user_id=1）
-- ============================================================
INSERT INTO life_expiring (user_id, name, category_id, expire_date, remark) VALUES
(1, '牛奶', 60, DATE_ADD(CURDATE(), INTERVAL 3 DAY), '保质期7天'),
(1, '面包', 60, DATE_ADD(CURDATE(), INTERVAL 1 DAY), '已开封'),
(1, '感冒药', 61, DATE_ADD(CURDATE(), INTERVAL 15 DAY), '快过期了'),
(1, '面霜', 62, DATE_ADD(CURDATE(), INTERVAL 30 DAY), '开封后6个月'),
(1, '外卖优惠券', 63, DATE_ADD(CURDATE(), INTERVAL 5 DAY), '满20减5'),
(1, '酸奶', 60, DATE_ADD(CURDATE(), INTERVAL 7 DAY), '冷藏保存'),
(1, '消炎药', 61, DATE_ADD(CURDATE(), INTERVAL -10 DAY), '已过期，请丢弃'),
(1, '口红', 62, DATE_ADD(CURDATE(), INTERVAL 60 DAY), '保质期2年'),
(1, '超市优惠券', 63, DATE_ADD(CURDATE(), INTERVAL 2 DAY), '满100减20'),
(1, '薯片', 60, DATE_ADD(CURDATE(), INTERVAL 30 DAY), '开袋后尽快食用'),
(1, '维生素', 61, DATE_ADD(CURDATE(), INTERVAL 45 DAY), '每日1片'),
(1, '洗面奶', 62, DATE_ADD(CURDATE(), INTERVAL 90 DAY), '开封后12个月'),
(1, '水果礼盒', 60, DATE_ADD(CURDATE(), INTERVAL -5 DAY), '已过期，请丢弃'),
(1, '打车券', 63, DATE_ADD(CURDATE(), INTERVAL 10 DAY), '无门槛5元');

-- ============================================================
-- 测试数据：预算（user_id=1）
-- ============================================================
INSERT INTO life_budget (user_id, amount, period, start_date, end_date, used_amount) VALUES
(1, 8000.00, 'month', DATE_FORMAT(CURDATE(), '%Y-%m-01'), LAST_DAY(CURDATE()), 3500.00),
(1, 2000.00, 'week', DATE_SUB(CURDATE(), INTERVAL WEEKDAY(CURDATE()) DAY), DATE_ADD(CURDATE(), INTERVAL 6 - WEEKDAY(CURDATE()) DAY), 500.00),
(1, 50000.00, 'year', DATE_FORMAT(CURDATE(), '%Y-01-01'), DATE_FORMAT(CURDATE(), '%Y-12-31'), 12000.00);

-- ============================================================
-- 测试数据：周期任务（user_id=1）
-- ============================================================
INSERT INTO life_recurring_task (user_id, name, period, next_date, last_executed) VALUES
(1, '每周打扫卫生', 'weekly', DATE_ADD(CURDATE(), INTERVAL 7 DAY), CURDATE()),
(1, '每月缴纳房租', 'monthly', DATE_ADD(CURDATE(), INTERVAL 30 DAY), CURDATE()),
(1, '每周健身', 'weekly', DATE_ADD(CURDATE(), INTERVAL 3 DAY), DATE_SUB(CURDATE(), INTERVAL 4 DAY)),
(1, '每年体检', 'yearly', DATE_ADD(CURDATE(), INTERVAL 180 DAY), DATE_SUB(CURDATE(), INTERVAL 185 DAY)),
(1, '每日喝水', 'daily', CURDATE(), CURDATE());

-- ============================================================
-- 测试数据：倒计时（user_id=1）
-- ============================================================
INSERT INTO life_countdown (user_id, name, target_date, type, remark) VALUES
(1, '期末考试', DATE_ADD(CURDATE(), INTERVAL 60 DAY), 'exam', '期末考试'),
(1, '结婚纪念日', DATE_ADD(CURDATE(), INTERVAL 120 DAY), 'anniversary', '三周年'),
(1, '租房合同到期', DATE_ADD(CURDATE(), INTERVAL 200 DAY), 'contract', '需要提前续约'),
(1, '生日', DATE_ADD(CURDATE(), INTERVAL 30 DAY), 'custom', '朋友生日');

-- ============================================================
-- 测试数据：体检报告（user_id=1）
-- ============================================================
INSERT INTO life_medical_exam (user_id, title, exam_date, hospital, summary, follow_up_date) VALUES
(1, '2024年度体检报告', '2024-03-15', '市第一人民医院', '各项指标正常，注意休息和饮食', '2025-03-15'),
(1, '入职体检', '2024-01-10', '体检中心', '体检合格，符合入职要求', NULL);

-- ============================================================
-- 测试数据：就医记录（user_id=1）
-- ============================================================
INSERT INTO life_medical_record (user_id, diagnosis, visit_date, hospital, doctor, treatment, follow_up_date) VALUES
(1, '感冒', '2024-01-05', '市第一人民医院', '张医生', '注意休息，多喝水，按时服药', NULL),
(1, '肠胃炎', '2024-02-10', '中医院', '李医生', '清淡饮食，服用肠胃药', '2024-02-17');

-- ============================================================
-- 测试数据：生理期记录（user_id=1）
-- ============================================================
INSERT INTO life_period_record (user_id, start_date, end_date, pain_level, remark) VALUES
(1, '2024-01-01', '2024-01-05', 'light', '轻微痛经'),
(1, '2023-12-03', '2023-12-07', 'none', ''),
(1, '2023-11-05', '2023-11-10', 'medium', '中度痛经，休息了2天'),
(1, '2023-10-08', '2023-10-12', 'light', '轻微不适'),
(1, '2023-09-06', '2023-09-11', 'severe', '严重痛经，请假休息');

-- ============================================================
-- 测试数据：健康打卡项目（user_id=1）
-- ============================================================
INSERT INTO health_checkin_item (user_id, name, icon, color, sort_order) VALUES
(1, '饮水', 'Pouring', '#4A90D9', 1),
(1, '睡眠', 'Moon', '#7C6A8B', 2),
(1, '运动', 'Football', '#5CB85C', 3),
(1, '体重', 'Odometer', '#F0AD4E', 4),
(1, '早餐', 'Sunny', '#FF6B6B', 5),
(1, '午餐', 'Sunny', '#FF6B6B', 6),
(1, '晚餐', 'Moon', '#4ECDC4', 7);

-- ============================================================
-- 测试数据：健康打卡记录（user_id=1，最近7天）
-- ============================================================
INSERT INTO health_checkin_record (user_id, checkin_date, item_id, item_name, checked) VALUES
(1, CURDATE(), 1, '饮水', 1),
(1, CURDATE(), 2, '睡眠', 0),
(1, CURDATE(), 3, '运动', 0),
(1, CURDATE(), 4, '体重', 0),
(1, CURDATE(), 5, '早餐', 1),
(1, CURDATE(), 6, '午餐', 0),
(1, CURDATE(), 7, '晚餐', 0),
(1, DATE_SUB(CURDATE(), INTERVAL 1 DAY), 1, '饮水', 1),
(1, DATE_SUB(CURDATE(), INTERVAL 1 DAY), 2, '睡眠', 1),
(1, DATE_SUB(CURDATE(), INTERVAL 1 DAY), 5, '早餐', 1),
(1, DATE_SUB(CURDATE(), INTERVAL 2 DAY), 1, '饮水', 1),
(1, DATE_SUB(CURDATE(), INTERVAL 2 DAY), 3, '运动', 1);

-- ============================================================
-- 测试数据：购物清单（user_id=1）
-- ============================================================
INSERT INTO shopping_item (user_id, name, category_id, amount, price, checked) VALUES
(1, '苹果', 60, 2, 800, 1),
(1, '牛奶', 60, 1, 650, 1),
(1, '面包', 60, 1, 500, 0),
(1, '感冒药', 61, 1, 1500, 0),
(1, '洗衣液', 62, 1, 3000, 0);

-- ============================================================
-- 初始化完成
-- 默认账号：admin / 123456（MD5: e10adc3949ba59abbe56e057f20f883e）
--           user  / 123456
-- ============================================================
