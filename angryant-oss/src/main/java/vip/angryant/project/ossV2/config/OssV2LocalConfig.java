package vip.angryant.project.ossV2.config;

import lombok.Builder;
import lombok.Data;

/**
 * OSS V2 本地存储配置
 *
 * @author lgx
 * @date 2026-02-13
 */
@Data
@Builder
public class OssV2LocalConfig {

    /** 基础存储路径 */
    private String basePath;

    /** 访问URL前缀 */
    private String publicUrlPrefix;

    /** 分片上传临时路径 */
    private String tempPath;

    /** 分片阈值（MB） */
    private Integer chunkThreshold;
}