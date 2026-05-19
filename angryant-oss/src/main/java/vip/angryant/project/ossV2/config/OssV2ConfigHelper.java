package vip.angryant.project.ossV2.config;

import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.project.ossV2.constants.OssV2ConfigConstants;
import vip.angryant.project.system.service.ISysConfigService;

import java.util.*;

/**
 * OSS V2 配置助手
 * 职责：OSS 配置的业务逻辑（读取、key 转换）
 * 所有 SysConfig 数据操作统一通过 ISysConfigService 完成
 *
 * @author lgx
 * @date 2026-02-13
 */
@Component
public class OssV2ConfigHelper {

    @Autowired
    private ISysConfigService configService;

    // ========== 基础配置读取 ==========

    /**
     * 获取存储类型
     */
    public String getStorageType() {
        return getBaseConfig(
                OssV2ConfigConstants.BaseKeys.STORAGE_TYPE,
                OssV2ConfigConstants.Defaults.STORAGE_TYPE);
    }

    /**
     * 获取全局存储桶名称
     */
    public String getBucketName() {
        return getBaseConfig(
                OssV2ConfigConstants.BaseKeys.BUCKET_NAME,
                OssV2ConfigConstants.Defaults.BUCKET_NAME);
    }

    /**
     * 获取默认访问级别
     */
    public String getDefaultAccessLevel() {
        return getBaseConfig(
                OssV2ConfigConstants.BaseKeys.DEFAULT_ACCESS_LEVEL,
                OssV2ConfigConstants.Defaults.DEFAULT_ACCESS_LEVEL);
    }

    /**
     * 获取单文件最大大小(MB)
     */
    public Integer getMaxFileSize() {
        String value = getBaseConfig(
                OssV2ConfigConstants.BaseKeys.UPLOAD_MAX_FILE_SIZE,
                String.valueOf(OssV2ConfigConstants.Defaults.UPLOAD_MAX_FILE_SIZE));
        return parseInteger(value, OssV2ConfigConstants.Defaults.UPLOAD_MAX_FILE_SIZE);
    }

    /**
     * 获取批量上传最大数量
     */
    public Integer getMaxUploadCount() {
        String value = getBaseConfig(
                OssV2ConfigConstants.BaseKeys.UPLOAD_MAX_COUNT,
                String.valueOf(OssV2ConfigConstants.Defaults.UPLOAD_MAX_COUNT));
        return parseInteger(value, OssV2ConfigConstants.Defaults.UPLOAD_MAX_COUNT);
    }

    /**
     * 获取Token过期时间(分钟)
     */
    public Integer getTokenExpireMinutes() {
        String value = getBaseConfig(
                OssV2ConfigConstants.BaseKeys.TOKEN_EXPIRE_MINUTES,
                String.valueOf(OssV2ConfigConstants.Defaults.TOKEN_EXPIRE_MINUTES));
        return parseInteger(value, OssV2ConfigConstants.Defaults.TOKEN_EXPIRE_MINUTES);
    }

    /**
     * 获取Token最大访问次数
     */
    public Integer getTokenMaxAccessCount() {
        String value = getBaseConfig(
                OssV2ConfigConstants.BaseKeys.TOKEN_MAX_ACCESS_COUNT,
                String.valueOf(OssV2ConfigConstants.Defaults.TOKEN_MAX_ACCESS_COUNT));
        return parseInteger(value, OssV2ConfigConstants.Defaults.TOKEN_MAX_ACCESS_COUNT);
    }

    /**
     * 获取分片阈值(MB)
     * 大于该值的文件将使用分片上传，提高上传成功率和断点续传能力
     */
    public Integer getChunkThreshold() {
        String value = getConfig(
                OssV2ConfigConstants.ConfigKeys.LOCAL,
                OssV2ConfigConstants.LocalKeys.CHUNK_THRESHOLD,
                String.valueOf(OssV2ConfigConstants.Defaults.CHUNK_THRESHOLD));
        return parseInteger(value, OssV2ConfigConstants.Defaults.CHUNK_THRESHOLD);
    }

