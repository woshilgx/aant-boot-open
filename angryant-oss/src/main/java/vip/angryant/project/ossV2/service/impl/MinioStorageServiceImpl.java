package vip.angryant.project.ossV2.service.impl;

import io.minio.*;
import io.minio.http.Method;
import io.minio.messages.DeleteError;
import io.minio.messages.DeleteObject;
import io.minio.messages.Item;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import vip.angryant.project.ossV2.config.OssV2ConfigHelper;
import vip.angryant.project.ossV2.config.OssV2MinioConfig;
import vip.angryant.project.ossV2.service.IOssV2StorageService;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * MinIO对象存储服务实现（S3兼容）
 * 配置：
 * 数据库配置 oss_v2_base.storage.type=minio
 *
 * @author lgx
 * @date 2025-01-25
 */
@Slf4j
@Service
public class MinioStorageServiceImpl implements IOssV2StorageService {

    @Autowired
    private OssV2ConfigHelper configHelper;

    private MinioClient minioClient;

    /**
     * 初始化MinIO客户端
     */
    @javax.annotation.PostConstruct
    public void init() {
        // ✅ 检查数据库配置是否为 minio
        String storageType = configHelper.getStorageType();

        if (!"minio".equalsIgnoreCase(storageType)) {
            log.info("⏭️  当前数据库配置为 '{}', 跳过 MinIO 存储服务初始化", storageType);
            return;  // 不初始化，直接返回
        }

        // 只有配置为 minio 时才初始化
        try {
            OssV2MinioConfig minioConfig = configHelper.getMinioConfig();
            String bucketName = configHelper.getBucketName();

            minioClient = MinioClient.builder()
                .endpoint(minioConfig.getEndpoint())
                .credentials(minioConfig.getAccessKey(), minioConfig.getSecretKey())
                .build();

            // 检查并创建存储桶
            boolean exists = minioClient.bucketExists(
                BucketExistsArgs.builder()
                    .bucket(bucketName)
                    .build()
            );

            if (!exists) {
                minioClient.makeBucket(
                    MakeBucketArgs.builder()
                        .bucket(bucketName)
                        .region("us-east-1")
                        .build()
                );
                log.info("MinIO 存储桶创建成功: {}", bucketName);
            }

            log.info("✅ MinIO 存储服务初始化成功: {}", minioConfig.getEndpoint());

        } catch (Exception e) {
            log.error("❌ MinIO 存储服务初始化失败", e);
            throw new RuntimeException("MinIO 存储服务初始化失败", e);
        }
    }

    @Override
    public String putObject(String bucketName, String objectKey,
                           InputStream inputStream, String contentType, long objectSize) {
        try {
            minioClient.putObject(
                PutObjectArgs.builder()
                    .bucket(bucketName)
                    .object(objectKey)
                    .stream(inputStream, objectSize, -1)
                    .contentType(contentType)
                    .build()
            );

            // 获取对象信息（包含ETag）
            StatObjectResponse stat = minioClient.statObject(
                StatObjectArgs.builder()
                    .bucket(bucketName)
                    .object(objectKey)
                    .build()
            );

            log.info("MinIO 文件上传成功: bucket={}, object={}", bucketName, objectKey);
            return stat.etag();

        } catch (Exception e) {
            log.error("MinIO 文件上传失败: {}/{}", bucketName, objectKey, e);
            throw new RuntimeException("文件上传失败", e);
        }
    }

    @Override
    public InputStream getObject(String bucketName, String objectKey) {
        try {
            return minioClient.getObject(
                GetObjectArgs.builder()
                    .bucket(bucketName)
                    .object(objectKey)
                    .build()
            );

        } catch (Exception e) {
            log.error("MinIO 获取文件失败: {}/{}", bucketName, objectKey, e);
            throw new RuntimeException("获取文件失败", e);
        }
    }

    @Override
    public byte[] getObjectBytes(String bucketName, String objectKey) {
        try (InputStream inputStream = minioClient.getObject(
                GetObjectArgs.builder()
                    .bucket(bucketName)
                    .object(objectKey)
                    .build())) {
            return org.apache.commons.io.IOUtils.toByteArray(inputStream);

        } catch (Exception e) {
            log.error("MinIO 获取文件失败: {}/{}", bucketName, objectKey, e);
            throw new RuntimeException("获取文件失败", e);
        }
    }

    @Override
    public void deleteObject(String bucketName, String objectKey) {
        try {
            minioClient.removeObject(
                RemoveObjectArgs.builder()
                    .bucket(bucketName)
                    .object(objectKey)
                    .build()
            );

            log.info("MinIO 文件删除成功: {}/{}", bucketName, objectKey);

        } catch (Exception e) {
            log.error("MinIO 文件删除失败: {}/{}", bucketName, objectKey, e);
            throw new RuntimeException("文件删除失败", e);
        }
    }

