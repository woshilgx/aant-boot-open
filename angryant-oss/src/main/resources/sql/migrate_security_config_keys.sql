-- =============================================================
-- OSS V2 公开访问安全配置 Key 迁移脚本
-- 作者: lgx
-- 日期: 2026-02-26
-- 说明: 将公开访问安全配置的 key 从驼峰格式迁移为点分格式
-- =============================================================

-- 备份当前配置（可选，建议先备份）
-- CREATE TABLE sys_config_backup_20260226 AS SELECT * FROM sys_config;

-- 更新 oss_v2_base 配置（将驼峰 key 转换为点分格式）
UPDATE `sys_config`
SET `config_value` = JSON_SET(
    `config_value`,
    -- 1. 删除旧的驼峰格式 key
    '$.publicAccessEnableRateLimit', NULL,
    '$.publicAccessRateLimitWindowSeconds', NULL,
    '$.publicAccessRateLimitMaxRequests', NULL,
    '$.publicAccessEnableRefererCheck', NULL,
    '$.publicAccessAllowedRefererDomains', NULL,
    '$.publicAccessEnableAccessLog', NULL,
    '$.publicAccessAccessLogSampleRate', NULL,
    '$.publicAccessAsyncLog', NULL
)
WHERE `config_key` = 'oss_v2_base';

-- 添加新的点分格式 key（保留原值）
UPDATE `sys_config`
SET `config_value` = JSON_SET(
    `config_value`,
    -- ========== 公开访问安全配置（点分格式）==========
    '$.public.access.enable.rate.limit',
        COALESCE(JSON_EXTRACT(config_value, '$.publicAccessEnableRateLimit'), 'true'),
    '$.public.access.rate.limit.window.seconds',
        COALESCE(JSON_EXTRACT(config_value, '$.publicAccessRateLimitWindowSeconds'), '60'),
    '$.public.access.rate.limit.max.requests',
        COALESCE(JSON_EXTRACT(config_value, '$.publicAccessRateLimitMaxRequests'), '100'),
    '$.public.access.enable.referer.check',
        COALESCE(JSON_EXTRACT(config_value, '$.publicAccessEnableRefererCheck'), 'true'),
    '$.public.access.allowed.referer.domains',
        COALESCE(JSON_EXTRACT(config_value, '$.publicAccessAllowedRefererDomains'), 'localhost,127.0.0.1'),
    '$.public.access.enable.access.log',
        COALESCE(JSON_EXTRACT(config_value, '$.publicAccessEnableAccessLog'), 'true'),
    '$.public.access.access.log.sample.rate',
        COALESCE(JSON_EXTRACT(config_value, '$.publicAccessAccessLogSampleRate'), '0.1'),
    '$.public.access.async.log',
        COALESCE(JSON_EXTRACT(config_value, '$.publicAccessAsyncLog'), 'true')
)
WHERE `config_key` = 'oss_v2_base';

-- 验证迁移结果
SELECT
    config_key,
    -- 新格式（点分）
    JSON_EXTRACT(config_value, '$.public.access.enable.rate.limit') as rate_limit_enabled_new,
    JSON_EXTRACT(config_value, '$.public.access.rate.limit.window.seconds') as rate_limit_window_new,
    JSON_EXTRACT(config_value, '$.public.access.rate.limit.max.requests') as rate_limit_max_new,
    JSON_EXTRACT(config_value, '$.public.access.enable.referer.check') as referer_check_enabled_new,
    JSON_EXTRACT(config_value, '$.public.access.allowed.referer.domains') as allowed_domains_new,
    JSON_EXTRACT(config_value, '$.public.access.enable.access.log') as access_log_enabled_new,
    JSON_EXTRACT(config_value, '$.public.access.access.log.sample.rate') as sample_rate_new,
    JSON_EXTRACT(config_value, '$.public.access.async.log') as async_log_new,
    -- 旧格式（驼峰）- 应该为 NULL
    JSON_EXTRACT(config_value, '$.publicAccessEnableRateLimit') as rate_limit_enabled_old,
    JSON_EXTRACT(config_value, '$.publicAccessRateLimitWindowSeconds') as rate_limit_window_old
FROM sys_config
WHERE config_key = 'oss_v2_base';

-- 查看完整的 config_value（调试用）
-- SELECT config_key, config_value FROM sys_config WHERE config_key = 'oss_v2_base';