    /**
     * 获取允许的文件类型列表
     * 支持两种格式：
     * 1. JSON数组格式：["jpg","png","gif"]
     * 2. 逗号分隔格式：jpg,png,gif
     * @return 文件类型列表，如果配置为空或解析失败则返回空列表
     */
    public List<String> getAllowedTypes() {
        String value = getBaseConfig(
                OssV2ConfigConstants.BaseKeys.ALLOWED_TYPES,
                null);
        if (StringUtils.isEmpty(value)) {
            return new ArrayList<>();
        }

        try {
            // 先尝试JSON数组格式解析
            return JSON.parseArray(value, String.class);
        } catch (Exception e) {
            try {
                // JSON解析失败，尝试逗号分隔格式（兼容前端）
                String[] parts = value.split(",");
                List<String> result = new ArrayList<>();
                for (String part : parts) {
                    String trimmed = part.trim();
                    if (StringUtils.isNotEmpty(trimmed)) {
                        result.add(trimmed);
                    }
                }
                return result;
            } catch (Exception ex) {
                // 两种格式都解析失败，返回空列表
                return new ArrayList<>();
            }
        }
    }

    // ========== 本地存储配置读取 ==========

    /**
     * 获取本地存储配置
     */
    public OssV2LocalConfig getLocalConfig() {
        return OssV2LocalConfig.builder()
                .basePath(getConfig(
                        OssV2ConfigConstants.ConfigKeys.LOCAL,
                        OssV2ConfigConstants.LocalKeys.BASE_PATH,
                        OssV2ConfigConstants.Defaults.LOCAL_BASE_PATH))
                .publicUrlPrefix(getConfig(
                        OssV2ConfigConstants.ConfigKeys.LOCAL,
                        OssV2ConfigConstants.LocalKeys.PUBLIC_URL_PREFIX,
                        OssV2ConfigConstants.Defaults.LOCAL_PUBLIC_URL_PREFIX))
                .tempPath(getConfig(
                        OssV2ConfigConstants.ConfigKeys.LOCAL,
                        OssV2ConfigConstants.LocalKeys.TEMP_PATH,
                        OssV2ConfigConstants.Defaults.LOCAL_TEMP_PATH))
                .chunkThreshold(getChunkThreshold())
                .build();
    }

    // ========== MinIO 配置读取 ==========

    /**
     * 获取MinIO配置
     */
    public OssV2MinioConfig getMinioConfig() {
        String bucketName = getConfig(
                OssV2ConfigConstants.ConfigKeys.MINIO,
                OssV2ConfigConstants.MinioKeys.BUCKET_NAME,
                null);
        if (StringUtils.isEmpty(bucketName)) {
            bucketName = getBucketName();
        }

        return OssV2MinioConfig.builder()
                .endpoint(getConfig(
                        OssV2ConfigConstants.ConfigKeys.MINIO,
                        OssV2ConfigConstants.MinioKeys.ENDPOINT,
                        OssV2ConfigConstants.Defaults.MINIO_ENDPOINT))
                .accessKey(getConfig(
                        OssV2ConfigConstants.ConfigKeys.MINIO,
                        OssV2ConfigConstants.MinioKeys.ACCESS_KEY,
                        OssV2ConfigConstants.Defaults.MINIO_ACCESS_KEY))
                .secretKey(getConfig(
                        OssV2ConfigConstants.ConfigKeys.MINIO,
                        OssV2ConfigConstants.MinioKeys.SECRET_KEY,
                        OssV2ConfigConstants.Defaults.MINIO_SECRET_KEY))
                .pathStyleAccess(getBooleanConfig(
                        OssV2ConfigConstants.ConfigKeys.MINIO,
                        OssV2ConfigConstants.MinioKeys.PATH_STYLE_ACCESS,
                        OssV2ConfigConstants.Defaults.MINIO_PATH_STYLE_ACCESS))
                .bucketName(bucketName)
                .build();
    }

