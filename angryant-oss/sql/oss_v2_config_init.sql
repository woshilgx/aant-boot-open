-- =================================================================================
-- OSS V2 配置初始化 SQL
-- 数据存储格式：config_value 为 JSON 数组，每项包含 {key, value, description}
-- =================================================================================

-- =================================================================================
-- 1. 基础配置 (oss_v2_base)
-- 存储类型、全局配置、上传限制等
-- =================================================================================
INSERT INTO sys_config (config_name, config_key, config_value, config_type, create_by, create_time, remark, del_flag) VALUES
('OSS V2 基础配置', 'oss_v2_base', '[
  {"key":"storage.type","value":"local","description":"存储类型"},
  {"key":"bucket.name","value":"angryant-oss-v2","description":"存储桶名称"},
  {"key":"default.access.level","value":"PRIVATE","description":"默认访问级别(PUBLIC/PRIVATE)"},
  {"key":"upload.max.file.size","value":"100","description":"单文件最大大小(MB)"},
  {"key":"upload.max.count","value":"5","description":"批量上传最多文件数"},
  {"key":"upload.allowed.types","value":"[\"jpg\",\"jpeg\",\"png\",\"gif\",\"bmp\",\"webp\",\"pdf\",\"doc\",\"docx\",\"xls\",\"xlsx\",\"ppt\",\"pptx\",\"txt\",\"zip\",\"rar\",\"7z\",\"mp4\",\"avi\",\"mov\",\"wmv\",\"flv\",\"mkv\",\"webm\",\"mp3\",\"wav\"]","description":"允许的文件类型"},
  {"key":"token.expire.minutes","value":"30","description":"访问Token过期时间(分钟)"},
  {"key":"token.max.access.count","value":"1","description":"访问Token最大访问次数"}
]', 2, 1, NOW(), 'OSS V2 基础配置(存储类型、上传限制等)', 0);

-- =================================================================================
-- 2. 本地存储配置 (oss_v2_local)
-- =================================================================================
INSERT INTO sys_config (config_name, config_key, config_value, config_type, create_by, create_time, remark, del_flag) VALUES
('OSS V2 本地存储', 'oss_v2_local', '[
  {"key":"base.path","value":"D:/angryant/uploadPath/ossV2","description":"基础存储路径"},
  {"key":"public.url.prefix","value":"http://localhost:8080/ossV2/public","description":"访问URL前缀"}
]', 2, 1, NOW(), 'OSS V2 本地存储配置', 0);

-- =================================================================================
-- 3. MinIO 配置 (oss_v2_minio)
-- =================================================================================
INSERT INTO sys_config (config_name, config_key, config_value, config_type, create_by, create_time, remark, del_flag) VALUES
('OSS V2 MinIO配置', 'oss_v2_minio', '[
  {"key":"endpoint","value":"http://localhost:9000","description":"MinIO服务端点"},
  {"key":"access.key","value":"minioadmin","description":"访问密钥"},
  {"key":"secret.key","value":"minioadmin123","description":"密钥"},
  {"key":"path.style.access","value":"true","description":"路径样式访问"},
  {"key":"bucket.name","value":"","description":"Bucket名称(覆盖全局)"}
]', 2, 1, NOW(), 'OSS V2 MinIO对象存储配置', 0);

-- =================================================================================
-- 4. 阿里云 OSS 配置 (oss_v2_aliyun)
-- =================================================================================
INSERT INTO sys_config (config_name, config_key, config_value, config_type, create_by, create_time, remark, del_flag) VALUES
('OSS V2 阿里云配置', 'oss_v2_aliyun', '[
  {"key":"endpoint","value":"oss-cn-hangzhou.aliyuncs.com","description":"OSS端点"},
  {"key":"access.key.id","value":"","description":"AccessKey ID"},
  {"key":"access.key.secret","value":"","description":"AccessKey Secret"},
  {"key":"bucket.name","value":"","description":"Bucket名称(覆盖全局)"},
  {"key":"use.cdn","value":"false","description":"使用CDN加速"},
  {"key":"cdn.domain","value":"","description":"CDN域名"}
]', 2, 1, NOW(), 'OSS V2 阿里云对象存储配置', 0);

-- =================================================================================
-- 5. 腾讯云 COS 配置 (oss_v2_tencent)
-- =================================================================================
INSERT INTO sys_config (config_name, config_key, config_value, config_type, create_by, create_time, remark, del_flag) VALUES
('OSS V2 腾讯云配置', 'oss_v2_tencent', '[
  {"key":"region","value":"ap-guangzhou","description":"COS区域"},
  {"key":"secret.id","value":"","description":"Secret ID"},
  {"key":"secret.key","value":"","description":"Secret Key"},
  {"key":"bucket.name","value":"","description":"Bucket名称(覆盖全局)"}
]', 2, 1, NOW(), 'OSS V2 腾讯云对象存储配置', 0);

-- =================================================================================
-- 6. AWS S3 配置 (oss_v2_awss3)
-- =================================================================================
INSERT INTO sys_config (config_name, config_key, config_value, config_type, create_by, create_time, remark, del_flag) VALUES
('OSS V2 AWS S3配置', 'oss_v2_awss3', '[
  {"key":"region","value":"us-east-1","description":"S3区域"},
  {"key":"access.key.id","value":"","description":"Access Key ID"},
  {"key":"secret.key","value":"","description":"Secret Key"},
  {"key":"bucket.name","value":"","description":"Bucket名称(覆盖全局)"}
]', 2, 1, NOW(), 'OSS V2 AWS S3对象存储配置', 0);

-- =================================================================================
-- 查询验证 SQL（调试用）
-- =================================================================================

-- 查看基础配置
-- SELECT config_name, config_key, config_value FROM sys_config WHERE config_key = 'oss_v2_base' AND del_flag = 0;

-- 查看 JSON 数组中的单个值（MySQL 8.0+）
-- SELECT
--   JSON_UNQUOTE(JSON_EXTRACT(config_value, CONCAT('$[', idx, '].value'))) as value
-- FROM sys_config
-- WHERE config_key = 'oss_v2_base'
--   AND del_flag = 0
--   AND JSON_EXTRACT(config_value, CONCAT('$[', idx, '].key')) = 'storage.type'
--   AND idx = 0;

-- 查看所有 OSS V2 配置
-- SELECT config_name, config_key, JSON_PRETTY(config_value) as config_value
-- FROM sys_config
-- WHERE config_name LIKE 'OSS V2 %'
--   AND del_flag = 0
-- ORDER BY FIELD(config_name, 'OSS V2 基础配置', 'OSS V2 本地存储', 'OSS V2 MinIO配置', 'OSS V2 阿里云配置', 'OSS V2 腾讯云配置', 'OSS V2 AWS S3配置');