package vip.angryant.project.ossV2.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import vip.angryant.project.ossV2.config.OssV2ConfigHelper;
import vip.angryant.project.ossV2.config.OssV2LocalConfig;
import vip.angryant.project.ossV2.service.IOssV2StorageService;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 本地文件系统存储服务实现
 *
 * 特点：
 * - 无外部依赖，开箱即用
 * - 适合开发环境和小型项目
 * - 便于调试和问题排查
 *
 * 配置：
 * 数据库配置 oss_v2_base.storage.type=local
 *
 * @author lgx
 * @date 2025-01-25
 */
@Slf4j
@Service
public class LocalStorageServiceImpl implements IOssV2StorageService {

    @Autowired
    private OssV2ConfigHelper configHelper;

    /** 是否初始化成功 */
    private volatile boolean initialized = false;

    /**
     * 初始化：创建基础目录
     */
    @javax.annotation.PostConstruct
    public void init() {
        try {
            // ✅ 检查数据库配置是否为 local
            String storageType = configHelper.getStorageType();

            if (!"local".equalsIgnoreCase(storageType)) {
                log.info("⏭️  当前数据库配置为 '{}', 跳过本地存储服务初始化", storageType);
                return;  // 不初始化，直接返回
            }

            // 只有配置为 local 时才初始化
            OssV2LocalConfig localConfig = configHelper.getLocalConfig();

            // ========== 配置验证 ==========
            if (localConfig == null) {
                log.warn("⚠️ 本地存储配置为空，请通过管理后台配置 oss_v2_local，本地存储服务暂不可用");
                return;
            }

            if (localConfig.getBasePath() == null || localConfig.getBasePath().trim().isEmpty()) {
                log.warn("⚠️ 本地存储基础路径为空，请通过管理后台配置 oss_v2_local.base.path，本地存储服务暂不可用");
                return;
            }

            // 验证路径是否有效
            String basePath = localConfig.getBasePath();
            if (basePath.contains("..") || basePath.contains("//")) {
                log.warn("⚠️ 本地存储基础路径格式错误: {}，请通过管理后台修正配置，本地存储服务暂不可用", basePath);
                return;
            }
            // ========== 配置验证结束 ==========

            Path baseDir = Paths.get(basePath);
            if (!Files.exists(baseDir)) {
                Files.createDirectories(baseDir);
            }

            initialized = true;
            log.info("✅ 本地文件系统存储服务初始化成功: {}", basePath);
        } catch (IOException e) {
            log.warn("⚠️ 本地文件系统存储服务初始化失败: {}，请通过管理后台检查存储路径配置，本地存储服务暂不可用", e.getMessage());
        }
    }

    /**
     * 检查是否已初始化，未初始化时抛出业务异常（不影响启动）
     */
    private void checkInitialized() {
        if (!initialized) {
            throw new RuntimeException("本地存储服务未初始化，请通过管理后台检查 oss_v2_local 配置");
        }
    }

    @Override
    public String putObject(String bucketName, String objectKey,
                           InputStream inputStream, String contentType, long objectSize) {
        checkInitialized();
        // ✅ 使用 try-with-resources 自动关闭 InputStream（Java 8 兼容语法）
        // 修复 MultipartFile 临时文件无法删除的问题
        try (InputStream is = inputStream) {
            // 构建文件路径
            String filePath = buildFilePath(bucketName, objectKey);
            Path targetPath = Paths.get(filePath);

            // 确保父目录存在
            Files.createDirectories(targetPath.getParent());

            // 写入文件
            Files.copy(is, targetPath, StandardCopyOption.REPLACE_EXISTING);

            // 计算MD5作为ETag（简化实现）
            String etag = UUID.randomUUID().toString().replace("-", "");

            log.info("文件上传成功: {}", filePath);
            return etag;

        } catch (IOException e) {
            log.error("文件上传失败: {}/{}", bucketName, objectKey, e);
            throw new RuntimeException("文件上传失败", e);
        }
    }

    @Override
    public InputStream getObject(String bucketName, String objectKey) {
        checkInitialized();
        try {
            String filePath = buildFilePath(bucketName, objectKey);
            Path path = Paths.get(filePath);

            if (!Files.exists(path)) {
                throw new RuntimeException("文件不存在: " + filePath);
            }

            return Files.newInputStream(path);

        } catch (IOException e) {
            log.error("获取文件失败: {}/{}", bucketName, objectKey, e);
            throw new RuntimeException("获取文件失败", e);
        }
    }