    @Override
    public void deleteObjects(String bucketName, List<String> objectKeys) {
        try {
            List<DeleteObject> objects = new ArrayList<>();
            for (String key : objectKeys) {
                objects.add(new DeleteObject(key));
            }

            Iterable<Result<DeleteError>> results = minioClient.removeObjects(
                RemoveObjectsArgs.builder()
                    .bucket(bucketName)
                    .objects(objects)
                    .build()
            );

            // 检查删除结果
            for (Result<DeleteError> result : results) {
                DeleteError error = result.get();
                if (error != null) {
                    log.error("MinIO 批量删除失败: object={}, error={}",
                        error.objectName(), error.message());
                }
            }

            log.info("MinIO 批量删除完成: bucket={}, count={}", bucketName, objectKeys.size());

        } catch (Exception e) {
            log.error("MinIO 批量删除失败: bucket={}", bucketName, e);
            throw new RuntimeException("批量删除失败", e);
        }
    }

    @Override
    public boolean doesObjectExist(String bucketName, String objectKey) {
        try {
            minioClient.statObject(
                StatObjectArgs.builder()
                    .bucket(bucketName)
                    .object(objectKey)
                    .build()
            );
            return true;

        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public void copyObject(String bucketName, String sourceKey, String destKey) {
        try {
            minioClient.copyObject(
                CopyObjectArgs.builder()
                    .bucket(bucketName)
                    .object(destKey)
                    .source(CopySource.builder()
                        .bucket(bucketName)
                        .object(sourceKey)
                        .build())
                    .build()
            );

            log.info("MinIO 文件复制成功: {} -> {}", sourceKey, destKey);

        } catch (Exception e) {
            log.error("MinIO 文件复制失败: {}/{} -> {}", bucketName, sourceKey, destKey, e);
            throw new RuntimeException("文件复制失败", e);
        }
    }

    @Override
    public String generatePresignedUrl(String bucketName, String objectKey, int expireSeconds) {
        try {
            return minioClient.getPresignedObjectUrl(
                GetPresignedObjectUrlArgs.builder()
                    .method(Method.GET)
                    .bucket(bucketName)
                    .object(objectKey)
                    .expiry(expireSeconds, TimeUnit.SECONDS)
                    .build()
            );

        } catch (Exception e) {
            log.error("MinIO 生成预签名URL失败: {}/{}", bucketName, objectKey, e);
            throw new RuntimeException("生成预签名URL失败", e);
        }
    }

    @Override
    public String getPublicUrl(String bucketName, String objectKey) {
        // MinIO 的公开URL格式
        OssV2MinioConfig minioConfig = configHelper.getMinioConfig();
        return minioConfig.getEndpoint() + "/" + bucketName + "/" + objectKey;
    }

    @Override
    public StorageObjectMetadata getObjectMetadata(String bucketName, String objectKey) {
        try {
            StatObjectResponse stat = minioClient.statObject(
                StatObjectArgs.builder()
                    .bucket(bucketName)
                    .object(objectKey)
                    .build()
            );

            StorageObjectMetadata metadata = new StorageObjectMetadata();
            metadata.setContentType(stat.contentType());
            metadata.setContentLength(stat.size());
            metadata.setLastModified(Date.from(stat.lastModified().toInstant()));
            metadata.setETag(stat.etag());
            // userMetadata 暂不处理

            return metadata;

        } catch (Exception e) {
            log.error("MinIO 获取对象元数据失败: {}/{}", bucketName, objectKey, e);
            throw new RuntimeException("获取对象元数据失败", e);
        }
    }

    @Override
    public List<StorageObject> listObjects(String bucketName, String prefix, int maxKeys) {
        try {
            List<StorageObject> objects = new ArrayList<>();

            Iterable<Result<Item>> results = minioClient.listObjects(
                ListObjectsArgs.builder()
                    .bucket(bucketName)
                    .prefix(prefix)
                    .maxKeys(maxKeys)
                    .recursive(true)
                    .build()
            );

            for (Result<Item> result : results) {
                Item item = result.get();
                StorageObject obj = new StorageObject();
                obj.setKey(item.objectName());
                obj.setETag(item.etag());
                obj.setSize(item.size());
                obj.setLastModified(Date.from(item.lastModified().toInstant()));
                obj.setContentType(null); // MinIO不直接返回contentType
                objects.add(obj);
            }

            return objects;

        } catch (Exception e) {
            log.error("MinIO 列出对象失败: {}/{}", bucketName, prefix, e);
            throw new RuntimeException("列出对象失败", e);
        }
    }

    // ========== 分片上传 ==========

    @Override
    public String initiateMultipartUpload(String bucketName, String objectKey, String contentType) {
        throw new UnsupportedOperationException("MinIO分片上传暂未实现，请使用普通上传接口");
    }

    @Override
    public String uploadPart(String bucketName, String objectKey, String uploadId,
                            int partNumber, InputStream inputStream) {
        throw new UnsupportedOperationException("MinIO分片上传暂未实现，请使用普通上传接口");
    }

    @Override
    public void completeMultipartUpload(String bucketName, String objectKey, String uploadId,
                                       List<String> partETags) {
        throw new UnsupportedOperationException("MinIO分片上传暂未实现，请使用普通上传接口");
    }

    @Override
    public void abortMultipartUpload(String bucketName, String objectKey, String uploadId) {
        throw new UnsupportedOperationException("MinIO分片上传暂未实现，请使用普通上传接口");
    }
}
