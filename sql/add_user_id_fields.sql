-- 多用户数据隔离：为业务表添加 user_id 字段
-- 适用于已存在数据的数据库升级

-- 收支记账表
ALTER TABLE life_bill ADD COLUMN user_id BIGINT DEFAULT NULL COMMENT '用户ID' AFTER id;
UPDATE life_bill SET user_id = 1 WHERE user_id IS NULL;
CREATE INDEX idx_bill_user_id ON life_bill(user_id);

-- 预算管理表
ALTER TABLE life_budget ADD COLUMN user_id BIGINT DEFAULT NULL COMMENT '用户ID' AFTER id;
UPDATE life_budget SET user_id = 1 WHERE user_id IS NULL;
CREATE INDEX idx_budget_user_id ON life_budget(user_id);

-- 待办日程表
ALTER TABLE life_todo ADD COLUMN user_id BIGINT DEFAULT NULL COMMENT '用户ID' AFTER id;
UPDATE life_todo SET user_id = 1 WHERE user_id IS NULL;
CREATE INDEX idx_todo_user_id ON life_todo(user_id);

-- 周期任务表
ALTER TABLE life_recurring_task ADD COLUMN user_id BIGINT DEFAULT NULL COMMENT '用户ID' AFTER id;
UPDATE life_recurring_task SET user_id = 1 WHERE user_id IS NULL;
CREATE INDEX idx_recurring_task_user_id ON life_recurring_task(user_id);

-- 倒计时表
ALTER TABLE life_countdown ADD COLUMN user_id BIGINT DEFAULT NULL COMMENT '用户ID' AFTER id;
UPDATE life_countdown SET user_id = 1 WHERE user_id IS NULL;
CREATE INDEX idx_countdown_user_id ON life_countdown(user_id);

-- 临期物品表
ALTER TABLE life_expiring ADD COLUMN user_id BIGINT DEFAULT NULL COMMENT '用户ID' AFTER id;
UPDATE life_expiring SET user_id = 1 WHERE user_id IS NULL;
CREATE INDEX idx_expiring_user_id ON life_expiring(user_id);

-- 生活收藏表
ALTER TABLE life_collect ADD COLUMN user_id BIGINT DEFAULT NULL COMMENT '用户ID' AFTER id;
UPDATE life_collect SET user_id = 1 WHERE user_id IS NULL;
CREATE INDEX idx_collect_user_id ON life_collect(user_id);

-- 体检报告表
ALTER TABLE life_medical_exam ADD COLUMN user_id BIGINT DEFAULT NULL COMMENT '用户ID' AFTER id;
UPDATE life_medical_exam SET user_id = 1 WHERE user_id IS NULL;
CREATE INDEX idx_medical_exam_user_id ON life_medical_exam(user_id);

-- 就医记录表
ALTER TABLE life_medical_record ADD COLUMN user_id BIGINT DEFAULT NULL COMMENT '用户ID' AFTER id;
UPDATE life_medical_record SET user_id = 1 WHERE user_id IS NULL;
CREATE INDEX idx_medical_record_user_id ON life_medical_record(user_id);

-- 购物清单表（如存在）
-- ALTER TABLE shopping_item ADD COLUMN user_id BIGINT DEFAULT NULL COMMENT '用户ID' AFTER id;
-- UPDATE shopping_item SET user_id = 1 WHERE user_id IS NULL;
-- CREATE INDEX idx_shopping_user_id ON shopping_item(user_id);
