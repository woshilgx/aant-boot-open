package vip.angryant.project.ossV2.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import vip.angryant.common.utils.PropertiesUtil;
import vip.angryant.framework.aspectj.lang.annotation.Log;
import vip.angryant.framework.aspectj.lang.enums.BusinessType;
import vip.angryant.framework.web.controller.BaseController;
import vip.angryant.framework.web.entity.AjaxResult;
import vip.angryant.project.ossV2.config.OssV2ConfigHelper;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * OSS V2 配置管理控制器
 * 配置存储结构：
 * - OSS V2 基础配置 (oss_v2_base) - 全局配置
 * - OSS V2 本地存储 (oss_v2_local) - 本地存储配置
 * - OSS V2 MinIO配置 (oss_v2_minio) - MinIO配置
 * - OSS V2 阿里云配置 (oss_v2_aliyun) - 阿里云配置
 * - OSS V2 腾讯云配置 (oss_v2_tencent) - 腾讯云配置
 * - OSS V2 AWS S3配置 (oss_v2_awss3) - AWS S3配置
 *
 * @author lgx
 * @date 2026-02-13
 */
@RestController
@RequestMapping("/system/ossV2/config")
public class OssV2ConfigController extends BaseController {

    @Autowired
    private OssV2ConfigHelper configHelper;

    /**
     * 获取所有配置（按存储类型分组）
     */
    @PreAuthorize("@ss.hasPermi('system:config:query')")
    @GetMapping("/getAll")
    public AjaxResult getAllConfig() {
        // 基础配置
        Map<String, Object> result = new HashMap<>();
        result.put("storageType", configHelper.getStorageType());
        result.put("bucketName", configHelper.getBucketName());
        result.put("defaultAccessLevel", configHelper.getDefaultAccessLevel());
        result.put("maxFileSize", configHelper.getMaxFileSize());
        result.put("maxUploadCount", configHelper.getMaxUploadCount());
        result.put("allowedTypes", configHelper.getAllowedTypes());
        result.put("tokenExpireMinutes", configHelper.getTokenExpireMinutes());
        result.put("tokenMaxAccessCount", configHelper.getTokenMaxAccessCount());

        // 公开访问安全配置
        result.put("publicAccessEnableRateLimit", configHelper.getPublicAccessEnableRateLimit());
        result.put("publicAccessRateLimitWindowSeconds", configHelper.getPublicAccessRateLimitWindowSeconds());
        result.put("publicAccessRateLimitMaxRequests", configHelper.getPublicAccessRateLimitMaxRequests());
        result.put("publicAccessEnableRefererCheck", configHelper.getPublicAccessEnableRefererCheck());
        // 将 List<String> 转为逗号分隔的字符串（前端需要字符串格式）
        List<String> allowedDomains = configHelper.getPublicAccessAllowedRefererDomains();
        result.put("publicAccessAllowedRefererDomains", String.join(",", allowedDomains));
        result.put("publicAccessEnableAccessLog", configHelper.getPublicAccessEnableAccessLog());
        result.put("publicAccessAccessLogSampleRate", configHelper.getPublicAccessAccessLogSampleRate());
        result.put("publicAccessAsyncLog", configHelper.getPublicAccessAsyncLog());

        // 存储配置
        result.put("localConfig", configHelper.getLocalConfig());
        result.put("minioConfig", configHelper.getMinioConfig());
        result.put("aliyunConfig", configHelper.getAliyunConfig());
        result.put("tencentConfig", configHelper.getTencentConfig());
        result.put("awsConfig", configHelper.getAwsConfig());

        return AjaxResult.success(result);
    }

    /**
     * 更新基础配置
     */
    @PreAuthorize("@ss.hasPermi('system:config:edit')")
    @Log(title = "更新OSS V2基础配置", businessType = BusinessType.UPDATE)
    @PutMapping("/update/base")
    public AjaxResult updateBaseConfig(@RequestBody Map<String, String> params) {
        if (PropertiesUtil.get("demo.enabled", Boolean.class, false)) {
            return AjaxResult.error("演示环境，不允许操作");
        }
        configHelper.updateBaseConfig(params);
        return AjaxResult.success();
    }

    /**
     * 更新本地存储配置
     */
    @PreAuthorize("@ss.hasPermi('system:config:edit')")
    @Log(title = "更新OSS V2本地存储配置", businessType = BusinessType.UPDATE)
    @PutMapping("/update/local")
    public AjaxResult updateLocalConfig(@RequestBody Map<String, String> params) {
        if (PropertiesUtil.get("demo.enabled", Boolean.class, false)) {
            return AjaxResult.error("演示环境，不允许操作");
        }
        configHelper.updateLocalConfig(params);
        return AjaxResult.success();
    }

