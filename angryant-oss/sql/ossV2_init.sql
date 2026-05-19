-- =====================================================
-- ossV2 模块数据库初始化脚本
-- 版本: v1.0
-- 创建日期: 2025-01-25
-- =====================================================

-- =====================================================
-- 1. 文件对象表（核心表）
-- =====================================================
CREATE TABLE IF NOT EXISTS `oss_v2_object` (
  `id` VARCHAR(36) NOT NULL COMMENT '主键ID（UUID）',
  `object_key` VARCHAR(500) NOT NULL COMMENT '对象键（S3路径：userId/年/月日/uuid.jpg）',
  `file_name` VARCHAR(255) NOT NULL COMMENT '原始文件名',
  `file_type` VARCHAR(50) DEFAULT NULL COMMENT '文件类型（扩展名：jpg, pdf, docx）',
  `file_size` BIGINT NOT NULL DEFAULT 0 COMMENT '文件大小（字节）',
  `content_type` VARCHAR(200) DEFAULT NULL COMMENT 'MIME类型（image/jpeg, application/pdf）',
  `etag` VARCHAR(100) DEFAULT NULL COMMENT '文件ETag（MD5哈希值）',
  `bucket_name` VARCHAR(100) NOT NULL COMMENT '存储桶名称',
  `store_type` VARCHAR(20) NOT NULL COMMENT '存储类型：local/minio/ali_oss/tx_oss',
  `access_level` VARCHAR(20) NOT NULL DEFAULT 'PRIVATE' COMMENT '访问级别：PUBLIC-公开，PRIVATE-私有',
  `folder_id` VARCHAR(36) DEFAULT '0' COMMENT '所属文件夹ID（0表示根目录）',
  `user_id` VARCHAR(36) NOT NULL COMMENT '所属用户ID',
  `ref_count` INT NOT NULL DEFAULT 0 COMMENT '引用计数（被多少业务数据引用）',
  `owner_can_delete` TINYINT NOT NULL DEFAULT 1 COMMENT '所有者是否可删除：1-可删除，0-不可删除',
  `md5_hash` VARCHAR(32) DEFAULT NULL COMMENT '文件MD5（用于去重和校验）',
  `width` INT DEFAULT NULL COMMENT '图片宽度（像素）',
  `height` INT DEFAULT NULL COMMENT '图片高度（像素）',
  `duration` BIGINT DEFAULT NULL COMMENT '视频/音频时长（毫秒）',
  `metadata` TEXT DEFAULT NULL COMMENT '扩展元数据（JSON格式）',
  `del_flag` CHAR(1) NOT NULL DEFAULT '0' COMMENT '删除标记：0-正常，2-删除',
  `create_by` VARCHAR(64) DEFAULT NULL COMMENT '创建者',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` VARCHAR(64) DEFAULT NULL COMMENT '更新者',
  `update_time` DATETIME DEFAULT NULL COMMENT '更新时间',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  INDEX `idx_user_id` (`user_id`),
  INDEX `idx_folder_id` (`folder_id`),
  INDEX `idx_object_key` (`object_key`),
  INDEX `idx_store_type` (`store_type`),
  INDEX `idx_md5` (`md5_hash`),
  INDEX `idx_access_level` (`access_level`),
  INDEX `idx_del_flag` (`del_flag`),
  INDEX `idx_user_del` (`user_id`, `del_flag`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件对象表';

-- =====================================================
-- 2. 文件夹表
-- =====================================================
CREATE TABLE IF NOT EXISTS `oss_v2_folder` (
  `id` VARCHAR(36) NOT NULL COMMENT '主键ID（UUID）',
  `folder_name` VARCHAR(100) NOT NULL COMMENT '文件夹名称',
  `parent_id` VARCHAR(36) NOT NULL DEFAULT '0' COMMENT '父文件夹ID（"0"表示根目录）',
  `user_id` VARCHAR(36) NOT NULL COMMENT '所属用户ID',
  `folder_type` VARCHAR(20) NOT NULL DEFAULT 'CUSTOM' COMMENT '文件夹类型：DEFAULT-默认，CUSTOM-自定义',
  `path` VARCHAR(500) DEFAULT NULL COMMENT '完整路径（如：/我的文件/图片/壁纸）',
  `sort_order` INT NOT NULL DEFAULT 0 COMMENT '排序序号',
  `icon` VARCHAR(200) DEFAULT NULL COMMENT '文件夹图标',
  `del_flag` CHAR(1) NOT NULL DEFAULT '0' COMMENT '删除标记：0-正常，2-删除',
  `create_by` VARCHAR(64) DEFAULT NULL COMMENT '创建者',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` VARCHAR(64) DEFAULT NULL COMMENT '更新者',
  `update_time` DATETIME DEFAULT NULL COMMENT '更新时间',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  INDEX `idx_user_id` (`user_id`),
  INDEX `idx_parent_id` (`parent_id`),
  INDEX `idx_user_parent` (`user_id`, `parent_id`, `del_flag`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件夹表';

-- =====================================================
-- 3. 文件引用关系表（核心表）
-- =====================================================
CREATE TABLE IF NOT EXISTS `oss_v2_object_reference` (
  `id` VARCHAR(36) NOT NULL COMMENT '主键ID（UUID）',
  `object_id` VARCHAR(36) NOT NULL COMMENT '文件ID（关联 oss_v2_object.id）',
  `biz_table` VARCHAR(64) NOT NULL COMMENT '业务表名（如：business_proof）',
  `biz_id` VARCHAR(36) NOT NULL COMMENT '业务数据ID（如：proof-123）',
  `biz_field` VARCHAR(64) DEFAULT NULL COMMENT '业务字段名（如：head_pic, attachments）',
  `ref_type` VARCHAR(20) NOT NULL DEFAULT 'FORMAL' COMMENT '引用类型：FORMAL-正式引用，TEMP-临时引用',
  `create_by` VARCHAR(64) DEFAULT NULL COMMENT '创建者',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  INDEX `idx_object_id` (`object_id`),
  INDEX `idx_biz` (`biz_table`, `biz_id`),
  UNIQUE KEY `uk_ref` (`object_id`, `biz_table`, `biz_id`, `biz_field`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件引用关系表';

-- =====================================================
-- 4. 访问令牌表
-- =====================================================
CREATE TABLE IF NOT EXISTS `oss_v2_access_token` (
  `id` VARCHAR(36) NOT NULL COMMENT '主键ID（UUID）',
  `object_id` VARCHAR(36) NOT NULL COMMENT '文件ID（关联 oss_v2_object.id）',
  `token` VARCHAR(64) NOT NULL COMMENT '访问令牌（UUID）',
  `access_type` VARCHAR(20) NOT NULL COMMENT '访问类型：DOWNLOAD-下载，PREVIEW-预览',
  `user_id` VARCHAR(36) DEFAULT NULL COMMENT '访问用户ID',
  `expire_time` DATETIME NOT NULL COMMENT '过期时间',
  `access_count` INT NOT NULL DEFAULT 0 COMMENT '已访问次数',
  `max_access_count` INT NOT NULL DEFAULT 1 COMMENT '最大访问次数',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_token` (`token`),
  INDEX `idx_object_id` (`object_id`),
  INDEX `idx_expire_time` (`expire_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='访问令牌表';

-- =====================================================
-- 5. 访问日志表
-- =====================================================
CREATE TABLE IF NOT EXISTS `oss_v2_access_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID（自增）',
  `object_id` VARCHAR(36) DEFAULT NULL COMMENT '文件ID',
  `user_id` VARCHAR(36) DEFAULT NULL COMMENT '访问用户ID',
  `access_type` VARCHAR(20) NOT NULL COMMENT '访问类型：DIRECT-直接访问（公开文件），TOKEN-令牌访问（私有文件）',
  `ip_address` VARCHAR(64) NOT NULL COMMENT '访问IP地址',
  `user_agent` VARCHAR(500) DEFAULT NULL COMMENT '浏览器信息',
  `access_result` VARCHAR(20) NOT NULL COMMENT '访问结果：SUCCESS-成功，DENIED-拒绝',
  `access_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '访问时间',
  PRIMARY KEY (`id`),
  INDEX `idx_object_id` (`object_id`),
  INDEX `idx_access_time` (`access_time`),
  INDEX `idx_access_result` (`access_result`),
  INDEX `idx_object_time` (`object_id`, `access_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='访问日志表';


-- =====================================================
-- 创建视图：文件引用统计
-- =====================================================
CREATE OR REPLACE VIEW `v_oss_v2_object_ref_stats` AS
SELECT
    o.id AS object_id,
    o.file_name,
    o.access_level,
    o.ref_count,
    o.owner_can_delete,
    COUNT(r.id) AS actual_ref_count
FROM oss_v2_object o
LEFT JOIN oss_v2_object_reference r ON o.id = r.object_id
WHERE o.del_flag = '0'
GROUP BY o.id;

DROP TABLE IF EXISTS oss_v2_upload_task;
CREATE TABLE oss_v2_upload_task (
    -- 主键（遵循 BaseEntity 规范）
                                    id VARCHAR(36) NOT NULL COMMENT '主键ID',

    -- 业务字段
                                    user_id VARCHAR(64) NOT NULL COMMENT '用户ID',
                                    file_name VARCHAR(255) NOT NULL COMMENT '文件名',
                                    file_size BIGINT NOT NULL COMMENT '文件大小(字节)',
                                    file_md5 VARCHAR(32) NOT NULL COMMENT '文件MD5',
                                    chunk_size INT NOT NULL COMMENT '分片大小(字节)',
                                    total_chunks INT NOT NULL COMMENT '总分片数',
                                    uploaded_chunks INT DEFAULT 0 COMMENT '已上传分片数',
                                    chunk_status TEXT COMMENT '分片状态JSON: {"0":true,"1":true,"2":false}',

                                    folder_id VARCHAR(36) COMMENT '文件夹ID',
                                    access_level VARCHAR(20) COMMENT '访问级别:PUBLIC/PRIVATE',
                                    status VARCHAR(20) DEFAULT 'UPLOADING' COMMENT '状态:UPLOADING/COMPLETED/FAILED/PAUSED',
                                    upload_path VARCHAR(500) COMMENT '临时存储路径',
                                    error_msg TEXT COMMENT '错误信息',

                                    expire_time DATETIME COMMENT '过期时间',

    -- BaseEntity 字段（遵循规范）
                                    create_by VARCHAR(64) DEFAULT '' COMMENT '创建者',
                                    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                    update_by VARCHAR(64) DEFAULT '' COMMENT '更新者',
                                    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                    remark TEXT COMMENT '备注',
                                    del_flag CHAR(1) DEFAULT '0' COMMENT '删除标志（0代表存在 1代表删除）',

                                    PRIMARY KEY (id),
                                    UNIQUE KEY uk_user_md5 (user_id, file_md5, del_flag) COMMENT '同一用户同一文件只能有一个有效上传任务',
                                    KEY idx_user_id (user_id),
                                    KEY idx_status (status),
                                    KEY idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='OSS分片上传任务表';



DROP TABLE IF EXISTS oss_v2_upload_chunk;
CREATE TABLE oss_v2_upload_chunk (
    -- 主键（遵循 BaseEntity 规范）
                                     id VARCHAR(36) NOT NULL COMMENT '主键ID',

    -- 业务字段
                                     task_id VARCHAR(36) NOT NULL COMMENT '任务ID， oss_v2_upload_task.id',
                                     chunk_number INT NOT NULL COMMENT '分片序号(从0开始)',
                                     chunk_size INT NOT NULL COMMENT '分片大小',
                                     chunk_md5 VARCHAR(32) COMMENT '分片MD5',
                                     storage_path VARCHAR(500) COMMENT '分片存储路径',
                                     status VARCHAR(20) DEFAULT 'COMPLETED' COMMENT '状态:COMPLETED/FAILED',
                                     upload_time DATETIME COMMENT '上传时间',

    -- BaseEntity 字段（遵循规范）
                                     create_by VARCHAR(64) DEFAULT '' COMMENT '创建者',
                                     create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                     update_by VARCHAR(64) DEFAULT '' COMMENT '更新者',
                                     update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                     remark TEXT COMMENT '备注',
                                     del_flag CHAR(1) DEFAULT '0' COMMENT '删除标志（0代表存在 1代表删除）',

                                     PRIMARY KEY (id),
                                     UNIQUE KEY uk_task_chunk (task_id, chunk_number, del_flag) COMMENT '同一任务的同一分片唯一',
                                     KEY idx_task_id (task_id),
                                     KEY idx_chunk_number (chunk_number)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='OSS分片上传记录表';


-- =====================================================
-- 数据库脚本执行完成
-- =====================================================
