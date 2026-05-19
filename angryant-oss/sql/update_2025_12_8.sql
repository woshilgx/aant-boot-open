-- 添加 biz_id 字段
ALTER TABLE oss_object ADD COLUMN biz_id VARCHAR(36) COMMENT '业务id';

-- 添加 biz_table 字段
ALTER TABLE oss_object ADD COLUMN biz_table VARCHAR(50) COMMENT '业务表名';

-- 添加 业务状态 字段
ALTER TABLE oss_object ADD COLUMN biz_type VARCHAR(50) COMMENT '业务状态 0正常 1被删除';