    @Override
    public byte[] getObjectBytes(String bucketName, String objectKey) {
        checkInitialized();
        try {
            String filePath = buildFilePath(bucketName, objectKey);
            Path path = Paths.get(filePath);

            if (!Files.exists(path)) {
                throw new RuntimeException("文件不存在: " + filePath);
            }

            return Files.readAllBytes(path);

        } catch (IOException e) {
            log.error("获取文件失败: {}/{}", bucketName, objectKey, e);
            throw new RuntimeException("获取文件失败", e);
        }
    }

    @Override
    public void deleteObject(String bucketName, String objectKey) {
        checkInitialized();
        try {
            String filePath = buildFilePath(bucketName, objectKey);
            Path path = Paths.get(filePath);

            if (Files.exists(path)) {
                Files.delete(path);
                log.info("文件删除成功: {}", filePath);
            }

        } catch (IOException e) {
            log.error("文件删除失败: {}/{}", bucketName, objectKey, e);
            throw new RuntimeException("文件删除失败", e);
        }
    }

    @Override
    public void deleteObjects(String bucketName, List<String> objectKeys) {
        for (String objectKey : objectKeys) {
            deleteObject(bucketName, objectKey);
        }
    }

    @Override
    public boolean doesObjectExist(String bucketName, String objectKey) {
        checkInitialized();
        String filePath = buildFilePath(bucketName, objectKey);
        return Files.exists(Paths.get(filePath));
    }

    @Override
    public void copyObject(String bucketName, String sourceKey, String destKey) {
        checkInitialized();
        try {
            String sourcePath = buildFilePath(bucketName, sourceKey);
            String destPath = buildFilePath(bucketName, destKey);

            Path source = Paths.get(sourcePath);
            Path dest = Paths.get(destPath);

            // 确保目标目录存在
            Files.createDirectories(dest.getParent());

            // 复制文件
            Files.copy(source, dest, StandardCopyOption.REPLACE_EXISTING);

            log.info("文件复制成功: {} -> {}", sourcePath, destPath);

        } catch (IOException e) {
            log.error("文件复制失败: {}/{} -> {}", bucketName, sourceKey, destKey, e);
            throw new RuntimeException("文件复制失败", e);
        }
    }

    @Override
    public String generatePresignedUrl(String bucketName, String objectKey, int expireSeconds) {
        checkInitialized();
        // 本地存储不支持预签名URL
        // 返回统一的访问接口，由业务层进行token验证
        // 注意：不添加 /access/ 前缀，直接使用公开访问路径，通过 token 参数区分私有文件
        OssV2LocalConfig localConfig = configHelper.getLocalConfig();
        return localConfig.getPublicUrlPrefix() + "/" + bucketName + "/" + objectKey;
    }

    @Override
    public String getPublicUrl(String bucketName, String objectKey) {
        checkInitialized();
        // 公开文件直接访问（保持objectKey的路径结构）
        OssV2LocalConfig localConfig = configHelper.getLocalConfig();
        return localConfig.getPublicUrlPrefix() + "/" + bucketName + "/" + objectKey;
    }

    @Override
    public StorageObjectMetadata getObjectMetadata(String bucketName, String objectKey) {
        checkInitialized();
        try {
            String filePath = buildFilePath(bucketName, objectKey);
            Path path = Paths.get(filePath);

            if (!Files.exists(path)) {
                throw new RuntimeException("文件不存在: " + filePath);
            }

            StorageObjectMetadata metadata = new StorageObjectMetadata();
            metadata.setContentLength(Files.size(path));
            metadata.setLastModified(Date.from(Files.getLastModifiedTime(path).toInstant()));

            // 根据文件扩展名猜测contentType
            String extension = getFileExtension(objectKey);
            metadata.setContentType(guessContentType(extension));

            return metadata;

        } catch (IOException e) {
            log.error("获取文件元数据失败: {}/{}", bucketName, objectKey, e);
            throw new RuntimeException("获取文件元数据失败", e);
        }
    }

