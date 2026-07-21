-- 分类数据修复脚本：拆分夜宵零食为两个独立分类
USE daily_life_helper;

-- 1. 修改夜宵零食为夜宵
UPDATE life_category SET name = '夜宵' WHERE id = 34;

-- 2. 添加零食分类
INSERT INTO life_category (name, module, parent_id, sort_order, is_default) VALUES
('零食', 'bill', 8, 5, 1);

-- 3. 重新排序分类（奶茶变成第6位，水果变成第7位）
UPDATE life_category SET sort_order = 6 WHERE id = 35; -- 奶茶
UPDATE life_category SET sort_order = 7 WHERE id = 36; -- 水果

SELECT '分类修复完成' AS result;