    // ========== 阿里云配置读取 ==========

    /**
     * 获取阿里云OSS配置
     */
    public OssV2AliyunConfig getAliyunConfig() {
        String bucketName = getConfig(
                OssV2ConfigConstants.ConfigKeys.ALIYUN,
                OssV2ConfigConstants.AliyunKeys.BUCKET_NAME,
                null);
        if (StringUtils.isEmpty(bucketName)) {
            bucketName = getBucketName();
        }

        return OssV2AliyunConfig.builder()
                .endpoint(getConfig(
                        OssV2ConfigConstants.ConfigKeys.ALIYUN,
                        OssV2ConfigConstants.AliyunKeys.ENDPOINT,
                        OssV2ConfigConstants.Defaults.ALIYUN_ENDPOINT))
                .accessKeyId(getConfig(
                        OssV2ConfigConstants.ConfigKeys.ALIYUN,
                        OssV2ConfigConstants.AliyunKeys.ACCESS_KEY_ID,
                        OssV2ConfigConstants.Defaults.ALIYUN_ACCESS_KEY_ID))
                .accessKeySecret(getConfig(
                        OssV2ConfigConstants.ConfigKeys.ALIYUN,
                        OssV2ConfigConstants.AliyunKeys.ACCESS_KEY_SECRET,
                        OssV2ConfigConstants.Defaults.ALIYUN_ACCESS_KEY_SECRET))
                .bucketName(bucketName)
                .useCdn(getBooleanConfig(
                        OssV2ConfigConstants.ConfigKeys.ALIYUN,
                        OssV2ConfigConstants.AliyunKeys.USE_CDN,
                        OssV2ConfigConstants.Defaults.ALIYUN_USE_CDN))
                .cdnDomain(getConfig(
                        OssV2ConfigConstants.ConfigKeys.ALIYUN,
                        OssV2ConfigConstants.AliyunKeys.CDN_DOMAIN,
                        OssV2ConfigConstants.Defaults.ALIYUN_CDN_DOMAIN))
                .build();
    }

    // ========== 腾讯云配置读取 ==========

    /**
     * 获取腾讯云COS配置
     */
    public OssV2TencentConfig getTencentConfig() {
        String bucketName = getConfig(
                OssV2ConfigConstants.ConfigKeys.TENCENT,
                OssV2ConfigConstants.TencentKeys.BUCKET_NAME,
                null);
        if (StringUtils.isEmpty(bucketName)) {
            bucketName = getBucketName();
        }

        return OssV2TencentConfig.builder()
                .region(getConfig(
                        OssV2ConfigConstants.ConfigKeys.TENCENT,
                        OssV2ConfigConstants.TencentKeys.REGION,
                        OssV2ConfigConstants.Defaults.TENCENT_REGION))
                .secretId(getConfig(
                        OssV2ConfigConstants.ConfigKeys.TENCENT,
                        OssV2ConfigConstants.TencentKeys.SECRET_ID,
                        OssV2ConfigConstants.Defaults.TENCENT_SECRET_ID))
                .secretKey(getConfig(
                        OssV2ConfigConstants.ConfigKeys.TENCENT,
                        OssV2ConfigConstants.TencentKeys.SECRET_KEY,
                        OssV2ConfigConstants.Defaults.TENCENT_SECRET_KEY))
                .bucketName(bucketName)
                .build();
    }

    // ========== AWS S3 配置读取 ==========