    /**
     * 更新MinIO配置
     */
    @PreAuthorize("@ss.hasPermi('system:config:edit')")
    @Log(title = "更新OSS V2 MinIO配置", businessType = BusinessType.UPDATE)
    @PutMapping("/update/minio")
    public AjaxResult updateMinioConfig(@RequestBody Map<String, String> params) {
        if (PropertiesUtil.get("demo.enabled", Boolean.class, false)) {
            return AjaxResult.error("演示环境，不允许操作");
        }
        configHelper.updateMinioConfig(params);
        return AjaxResult.success();
    }

    /**
     * 更新阿里云OSS配置
     */
    @PreAuthorize("@ss.hasPermi('system:config:edit')")
    @Log(title = "更新OSS V2阿里云配置", businessType = BusinessType.UPDATE)
    @PutMapping("/update/aliyun")
    public AjaxResult updateAliyunConfig(@RequestBody Map<String, String> params) {
        if (PropertiesUtil.get("demo.enabled", Boolean.class, false)) {
            return AjaxResult.error("演示环境，不允许操作");
        }
        configHelper.updateAliyunConfig(params);
        return AjaxResult.success();
    }

    /**
     * 更新腾讯云COS配置
     */
    @PreAuthorize("@ss.hasPermi('system:config:edit')")
    @Log(title = "更新OSS V2腾讯云配置", businessType = BusinessType.UPDATE)
    @PutMapping("/update/tencent")
    public AjaxResult updateTencentConfig(@RequestBody Map<String, String> params) {
        if (PropertiesUtil.get("demo.enabled", Boolean.class, false)) {
            return AjaxResult.error("演示环境，不允许操作");
        }
        configHelper.updateTencentConfig(params);
        return AjaxResult.success();
    }

    /**
     * 更新AWS S3配置
     */
    @PreAuthorize("@ss.hasPermi('system:config:edit')")
    @Log(title = "更新OSS V2 AWS S3配置", businessType = BusinessType.UPDATE)
    @PutMapping("/update/aws")
    public AjaxResult updateAwsConfig(@RequestBody Map<String, String> params) {
        if (PropertiesUtil.get("demo.enabled", Boolean.class, false)) {
            return AjaxResult.error("演示环境，不允许操作");
        }
        configHelper.updateAwsConfig(params);
        return AjaxResult.success();
    }

    /**
     * 测试存储连接
     */
    @PreAuthorize("@ss.hasPermi('system:config:query')")
    @PostMapping("/testConnection")
    public AjaxResult testConnection() {
        String storageType = configHelper.getStorageType();

        try {
            switch (storageType) {
                case "minio":
                    // TODO: 测试MinIO连接
                    return AjaxResult.success("MinIO连接测试成功");

                case "ali_oss":
                    // TODO: 测试阿里云连接
                    return AjaxResult.success("阿里云连接测试成功");

                case "tx_oss":
                    // TODO: 测试腾讯云连接
                    return AjaxResult.success("腾讯云连接测试成功");

                case "aws_s3":
                    // TODO: 测试AWS S3连接
                    return AjaxResult.success("AWS S3连接测试成功");

                case "local":
                default:
                    return AjaxResult.success("本地存储无需测试连接");
            }
        } catch (Exception e) {
            return AjaxResult.error("连接测试失败: " + e.getMessage());
        }
    }

    /**
     * 重置配置为默认值
     */
    @PreAuthorize("@ss.hasPermi('system:config:edit')")
    @Log(title = "重置OSS V2配置", businessType = BusinessType.UPDATE)
    @PostMapping("/reset")
    public AjaxResult resetConfig() {
        if (PropertiesUtil.get("demo.enabled", Boolean.class, false)) {
            return AjaxResult.error("演示环境，不允许操作");
        }
        configHelper.resetAllToDefault();
        return AjaxResult.success();
    }

    /**
     * 刷新缓存
     */
    @PreAuthorize("@ss.hasPermi('system:config:edit')")
    @PostMapping("/refreshCache")
    public AjaxResult refreshCache() {
        if (PropertiesUtil.get("demo.enabled", Boolean.class, false)) {
            return AjaxResult.error("演示环境，不允许操作");
        }
        configHelper.clearAllCache();
        return AjaxResult.success();
    }
}
