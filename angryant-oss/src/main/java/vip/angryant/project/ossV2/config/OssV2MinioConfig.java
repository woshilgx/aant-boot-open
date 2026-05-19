package vip.angryant.project.ossV2.config;

import lombok.Builder;
import lombok.Data;

/**
 * OSS V2 MinIO 配置
 *
 * @author lgx
 * @date 2026-02-13
 */
@Data
@Builder
public class OssV2MinioConfig {

    /** 服务端点 */
    private String endpoint;

    /** 访问密钥 */
    private String accessKey;

    /** 密钥 */
    private String secretKey;

    /** 路径样式访问 */
    private Boolean pathStyleAccess;

    /** Bucket名称(覆盖全局) */
    private String bucketName;
}