    /**
     * 获取AWS S3配置
     */
    public OssV2AwsConfig getAwsConfig() {
        String bucketName = getConfig(
                OssV2ConfigConstants.ConfigKeys.AWSS3,
                OssV2ConfigConstants.AwsKeys.BUCKET_NAME,
                null);
        if (StringUtils.isEmpty(bucketName)) {
            bucketName = getBucketName();
        }

        return OssV2AwsConfig.builder()
                .region(getConfig(
                        OssV2ConfigConstants.ConfigKeys.AWSS3,
                        OssV2ConfigConstants.AwsKeys.REGION,
                        OssV2ConfigConstants.Defaults.AWS_S3_REGION))
                .accessKeyId(getConfig(
                        OssV2ConfigConstants.ConfigKeys.AWSS3,
                        OssV2ConfigConstants.AwsKeys.ACCESS_KEY_ID,
                        OssV2ConfigConstants.Defaults.AWS_S3_ACCESS_KEY_ID))
                .secretKey(getConfig(
                        OssV2ConfigConstants.ConfigKeys.AWSS3,
                        OssV2ConfigConstants.AwsKeys.SECRET_KEY,
                        OssV2ConfigConstants.Defaults.AWS_S3_SECRET_KEY))
                .bucketName(bucketName)
                .build();
    }

    // ========== 更新配置方法 ==========

    /**
     * 更新基础配置
     */
    public void updateBaseConfig(Map<String, String> updates) {
        Map<String, String> converted = convertBaseConfigKeys(updates);
        configService.updateJsonConfigItems(
                OssV2ConfigConstants.ConfigKeys.BASE,
                converted
        );
    }

    /**
     * 更新本地存储配置
     */
    public void updateLocalConfig(Map<String, String> updates) {
        Map<String, String> converted = convertLocalConfigKeys(updates);
        configService.updateJsonConfigItems(
                OssV2ConfigConstants.ConfigKeys.LOCAL,
                converted
        );
    }

    /**
     * 更新MinIO配置
     */
    public void updateMinioConfig(Map<String, String> updates) {
        Map<String, String> converted = convertMinioConfigKeys(updates);
        configService.updateJsonConfigItems(
                OssV2ConfigConstants.ConfigKeys.MINIO,
                converted
        );
    }

    /**
     * 更新阿里云配置
     */
    public void updateAliyunConfig(Map<String, String> updates) {
        Map<String, String> converted = convertAliyunConfigKeys(updates);
        configService.updateJsonConfigItems(
                OssV2ConfigConstants.ConfigKeys.ALIYUN,
                converted
        );
    }

    /**
     * 更新腾讯云配置
     */
    public void updateTencentConfig(Map<String, String> updates) {
        Map<String, String> converted = convertTencentConfigKeys(updates);
        configService.updateJsonConfigItems(
                OssV2ConfigConstants.ConfigKeys.TENCENT,
                converted
        );
    }

    /**
     * 更新AWS S3配置
     */
    public void updateAwsConfig(Map<String, String> updates) {
        Map<String, String> converted = convertAwsConfigKeys(updates);
        configService.updateJsonConfigItems(
                OssV2ConfigConstants.ConfigKeys.AWSS3,
                converted
        );
    }

    /**
     * 重置所有配置为默认值
     */
    public void resetAllToDefault() {
        // TODO: 实现重置所有配置为默认值
        // 可以调用 configService.getOrCreateJsonConfig() 方法
    }

    /**
     * 清除所有OSS V2配置缓存
     */
    public void clearAllCache() {
        for (String configKey : OssV2ConfigConstants.ConfigKeys.values()) {
            configService.clearConfigCache(configKey);
        }
    }

    // ========== 私有方法：配置 Key 转换（业务逻辑） ==========

