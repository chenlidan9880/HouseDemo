-- 修改property表的is_verified字段类型
-- 从BOOLEAN改为INT，支持三种状态：0-待审核 1-审核通过 2-审核驳回

-- 1. 先将现有的true值改为1，false值改为0
UPDATE property SET is_verified = 0 WHERE is_verified IS NULL OR is_verified = false;
UPDATE property SET is_verified = 1 WHERE is_verified = true;

-- 2. 修改字段类型
ALTER TABLE property MODIFY COLUMN is_verified INT DEFAULT 0 COMMENT '审核状态：0-待审核 1-审核通过 2-审核驳回';
