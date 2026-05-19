package vip.angryant.project.ossV2.service;

import java.io.InputStream;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 统一对象存储服务接口
 *
 * 设计原则：
 * 1. 遵循 Amazon S3 API 语义
 * 2. 支持多种存储后端无缝切换
 * 3. 统一的异常处理
 *
 * @author lgx
 * @date 2025-01-25
 */
public interface IOssV2StorageService {

    // ========== 基础操作 ==========

    /**
     * 上传对象（对应 S3 PutObject API）
     *
     * @param bucketName 存储桶名称
     * @param objectKey 对象键（文件路径）
     * @param inputStream 文件流
     * @param contentType MIME类型
     * @param objectSize 文件大小
     * @return ETag（MD5哈希值）
     */
    String putObject(String bucketName, String objectKey,
                     InputStream inputStream, String contentType, long objectSize);

    /**
     * 获取对象（对应 S3 GetObject API）
     *
     * @param bucketName 存储桶名称
     * @param objectKey 对象键
     * @return 文件输入流
     */
    InputStream getObject(String bucketName, String objectKey);

    /**
     * 获取对象字节数组
     *
     * @param bucketName 存储桶名称
     * @param objectKey 对象键
     * @return 文件字节数组
     */
    byte[] getObjectBytes(String bucketName, String objectKey);

    /**
     * 删除对象（对应 S3 DeleteObject API）
     *
     * @param bucketName 存储桶名称
     * @param objectKey 对象键
     */
    void deleteObject(String bucketName, String objectKey);

    /**
     * 批量删除对象
     *
     * @param bucketName 存储桶名称
     * @param objectKeys 对象键列表
     */
    void deleteObjects(String bucketName, List<String> objectKeys);

    /**
     * 检查对象是否存在（对应 S3 HeadObject API）
     *
     * @param bucketName 存储桶名称
     * @param objectKey 对象键
     * @return 是否存在
     */
    boolean doesObjectExist(String bucketName, String objectKey);

    /**
     * 复制对象（对应 S3 CopyObject API）
     *
     * @param bucketName 存储桶名称
     * @param sourceKey 源对象键
     * @param destKey 目标对象键
     */
    void copyObject(String bucketName, String sourceKey, String destKey);

    // ========== URL生成 ==========

    /**
     * 生成预签名URL（对应 S3 GeneratePresignedUrl API）
     * 用于私有文件的临时访问，自动过期
     *
     * @param bucketName 存储桶名称
     * @param objectKey 对象键
     * @param expireSeconds 过期时间（秒）
     * @return 预签名URL
     */
    String generatePresignedUrl(String bucketName, String objectKey, int expireSeconds);

    /**
     * 获取公开访问URL
     * 用于公开文件的永久访问
     *
     * @param bucketName 存储桶名称
     * @param objectKey 对象键
     * @return 公开URL
     */
    String getPublicUrl(String bucketName, String objectKey);

    // ========== 元数据和列表 ==========

    /**
     * 获取对象元数据（对应 S3 HeadObject API）
     *
     * @param bucketName 存储桶名称
     * @param objectKey 对象键
     * @return 对象元数据
     */
    StorageObjectMetadata getObjectMetadata(String bucketName, String objectKey);

    /**
     * 列出对象（对应 S3 ListObjectsV2 API）
     *
     * @param bucketName 存储桶名称
     * @param prefix 前缀（用于过滤）
     * @param maxKeys 最大数量
     * @return 对象列表
     */
    List<StorageObject> listObjects(String bucketName, String prefix, int maxKeys);

    // ========== 分片上传（大文件支持） ==========

    /**
     * 初始化分片上传（对应 S3 CreateMultipartUpload API）
     *
     * @param bucketName 存储桶名称
     * @param objectKey 对象键
     * @param contentType MIME类型
     * @return 上传ID
     */
    String initiateMultipartUpload(String bucketName, String objectKey, String contentType);

    /**
     * 上传分片（对应 S3 UploadPart API）
     *
     * @param bucketName 存储桶名称
     * @param objectKey 对象键
     * @param uploadId 上传ID
     * @param partNumber 分片编号（从1开始）
     * @param inputStream 分片数据流
     * @return 分片ETag
     */
    String uploadPart(String bucketName, String objectKey, String uploadId,
                     int partNumber, InputStream inputStream);

    /**
     * 完成分片上传（对应 S3 CompleteMultipartUpload API）
     *
     * @param bucketName 存储桶名称
     * @param objectKey 对象键
     * @param uploadId 上传ID
     * @param partETags 分片ETag列表
     */
    void completeMultipartUpload(String bucketName, String objectKey, String uploadId,
                                List<String> partETags);

    /**
     * 取消分片上传（对应 S3 AbortMultipartUpload API）
     *
     * @param bucketName 存储桶名称
     * @param objectKey 对象键
     * @param uploadId 上传ID
     */
    void abortMultipartUpload(String bucketName, String objectKey, String uploadId);

    // ========== 内部类 ==========

    /**
     * 存储对象信息
     */
    static class StorageObject {
        private String key;              // 对象键
        private String eTag;             // ETag
        private Long size;               // 大小
        private Date lastModified;       // 最后修改时间
        private String contentType;      // 内容类型

        public String getKey() {
            return key;
        }

        public void setKey(String key) {
            this.key = key;
        }

        public String getETag() {
            return eTag;
        }

        public void setETag(String eTag) {
            this.eTag = eTag;
        }

        public Long getSize() {
            return size;
        }

        public void setSize(Long size) {
            this.size = size;
        }

        public Date getLastModified() {
            return lastModified;
        }

        public void setLastModified(Date lastModified) {
            this.lastModified = lastModified;
        }

        public String getContentType() {
            return contentType;
        }

        public void setContentType(String contentType) {
            this.contentType = contentType;
        }
    }

    /**
     * 存储对象元数据
     */
    static class StorageObjectMetadata {
        private String contentType;      // MIME类型
        private Long contentLength;      // 内容长度
        private Date lastModified;       // 最后修改时间
        private String eTag;             // ETag
        private Map<String, String> userMetadata;  // 用户自定义元数据

        public String getContentType() {
            return contentType;
        }

        public void setContentType(String contentType) {
            this.contentType = contentType;
        }

        public Long getContentLength() {
            return contentLength;
        }

        public void setContentLength(Long contentLength) {
            this.contentLength = contentLength;
        }

        public Date getLastModified() {
            return lastModified;
        }

        public void setLastModified(Date lastModified) {
            this.lastModified = lastModified;
        }

        public String getETag() {
            return eTag;
        }

        public void setETag(String eTag) {
            this.eTag = eTag;
        }

        public Map<String, String> getUserMetadata() {
            return userMetadata;
        }

        public void setUserMetadata(Map<String, String> userMetadata) {
            this.userMetadata = userMetadata;
        }
    }
}