    /**
     * 转换基础配置key（驼峰 → 点分格式）
     */
    private Map<String, String> convertBaseConfigKeys(Map<String, String> input) {
        Map<String, String> result = new HashMap<>();
        for (Map.Entry<String, String> entry : input.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();

            // 将驼峰命名转换为点分格式
            switch (key) {
                case "storageType":
                    result.put(OssV2ConfigConstants.BaseKeys.STORAGE_TYPE, value);
                    break;
                case "bucketName":
                    result.put(OssV2ConfigConstants.BaseKeys.BUCKET_NAME, value);
                    break;
                case "defaultAccessLevel":
                    result.put(OssV2ConfigConstants.BaseKeys.DEFAULT_ACCESS_LEVEL, value);
                    break;
                case "maxFileSize":
                    result.put(OssV2ConfigConstants.BaseKeys.UPLOAD_MAX_FILE_SIZE, value);
                    break;
                case "maxUploadCount":
                    result.put(OssV2ConfigConstants.BaseKeys.UPLOAD_MAX_COUNT, value);
                    break;
                case "allowedTypes":
                    result.put(OssV2ConfigConstants.BaseKeys.ALLOWED_TYPES, value);
                    break;
                case "tokenExpireMinutes":
                    result.put(OssV2ConfigConstants.BaseKeys.TOKEN_EXPIRE_MINUTES, value);
                    break;
                case "tokenMaxAccessCount":
                    result.put(OssV2ConfigConstants.BaseKeys.TOKEN_MAX_ACCESS_COUNT, value);
                    break;
                // ========== 公开访问安全配置 ==========
                case "publicAccessEnableRateLimit":
                    result.put(OssV2ConfigConstants.PublicAccessConfig.ENABLE_RATE_LIMIT, value);
                    break;
                case "publicAccessRateLimitWindowSeconds":
                    result.put(OssV2ConfigConstants.PublicAccessConfig.RATE_LIMIT_WINDOW_SECONDS, value);
                    break;
                case "publicAccessRateLimitMaxRequests":
                    result.put(OssV2ConfigConstants.PublicAccessConfig.RATE_LIMIT_MAX_REQUESTS, value);
                    break;
                case "publicAccessEnableRefererCheck":
                    result.put(OssV2ConfigConstants.PublicAccessConfig.ENABLE_REFERER_CHECK, value);
                    break;
                case "publicAccessAllowedRefererDomains":
                    result.put(OssV2ConfigConstants.PublicAccessConfig.ALLOWED_REFERER_DOMAINS, value);
                    break;
                case "publicAccessEnableAccessLog":
                    result.put(OssV2ConfigConstants.PublicAccessConfig.ENABLE_ACCESS_LOG, value);
                    break;
                case "publicAccessAccessLogSampleRate":
                    result.put(OssV2ConfigConstants.PublicAccessConfig.ACCESS_LOG_SAMPLE_RATE, value);
                    break;
                case "publicAccessAsyncLog":
                    result.put(OssV2ConfigConstants.PublicAccessConfig.ASYNC_LOG, value);
                    break;
                default:
                    // 未知key，直接保留
                    result.put(key, value);
                    break;
            }
        }
        return result;
    }

    /**
     * 转换本地存储配置key（驼峰 → 点分格式）
     */
    private Map<String, String> convertLocalConfigKeys(Map<String, String> input) {
        Map<String, String> result = new HashMap<>();
        for (Map.Entry<String, String> entry : input.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();

            switch (key) {
                case "basePath":
                    result.put(OssV2ConfigConstants.LocalKeys.BASE_PATH, value);
                    break;
                case "publicUrlPrefix":
                    result.put(OssV2ConfigConstants.LocalKeys.PUBLIC_URL_PREFIX, value);
                    break;
                case "tempPath":
                    result.put(OssV2ConfigConstants.LocalKeys.TEMP_PATH, value);
                    break;
                case "chunkThreshold":
                    result.put(OssV2ConfigConstants.LocalKeys.CHUNK_THRESHOLD, value);
                    break;
                default:
                    result.put(key, value);
                    break;
            }
        }
        return result;
    }

    /**
     * 转换MinIO配置key（驼峰 → 点分格式）
     */
    private Map<String, String> convertMinioConfigKeys(Map<String, String> input) {
        Map<String, String> result = new HashMap<>();
        for (Map.Entry<String, String> entry : input.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();

            switch (key) {
                case "endpoint":
                    result.put(OssV2ConfigConstants.MinioKeys.ENDPOINT, value);
                    break;
                case "accessKey":
                    result.put(OssV2ConfigConstants.MinioKeys.ACCESS_KEY, value);
                    break;
                case "secretKey":
                    result.put(OssV2ConfigConstants.MinioKeys.SECRET_KEY, value);
                    break;
                case "pathStyleAccess":
                    result.put(OssV2ConfigConstants.MinioKeys.PATH_STYLE_ACCESS, value);
                    break;
                case "bucketName":
                    result.put(OssV2ConfigConstants.MinioKeys.BUCKET_NAME, value);
                    break;
                default:
                    result.put(key, value);
                    break;
            }
        }
        return result;
    }

