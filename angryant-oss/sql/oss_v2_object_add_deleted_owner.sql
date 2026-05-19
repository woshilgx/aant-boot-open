-- ===================================================================
-- OSS V2 文件对象表：新增所有者删除标记字段
-- 功能：支持用户在个人文件库删除文件，但不影响业务引用访问
-- 作者：lgx
-- 日期：2026-02-25
-- ===================================================================

-- ========== 新增字段 ==========

-- 添加删除标记字段
ALTER TABLE `oss_v2_object`
ADD COLUMN `deleted_owner` tinyint(1) NOT NULL DEFAULT 0
COMMENT '是否被所有者在个人文件库删除：0-否，1-是';

-- 添加删除时间字段
ALTER TABLE `oss_v2_object`
ADD COLUMN `deleted_owner_time` datetime DEFAULT NULL
COMMENT '所有者删除时间';

-- ========== 添加索引 ==========

-- 单字段索引（提升查询性能）
CREATE INDEX `idx_deleted_owner` ON `oss_v2_object`(`deleted_owner`);

-- 组合索引（用户ID + 删除标记）- 用于个人文件库查询
CREATE INDEX `idx_user_deleted` ON `oss_v2_object`(`user_id`, `deleted_owner`);

-- ========== 验证脚本 ==========

-- 验证字段是否添加成功
SELECT
    COLUMN_NAME,
    COLUMN_TYPE,
    IS_NULLABLE,
    COLUMN_DEFAULT,
    COLUMN_COMMENT
FROM INFORMATION_SCHEMA.COLUMNS
WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME = 'oss_v2_object'
  AND COLUMN_NAME IN ('deleted_owner', 'deleted_owner_time');

-- 验证索引是否创建成功
SHOW INDEX FROM `oss_v2_object`
WHERE Key_name IN ('idx_deleted_owner', 'idx_user_deleted');

-- ========== 回滚脚本（如需回滚，请执行以下SQL）==========
-- DROP INDEX `idx_deleted_owner` ON `oss_v2_object`;
-- DROP INDEX `idx_user_deleted` ON `oss_v2_object`;
-- ALTER TABLE `oss_v2_object` DROP COLUMN `deleted_owner_time`;
-- ALTER TABLE `oss_v2_object` DROP COLUMN `deleted_owner`;
