package vip.angryant.project.ossV2.config;

import lombok.Builder;
import lombok.Data;

/**
 * OSS V2 阿里云配置
 *
 * @author lgx
 * @date 2026-02-13
 */
@Data
@Builder
public class OssV2AliyunConfig {

    /** OSS端点 */
    private String endpoint;

    /** AccessKey ID */
    private String accessKeyId;

    /** AccessKey Secret */
    private String accessKeySecret;

    /** Bucket名称(覆盖全局) */
    private String bucketName;

    /** 使用CDN加速 */
    private Boolean useCdn;

    /** CDN域名 */
    private String cdnDomain;
}