    @Override
    public List<StorageObject> listObjects(String bucketName, String prefix, int maxKeys) {
        checkInitialized();
        try {
            OssV2LocalConfig localConfig = configHelper.getLocalConfig();
            String bucketPath = localConfig.getBasePath() + File.separator + bucketName;
            Path bucketDir = Paths.get(bucketPath);

            if (!Files.exists(bucketDir)) {
                return Collections.emptyList();
            }

            List<StorageObject> objects = new ArrayList<>();

            // 遍历目录
            try (Stream<Path> paths = Files.walk(bucketDir, maxKeys)) {
                paths.filter(Files::isRegularFile)
                     .filter(path -> prefix == null || path.toString().contains(prefix))
                     .limit(maxKeys)
                     .forEach(path -> {
                         StorageObject obj = new StorageObject();
                         obj.setKey(bucketDir.relativize(path).toString().replace(File.separatorChar, '/'));
                         obj.setSize(path.toFile().length());
                         try {
                             obj.setLastModified(Date.from(Files.getLastModifiedTime(path).toInstant()));
                         } catch (IOException e) {
                             // ignore
                         }
                         objects.add(obj);
                     });
            }

            return objects;

        } catch (IOException e) {
            log.error("列出对象失败: {}/{}", bucketName, prefix, e);
            throw new RuntimeException("列出对象失败", e);
        }
    }

    // ========== 分片上传 ==========

    @Override
    public String initiateMultipartUpload(String bucketName, String objectKey, String contentType) {
        // 简化实现：直接使用objectKey作为uploadId
        return objectKey;
    }

    @Override
    public String uploadPart(String bucketName, String objectKey, String uploadId,
                            int partNumber, InputStream inputStream) {
        // 简化实现：不支持分片上传，建议使用MinIO
        throw new UnsupportedOperationException("本地存储不支持分片上传，请使用MinIO或云存储");
    }

    @Override
    public void completeMultipartUpload(String bucketName, String objectKey, String uploadId,
                                       List<String> partETags) {
        throw new UnsupportedOperationException("本地存储不支持分片上传，请使用MinIO或云存储");
    }

    @Override
    public void abortMultipartUpload(String bucketName, String objectKey, String uploadId) {
        throw new UnsupportedOperationException("本地存储不支持分片上传，请使用MinIO或云存储");
    }

    // ========== 辅助方法 ==========

    /**
     * 构建文件路径
     */
    private String buildFilePath(String bucketName, String objectKey) {
        // 将对象键中的 / 替换为系统文件分隔符
        String normalizedKey = objectKey.replace("/", File.separator);
        OssV2LocalConfig localConfig = configHelper.getLocalConfig();
        return localConfig.getBasePath() + File.separator + bucketName + File.separator + normalizedKey;
    }

    /**
     * 获取文件扩展名
     */
    private String getFileExtension(String fileName) {
        int lastDot = fileName.lastIndexOf('.');
        return lastDot > 0 ? fileName.substring(lastDot + 1) : "";
    }

    /**
     * 猜测ContentType
     */
    private String guessContentType(String extension) {
        Map<String, String> mimeTypes = new HashMap<>();
        mimeTypes.put("jpg", "image/jpeg");
        mimeTypes.put("jpeg", "image/jpeg");
        mimeTypes.put("png", "image/png");
        mimeTypes.put("gif", "image/gif");
        mimeTypes.put("webp", "image/webp");
        mimeTypes.put("bmp", "image/bmp");
        mimeTypes.put("svg", "image/svg+xml");
        mimeTypes.put("pdf", "application/pdf");
        mimeTypes.put("doc", "application/msword");
        mimeTypes.put("docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document");
        mimeTypes.put("xls", "application/vnd.ms-excel");
        mimeTypes.put("xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        mimeTypes.put("ppt", "application/vnd.ms-powerpoint");
        mimeTypes.put("pptx", "application/vnd.openxmlformats-officedocument.presentationml.presentation");
        mimeTypes.put("txt", "text/plain");
        mimeTypes.put("html", "text/html");
        mimeTypes.put("xml", "text/xml");
        mimeTypes.put("json", "application/json");
        mimeTypes.put("zip", "application/zip");
        mimeTypes.put("rar", "application/x-rar-compressed");
        mimeTypes.put("7z", "application/x-7z-compressed");
        mimeTypes.put("tar", "application/x-tar");
        mimeTypes.put("gz", "application/gzip");
        mimeTypes.put("mp3", "audio/mpeg");
        mimeTypes.put("mp4", "video/mp4");
        mimeTypes.put("avi", "video/x-msvideo");
        mimeTypes.put("mov", "video/quicktime");
        mimeTypes.put("wmv", "video/x-ms-wmv");

        return mimeTypes.getOrDefault(extension.toLowerCase(), "application/octet-stream");
    }
}
