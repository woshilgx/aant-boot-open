-- =============================================================
-- OSS V2 公开文件访问安全配置初始化脚本
-- 作者: lgx
-- 日期: 2026-02-26
-- 说明: 在 sys_config 表的 oss_v2_base 配置中添加公开访问安全配置
-- =============================================================

-- 更新 oss_v2_base 配置（添加公开访问安全配置）
UPDATE `sys_config`
SET `config_value` = JSON_SET(
    `config_value`,
    -- ========== 公开文件访问安全配置 ==========
    '$.publicAccessEnableRateLimit', 'true',
    '$.publicAccessRateLimitWindowSeconds', '60',
    '$.publicAccessRateLimitMaxRequests', '100',
    '$.publicAccessEnableRefererCheck', 'true',
    '$.publicAccessAllowedRefererDomains', 'localhost,127.0.0.1',
    '$.publicAccessEnableAccessLog', 'true',
    '$.publicAccessAccessLogSampleRate', '0.1',
    '$.publicAccessAsyncLog', 'true'
)
WHERE `config_key` = 'oss_v2_base';

-- 验证配置
SELECT
    config_key,
    JSON_EXTRACT(config_value, '$.publicAccessEnableRateLimit') as rateLimitEnabled,
    JSON_EXTRACT(config_value, '$.publicAccessRateLimitWindowSeconds') as rateLimitWindow,
    JSON_EXTRACT(config_value, '$.publicAccessRateLimitMaxRequests') as rateLimitMaxRequests,
    JSON_EXTRACT(config_value, '$.publicAccessEnableRefererCheck') as refererCheckEnabled,
    JSON_EXTRACT(config_value, '$.publicAccessAllowedRefererDomains') as allowedDomains,
    JSON_EXTRACT(config_value, '$.publicAccessEnableAccessLog') as logEnabled,
    JSON_EXTRACT(config_value, '$.publicAccessAccessLogSampleRate') as sampleRate,
    JSON_EXTRACT(config_value, '$.publicAccessAsyncLog') as asyncLog
FROM sys_config
WHERE config_key = 'oss_v2_base';