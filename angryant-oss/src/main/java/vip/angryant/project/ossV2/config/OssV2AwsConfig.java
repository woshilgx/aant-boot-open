package vip.angryant.project.ossV2.config;

import lombok.Builder;
import lombok.Data;

/**
 * OSS V2 AWS S3 配置
 *
 * @author lgx
 * @date 2026-02-13
 */
@Data
@Builder
public class OssV2AwsConfig {

    /** S3区域 */
    private String region;

    /** Access Key ID */
    private String accessKeyId;

    /** Secret Key */
    private String secretKey;

    /** Bucket名称(覆盖全局) */
    private String bucketName;
}
