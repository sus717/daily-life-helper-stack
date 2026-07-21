-- 分类系统升级脚本：支持用户自定义分类
-- 执行此脚本前请备份数据库

USE daily_life_helper;

-- 1. 添加 user_id 字段到 life_category 表
ALTER TABLE life_category ADD COLUMN user_id BIGINT DEFAULT NULL COMMENT '用户ID（NULL表示系统默认分类）' AFTER id;

-- 2. 删除原有的唯一键约束
ALTER TABLE life_category DROP INDEX uk_name_module;

-- 3. 添加新的唯一键约束（考虑用户ID）
ALTER TABLE life_category ADD UNIQUE KEY uk_user_module_name (user_id, module, name, parent_id);

-- 4. 修改 is_default 字段的含义：is_default=1 表示系统默认分类，user_id=NULL
-- 已有的分类数据不需要修改，它们已经是默认分类，user_id=NULL

-- 说明：
-- 查询分类时：返回 user_id = 当前用户ID OR user_id IS NULL 的分类
-- 用户自定义分类：user_id = 用户ID
-- 系统默认分类：user_id IS NULL, is_default = 1