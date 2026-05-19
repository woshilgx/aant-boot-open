package vip.angryant.project.ossV2.config;

import lombok.Builder;
import lombok.Data;

/**
 * OSS V2 腾讯云配置
 *
 * @author lgx
 * @date 2026-02-13
 */
@Data
@Builder
public class OssV2TencentConfig {

    /** COS区域 */
    private String region;

    /** Secret ID */
    private String secretId;

    /** Secret Key */
    private String secretKey;

    /** Bucket名称(覆盖全局) */
    private String bucketName;
}