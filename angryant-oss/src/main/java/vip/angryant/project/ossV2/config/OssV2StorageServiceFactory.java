package vip.angryant.project.ossV2.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import vip.angryant.project.ossV2.service.IOssV2StorageService;

import javax.annotation.PostConstruct;
import java.util.List;

/**
 * OSS V2 存储服务工厂
 * 根据数据库配置动态选择存储服务实现
 *
 * @author lgx
 * @date 2025-01-25
 * @version 2.1 - 改为工厂模式，支持数据库配置
 */
@Slf4j
@Component
public class OssV2StorageServiceFactory {

    @Autowired
    private OssV2ConfigHelper configHelper;

    @Autowired
    private List<IOssV2StorageService> allStorageServices;

    private IOssV2StorageService activeStorageService;

    /**
     * 初始化：根据数据库配置选择存储服务
     */
    @PostConstruct
    public void init() {
        String storageType = configHelper.getStorageType();
        log.info("========== OSS V2 存储服务初始化 ==========");
        log.info("数据库配置的存储类型: {}", storageType);
        log.info("可用的存储服务数量: {}", allStorageServices.size());

        for (IOssV2StorageService service : allStorageServices) {
            String serviceName = service.getClass().getSimpleName();
            log.info("发现存储服务: {}", serviceName);

            // 根据类名判断服务类型
            if (isMatch(serviceName, storageType)) {
                activeStorageService = service;
                log.info("✅ 存储服务初始化成功: {} (类型: {})", serviceName, storageType);
                log.info("========================================");
                return;
            }
        }

        log.warn("⚠️ 未找到匹配的存储服务实现，类型: {}，请通过管理后台检查 oss_v2_base.storage.type 配置", storageType);
        log.warn("========================================");
    }

    /**
     * 判断服务名称是否匹配存储类型
     */
    private boolean isMatch(String serviceName, String storageType) {
        String lowerServiceName = serviceName.toLowerCase();
        String lowerType = storageType.toLowerCase();

        // LocalStorageServiceImpl -> local
        // MinioStorageServiceImpl -> minio
        // AliyunStorageServiceImpl -> aliyun (如果将来实现)
        // TencentStorageServiceImpl -> tencent (如果将来实现)
        // AwsStorageServiceImpl -> awss3 (如果将来实现)

        if (lowerType.contains("local") && lowerServiceName.contains("local")) {
            return true;
        } else if (lowerType.contains("minio") && lowerServiceName.contains("minio")) {
            return true;
        } else if (lowerType.contains("aliyun") && lowerServiceName.contains("aliyun")) {
            return true;
        } else if (lowerType.contains("tencent") && lowerServiceName.contains("tencent")) {
            return true;
        } else if ((lowerType.contains("aws") || lowerType.contains("s3")) && lowerServiceName.contains("aws")) {
            return true;
        }

        return false;
    }

    /**
     * 获取当前激活的存储服务
     */
    public IOssV2StorageService getActiveStorageService() {
        if (activeStorageService == null) {
            throw new RuntimeException("存储服务未初始化，请通过管理后台检查 oss_v2_base.storage.type 配置");
        }
        return activeStorageService;
    }

    /**
     * 获取存储类型
     */
    public String getStorageType() {
        return configHelper.getStorageType();
    }

    /**
     * 获取存储桶名称
     */
    public String getBucketName() {
        return configHelper.getBucketName();
    }
}