    /**
     * 转换阿里云配置key（驼峰 → 点分格式）
     */
    private Map<String, String> convertAliyunConfigKeys(Map<String, String> input) {
        Map<String, String> result = new HashMap<>();
        for (Map.Entry<String, String> entry : input.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();

            switch (key) {
                case "endpoint":
                    result.put(OssV2ConfigConstants.AliyunKeys.ENDPOINT, value);
                    break;
                case "accessKeyId":
                    result.put(OssV2ConfigConstants.AliyunKeys.ACCESS_KEY_ID, value);
                    break;
                case "accessKeySecret":
                    result.put(OssV2ConfigConstants.AliyunKeys.ACCESS_KEY_SECRET, value);
                    break;
                case "bucketName":
                    result.put(OssV2ConfigConstants.AliyunKeys.BUCKET_NAME, value);
                    break;
                case "useCdn":
                    result.put(OssV2ConfigConstants.AliyunKeys.USE_CDN, value);
                    break;
                case "cdnDomain":
                    result.put(OssV2ConfigConstants.AliyunKeys.CDN_DOMAIN, value);
                    break;
                default:
                    result.put(key, value);
                    break;
            }
        }
        return result;
    }

    /**
     * 转换腾讯云配置key（驼峰 → 点分格式）
     */
    private Map<String, String> convertTencentConfigKeys(Map<String, String> input) {
        Map<String, String> result = new HashMap<>();
        for (Map.Entry<String, String> entry : input.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();

            switch (key) {
                case "region":
                    result.put(OssV2ConfigConstants.TencentKeys.REGION, value);
                    break;
                case "secretId":
                    result.put(OssV2ConfigConstants.TencentKeys.SECRET_ID, value);
                    break;
                case "secretKey":
                    result.put(OssV2ConfigConstants.TencentKeys.SECRET_KEY, value);
                    break;
                case "bucketName":
                    result.put(OssV2ConfigConstants.TencentKeys.BUCKET_NAME, value);
                    break;
                default:
                    result.put(key, value);
                    break;
            }
        }
        return result;
    }

    /**
     * 转换AWS S3配置key（驼峰 → 点分格式）
     */
    private Map<String, String> convertAwsConfigKeys(Map<String, String> input) {
        Map<String, String> result = new HashMap<>();
        for (Map.Entry<String, String> entry : input.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();

            switch (key) {
                case "region":
                    result.put(OssV2ConfigConstants.AwsKeys.REGION, value);
                    break;
                case "accessKeyId":
                    result.put(OssV2ConfigConstants.AwsKeys.ACCESS_KEY_ID, value);
                    break;
                case "secretKey":
                    result.put(OssV2ConfigConstants.AwsKeys.SECRET_KEY, value);
                    break;
                case "bucketName":
                    result.put(OssV2ConfigConstants.AwsKeys.BUCKET_NAME, value);
                    break;
                default:
                    result.put(key, value);
                    break;
            }
        }
        return result;
    }

    /**
     * 从指定配置记录中获取配置值（带缓存）
     */
    private String getConfig(String configKey, String itemKey, String defaultValue) {

        // 使用 Service 提供的 JSON 方法（已包含缓存和 JSON 解析）
        String value = configService.getJsonConfigValue(configKey, itemKey);
        return StringUtils.isNotBlank(value) ? value : defaultValue;

    }

    /**
     * 获取布尔配置
     */
    private Boolean getBooleanConfig(String configKey, String itemKey, Boolean defaultValue) {
        String value = getConfig(configKey, itemKey, null);
        if (StringUtils.isEmpty(value)) {
            return defaultValue;
        }
        return Boolean.valueOf(value);
    }

