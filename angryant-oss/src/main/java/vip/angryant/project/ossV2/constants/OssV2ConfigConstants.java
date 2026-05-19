package vip.angryant.project.ossV2.constants;

/**
 * OSS V2 配置常量定义
 *
 * @author lgx
 * @date 2026-02-13
 */
public class OssV2ConfigConstants {

    /**
     * 配置键值常量
     */
    public static class ConfigKeys {
        public static final String BASE = "oss_v2_base";
        public static final String LOCAL = "oss_v2_local";
        public static final String MINIO = "oss_v2_minio";
        public static final String ALIYUN = "oss_v2_aliyun";
        public static final String TENCENT = "oss_v2_tencent";
        public static final String AWSS3 = "oss_v2_awss3";

        public static String[] values() {
            return new String[]{BASE, LOCAL, MINIO, ALIYUN, TENCENT, AWSS3};
        }
    }

    /**
     * 基础配置键值
     */
    public static class BaseKeys {
        public static final String STORAGE_TYPE = "storage.type";
        public static final String BUCKET_NAME = "bucket.name";
        public static final String DEFAULT_ACCESS_LEVEL = "default.access.level";
        public static final String UPLOAD_MAX_FILE_SIZE = "upload.max.file.size";
        public static final String UPLOAD_MAX_COUNT = "upload.max.count";
        public static final String ALLOWED_TYPES = "upload.allowed.types";
        public static final String TOKEN_EXPIRE_MINUTES = "token.expire.minutes";
        public static final String TOKEN_MAX_ACCESS_COUNT = "token.max.access.count";
    }

    /**
     * 本地存储配置键值
     */
    public static class LocalKeys {
        public static final String BASE_PATH = "base.path";
        public static final String PUBLIC_URL_PREFIX = "public.url.prefix";
        /** 分片临时路径 */
        public static final String TEMP_PATH = "temp.path";
        /** 分片阈值（MB） */
        public static final String CHUNK_THRESHOLD = "chunk.threshold";
    }

    /**
     * MinIO 配置键值
     */
    public static class MinioKeys {
        public static final String ENDPOINT = "endpoint";
        public static final String ACCESS_KEY = "access.key";
        public static final String SECRET_KEY = "secret.key";
        public static final String PATH_STYLE_ACCESS = "path.style.access";
        public static final String BUCKET_NAME = "bucket.name";
    }

    /**
     * 阿里云配置键值
     */
    public static class AliyunKeys {
        public static final String ENDPOINT = "endpoint";
        public static final String ACCESS_KEY_ID = "access.key.id";
        public static final String ACCESS_KEY_SECRET = "access.key.secret";
        public static final String BUCKET_NAME = "bucket.name";
        public static final String USE_CDN = "use.cdn";
        public static final String CDN_DOMAIN = "cdn.domain";
    }

    /**
     * 腾讯云配置键值
     */
    public static class TencentKeys {
        public static final String REGION = "region";
        public static final String SECRET_ID = "secret.id";
        public static final String SECRET_KEY = "secret.key";
        public static final String BUCKET_NAME = "bucket.name";
    }

    /**
     * AWS S3 配置键值
     */
    public static class AwsKeys {
        public static final String REGION = "region";
        public static final String ACCESS_KEY_ID = "access.key.id";
        public static final String SECRET_KEY = "secret.key";
        public static final String BUCKET_NAME = "bucket.name";
    }

    /**
     * 默认值
     */
    public static class Defaults {
        // 基础配置默认值
        public static final String STORAGE_TYPE = "local";
        public static final String BUCKET_NAME = "angryant-oss-v2";
        public static final String DEFAULT_ACCESS_LEVEL = "PRIVATE";
        public static final Integer UPLOAD_MAX_FILE_SIZE = 100;
        public static final Integer UPLOAD_MAX_COUNT = 5;
        public static final Integer TOKEN_EXPIRE_MINUTES = 30;
        public static final Integer TOKEN_MAX_ACCESS_COUNT = 1;
        public static final Integer CHUNK_THRESHOLD = 20;  // 分片阈值（MB），默认20MB