    /**
     * 解析整数
     */
    private Integer parseInteger(String value, Integer defaultValue) {
        if (StringUtils.isEmpty(value)) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /**
     * 获取基础配置值
     */
    private String getBaseConfig(String itemKey, String defaultValue) {
        return getConfig(OssV2ConfigConstants.ConfigKeys.BASE, itemKey, defaultValue);
    }

    // ========== ✅ 新增：公开访问安全配置方法 ==========

    /**
     * 是否启用IP限流
     */
    public Boolean getPublicAccessEnableRateLimit() {
        String value = getBaseConfig(
                OssV2ConfigConstants.PublicAccessConfig.ENABLE_RATE_LIMIT,
                "true");
        return parseBoolean(value, true);
    }

    /**
     * 获取IP限流时间窗口（秒）
     */
    public Long getPublicAccessRateLimitWindowSeconds() {
        String value = getBaseConfig(
                OssV2ConfigConstants.PublicAccessConfig.RATE_LIMIT_WINDOW_SECONDS,
                "60");
        return parseLong(value, 60L);
    }

    /**
     * 获取IP限流最大请求次数
     */
    public Integer getPublicAccessRateLimitMaxRequests() {
        String value = getBaseConfig(
                OssV2ConfigConstants.PublicAccessConfig.RATE_LIMIT_MAX_REQUESTS,
                "100");
        return parseInteger(value, 100);
    }

    /**
     * 是否启用Referer防盗链检查
     */
    public Boolean getPublicAccessEnableRefererCheck() {
        String value = getBaseConfig(
                OssV2ConfigConstants.PublicAccessConfig.ENABLE_REFERER_CHECK,
                "true");
        return parseBoolean(value, true);
    }

    /**
     * 获取允许的Referer域名列表
     */
    public List<String> getPublicAccessAllowedRefererDomains() {
        String value = getBaseConfig(
                OssV2ConfigConstants.PublicAccessConfig.ALLOWED_REFERER_DOMAINS,
                "localhost,127.0.0.1");
        if (StringUtils.isEmpty(value)) {
            return Arrays.asList("localhost", "127.0.0.1");
        }
        return Arrays.asList(value.split(","));
    }

    /**
     * 是否启用访问日志
     */
    public Boolean getPublicAccessEnableAccessLog() {
        String value = getBaseConfig(
                OssV2ConfigConstants.PublicAccessConfig.ENABLE_ACCESS_LOG,
                "true");
        return parseBoolean(value, true);
    }

    /**
     * 获取访问日志采样率
     */
    public Double getPublicAccessAccessLogSampleRate() {
        String value = getBaseConfig(
                OssV2ConfigConstants.PublicAccessConfig.ACCESS_LOG_SAMPLE_RATE,
                "0.1");
        return parseDouble(value, 0.1);
    }

    /**
     * 是否异步写入日志
     */
    public Boolean getPublicAccessAsyncLog() {
        String value = getBaseConfig(
                OssV2ConfigConstants.PublicAccessConfig.ASYNC_LOG,
                "true");
        return parseBoolean(value, true);
    }

    // ========== ✅ 新增：辅助解析方法 ==========

    /**
     * 解析布尔值
     */
    private Boolean parseBoolean(String value, Boolean defaultValue) {
        if (StringUtils.isEmpty(value)) {
            return defaultValue;
        }
        try {
            return Boolean.parseBoolean(value);
        } catch (Exception e) {
            return defaultValue;
        }
    }

    /**
     * 解析长整型
     */
    private Long parseLong(String value, Long defaultValue) {
        if (StringUtils.isEmpty(value)) {
            return defaultValue;
        }
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /**
     * 解析双精度浮点
     */
    private Double parseDouble(String value, Double defaultValue) {
        if (StringUtils.isEmpty(value)) {
            return defaultValue;
        }
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
}