        // 本地存储默认值
        public static final String LOCAL_BASE_PATH = "D:/angryant/uploadPath/ossV2";
        public static final String LOCAL_PUBLIC_URL_PREFIX = "http://localhost:8080/ossV2/public";
        /** 分片临时路径默认值 */
        public static final String LOCAL_TEMP_PATH = "D:/angryant/uploadPath/temp/oss_v2_uploads";

        // MinIO 默认值
        public static final String MINIO_ENDPOINT = "http://localhost:9000";
        public static final String MINIO_ACCESS_KEY = "minioadmin";
        public static final String MINIO_SECRET_KEY = "minioadmin123";
        public static final Boolean MINIO_PATH_STYLE_ACCESS = true;

        // 阿里云默认值
        public static final String ALIYUN_ENDPOINT = "oss-cn-hangzhou.aliyuncs.com";
        public static final String ALIYUN_ACCESS_KEY_ID = "";
        public static final String ALIYUN_ACCESS_KEY_SECRET = "";
        public static final Boolean ALIYUN_USE_CDN = false;
        public static final String ALIYUN_CDN_DOMAIN = "";

        // 腾讯云默认值
        public static final String TENCENT_REGION = "ap-guangzhou";
        public static final String TENCENT_SECRET_ID = "";
        public static final String TENCENT_SECRET_KEY = "";

        // AWS S3 默认值
        public static final String AWS_S3_REGION = "us-east-1";
        public static final String AWS_S3_ACCESS_KEY_ID = "";
        public static final String AWS_S3_SECRET_KEY = "";
    }

    /**
     * 存储类型常量
     */
    public static class StoreTypes {
        public static final String LOCAL = "local";
        public static final String MINIO = "minio";
        public static final String ALI_OSS = "ali_oss";
        public static final String TX_OSS = "tx_oss";
        public static final String AWS_S3 = "aws_s3";
    }

    /**
     * 缓存配置
     */
    public static class Cache {
        /** 配置类型 */
        public static final Integer CONFIG_TYPE = 2;

        /** 缓存过期时间(秒) - 1小时 */
        public static final Integer EXPIRE_SECONDS = 3600;
    }

    /**
     * ========== ✅ 新增：公开访问安全配置常量 ==========
     */
    /**
     * 公开访问安全配置常量
     */
    public static class PublicAccessConfig {
        /** 启用IP限流 */
        public static final String ENABLE_RATE_LIMIT = "public.access.enable.rate.limit";
        /** 限流时间窗口（秒） */
        public static final String RATE_LIMIT_WINDOW_SECONDS = "public.access.rate.limit.window.seconds";
        /** 时间窗口内最大请求次数 */
        public static final String RATE_LIMIT_MAX_REQUESTS = "public.access.rate.limit.max.requests";
        /** 启用Referer防盗链检查 */
        public static final String ENABLE_REFERER_CHECK = "public.access.enable.referer.check";
        /** 允许的Referer域名列表（逗号分隔） */
        public static final String ALLOWED_REFERER_DOMAINS = "public.access.allowed.referer.domains";
        /** 启用访问日志记录 */
        public static final String ENABLE_ACCESS_LOG = "public.access.enable.access.log";
        /** 访问日志采样率（0.0-1.0） */
        public static final String ACCESS_LOG_SAMPLE_RATE = "public.access.access.log.sample.rate";
        /** 异步记录访问日志 */
        public static final String ASYNC_LOG = "public.access.async.log";
    }

    /**
     * 访问类型常量
     */
    public static class AccessType {
        /** 公开文件直接访问 */
        public static final String DIRECT = "DIRECT";

        /** 私有文件令牌访问 */
        public static final String TOKEN = "TOKEN";
    }

    /**
     * 访问结果常量
     */
    public static class AccessResult {
        /** 访问成功 */
        public static final String SUCCESS = "SUCCESS";

        /** 访问拒绝 */
        public static final String DENIED = "DENIED";
    }

    /**
     * Redis Key 常量
     */
    public static class RedisKeys {
        /**
         * IP访问限流Key前缀
         * 完整Key格式: oss:v2:rate:limit:{ip}
         */
        public static final String RATE_LIMIT_KEY_PREFIX = "oss:v2:rate:limit:";

        /**
         * IP限流Key过期时间（秒）
         * 建议比限流窗口时间长，避免未到期就过期
         */
        public static final long RATE_LIMIT_EXPIRE_SECONDS = 120;
    }
}