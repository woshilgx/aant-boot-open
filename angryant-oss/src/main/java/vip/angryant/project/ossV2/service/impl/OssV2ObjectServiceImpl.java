package vip.angryant.project.ossV2.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import vip.angryant.common.exception.CustomException;
import vip.angryant.common.utils.IdUtils;
import vip.angryant.common.utils.SecurityUtils;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.framework.redis.RedisCache;
import vip.angryant.project.ossV2.config.OssV2ConfigHelper;
import vip.angryant.project.ossV2.config.OssV2StorageServiceFactory;
import vip.angryant.project.ossV2.constants.OssV2Constants;
import vip.angryant.project.ossV2.entity.OssV2Folder;
import vip.angryant.project.ossV2.entity.OssV2Object;
import vip.angryant.project.ossV2.enums.AccessLevel;
import vip.angryant.project.ossV2.enums.FolderType;
import vip.angryant.project.ossV2.enums.RefType;
import vip.angryant.project.ossV2.mapper.OssV2FolderMapper;
import vip.angryant.project.ossV2.mapper.OssV2ObjectMapper;
import vip.angryant.project.ossV2.service.IOssV2AccessControlService;
import vip.angryant.project.ossV2.service.IOssV2ObjectReferenceService;
import vip.angryant.project.ossV2.service.IOssV2ObjectService;
import vip.angryant.project.ossV2.service.IOssV2StorageService;
import vip.angryant.project.ossV2.vo.OssV2ObjectVO;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Objects;
import java.util.Optional;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 文件对象服务实现
 *
 * @author lgx
 * @date 2025-01-25
 */
@Slf4j
@Service
public class OssV2ObjectServiceImpl extends ServiceImpl<OssV2ObjectMapper, OssV2Object>
        implements IOssV2ObjectService {

    @Autowired
    private OssV2StorageServiceFactory storageServiceFactory;

    @Autowired
    private IOssV2ObjectReferenceService referenceService;

    @Autowired
    private IOssV2AccessControlService accessControlService;

    @Autowired
    private OssV2FolderMapper folderMapper;

    @Autowired
    private RedisCache redisCache;

    @Autowired
    private OssV2ConfigHelper configHelper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OssV2Object uploadToDefaultFolder(MultipartFile file, String userId, String accessLevel) {
        try {
            // 1. 获取或创建默认文件夹
            OssV2Folder defaultFolder = getDefaultFolder(userId);
            if (defaultFolder == null) {
                defaultFolder = createDefaultFolder(userId);
            }

            // 2. 上传文件
            return uploadToFolder(file, defaultFolder.getId(), userId, accessLevel);

        } catch (Exception e) {
            log.error("上传文件到默认文件夹失败: userId={}, fileName={}", userId, file.getOriginalFilename(), e);
            throw new CustomException("上传文件失败");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OssV2Object uploadToFolder(MultipartFile file, String folderId, String userId, String accessLevel) {
        try {
            // 1. 验证文件
            if (file == null || file.isEmpty()) {
                throw new CustomException("请选择要上传的文件");
            }

            // 2. 生成唯一文件名（处理同名文件）
            String uniqueFileName = generateUniqueFileName(userId, folderId, file.getOriginalFilename());

            // 3. 生成对象键（S3路径）
            String objectKey = generateObjectKey(userId, uniqueFileName);

            // 4. 调用存储服务上传
            String etag = storageServiceFactory.getActiveStorageService().putObject(
                    storageServiceFactory.getBucketName(),
                    objectKey,
                    file.getInputStream(),
                    file.getContentType(),
                    file.getSize()
            );

            // 5. 保存文件记录到数据库
            OssV2Object ossObject = new OssV2Object();
            ossObject.setId(IdUtils.fastUUID());
            ossObject.setObjectKey(objectKey);
            ossObject.setFileName(uniqueFileName);
            ossObject.setFileType(getFileExtension(file.getOriginalFilename()));
            ossObject.setFileSize(file.getSize());
            ossObject.setContentType(file.getContentType());
            ossObject.setEtag(etag);
            ossObject.setBucketName(storageServiceFactory.getBucketName());
            ossObject.setStoreType(configHelper.getStorageType());
            ossObject.setAccessLevel(accessLevel);
            ossObject.setFolderId(folderId);
            ossObject.setUserId(userId);
            ossObject.setRefCount(0);
            ossObject.setOwnerCanDelete(1);
            ossObject.setCreateTime(new Date());

            this.save(ossObject);

            log.info("文件上传成功: userId={}, fileName={}, objectId={}", userId, file.getOriginalFilename(), ossObject.getId());
            return ossObject;

        } catch (Exception e) {
            log.error("上传文件失败: userId={}, fileName={}", userId, file.getOriginalFilename(), e);
            throw new CustomException("上传文件失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OssV2Object uploadWithReference(MultipartFile file, String bizTable, String bizId, String bizField,String accessLevel) {
        try {

            if(StringUtils.isBlank(accessLevel)){
                accessLevel = AccessLevel.PRIVATE.getCode();
            }
            // 1. 先上传文件
            String userId = SecurityUtils.getUserId();
            OssV2Object ossObject = uploadToDefaultFolder(file, userId, accessLevel);

            // 2. 如果提供了bizId，建立引用关系
            if (StringUtils.isNotBlank(bizId)) {
                referenceService.createReference(
                        ossObject.getId(),
                        bizTable,
                        bizId,
                        bizField,
                        RefType.FORMAL.getCode()
                );
            }

            return ossObject;

        } catch (Exception e) {
            log.error("上传文件并建立引用失败: bizTable={}, bizId={}", bizTable, bizId, e);
            throw new CustomException("上传文件失败");
        }
    }

    @Override
    public String getAccessUrl(String objectId) {
        try {
            OssV2Object ossObject = this.getById(objectId);
            if (ossObject == null) {
                log.error("文件不存在: objectId={}", objectId);
                throw new CustomException("文件不存在");
            }

            log.info("获取访问URL: objectId={}, accessLevel={}, objectKey={}",
                    objectId, ossObject.getAccessLevel(), ossObject.getObjectKey());

            // 公开文件：返回公开URL
            if (AccessLevel.PUBLIC.getCode().equals(ossObject.getAccessLevel())) {
                String url = storageServiceFactory.getActiveStorageService().getPublicUrl(storageServiceFactory.getBucketName(), ossObject.getObjectKey());
                log.info("公开文件URL: {}", url);
                return url;
            }

            // 私有文件：生成临时token
            // ✅ 使用配置的 Token 过期时间
            Integer tokenExpireMinutes = configHelper.getTokenExpireMinutes();
            String token = accessControlService.generateAccessToken(objectId, "PREVIEW", tokenExpireMinutes);
            String url = storageServiceFactory.getActiveStorageService().generatePresignedUrl(storageServiceFactory.getBucketName(), ossObject.getObjectKey(), tokenExpireMinutes * 60) + "?token=" + token;
            log.info("私有文件URL: {}", url);
            return url;

        } catch (CustomException e) {
            log.error("获取访问URL失败: objectId={}, message={}", objectId, e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("获取访问URL失败: objectId={}", objectId, e);
            throw new CustomException("获取访问URL失败: " + e.getMessage());
        }
    }

    @Override
    public void downloadFile(String objectId, String token, HttpServletResponse response) {
        InputStream inputStream = null;
        OutputStream os = null;
        try {
            // 1. 查询文件记录
            OssV2Object ossObject = this.getById(objectId);
            if (ossObject == null) {
                sendErrorResponse(response, 404, "文件不存在");
                return;
            }

            // 2. 检查用户权限
            String userId = SecurityUtils.getUserId();
            // ✅ 修复NPE：使用 Objects.equals 进行安全比较
            boolean isOwner = Objects.equals(userId, ossObject.getUserId());
            boolean isAdmin = SecurityUtils.isAdmin(userId);
            boolean isPrivate = AccessLevel.PRIVATE.getCode().equals(ossObject.getAccessLevel());

            // 3. 权限验证逻辑
            if (isPrivate) {
                // 私有文件：超级管理员和文件所有者可以直接下载
                if (isOwner || isAdmin) {
                    // 直接允许下载，不需要token
                    log.info("授权下载（所有者/管理员）: objectId={}, userId={}, isAdmin={}", objectId, userId, isAdmin);
                } else {
                    // 非所有者/管理员：必须提供有效token
                    if (!accessControlService.checkAccessPermission(objectId, token, userId)) {
                        sendErrorResponse(response, 403, "无权访问或令牌已过期");
                        return;
                    }
                    // token 使用后删除（一次性token）
                    if (StringUtils.isNotBlank(token)) {
                        accessControlService.deleteAccessToken(token);
                    }
                    log.info("授权下载（token验证）: objectId={}, userId={}", objectId, userId);
                }
            } else {
                // 公开文件：所有人都可以下载
                log.info("授权下载（公开文件）: objectId={}, userId={}", objectId, userId);
            }

            // 4. 从存储服务获取文件流（流式传输，支持大文件）
            inputStream = storageServiceFactory.getActiveStorageService().getObject(storageServiceFactory.getBucketName(), ossObject.getObjectKey());

            // 5. 设置响应头（仅在确认成功后设置）
            response.setContentType(ossObject.getContentType());
            response.setHeader("Content-Disposition",
                    "attachment; filename=\"" + URLEncoder.encode(ossObject.getFileName(), "UTF-8") + "\"");
            response.setContentLengthLong(ossObject.getFileSize());

            // 6. 流式传输文件
            os = response.getOutputStream();
            byte[] buffer = new byte[8192]; // 8KB buffer
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                os.write(buffer, 0, bytesRead);
            }
            os.flush();

            log.info("文件下载成功: objectId={}, fileName={}, userId={}", objectId, ossObject.getFileName(), userId);

        } catch (Exception e) {
            log.error("文件下载失败: objectId={}", objectId, e);
            // 如果响应未提交，可以设置错误状态
            if (!response.isCommitted()) {
                sendErrorResponse(response, 500, "文件下载失败");
            }
        } finally {
            // 确保流被关闭
            try {
                if (inputStream != null) {
                    inputStream.close();
                }
            } catch (Exception e) {
                log.error("关闭输入流失败", e);
            }
            try {
                if (os != null) {
                    os.close();
                }
            } catch (Exception e) {
                log.error("关闭输出流失败", e);
            }
        }
    }

    /**
     * 发送错误响应
     *
     * @param response HTTP响应
     * @param status   HTTP状态码
     * @param message  错误消息
     */
    private void sendErrorResponse(HttpServletResponse response, int status, String message) {
        response.setStatus(status);
        response.setContentType("text/plain;charset=UTF-8");
        try {
            response.getWriter().write(message);
        } catch (Exception e) {
            log.error("发送错误响应失败", e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteByOwner(String objectId, String userId) {
        try {
            // 1. 查询文件对象
            OssV2Object ossObject = this.getById(objectId);
            if (ossObject == null) {
                throw new CustomException("文件不存在");
            }

            // 2. 检查权限（是否是文件所有者）
            // ✅ 修复NPE：使用 Objects.equals 避免 null.equals(userId) 异常
            if (!Objects.equals(userId, ossObject.getUserId())) {
                throw new CustomException("无权删除该文件");
            }

            // 3. 检查引用计数
            Integer refCount = Optional.ofNullable(ossObject.getRefCount()).orElse(0);

            // 4. 执行软删除（标记为被所有者删除）
            ossObject.setDeletedOwner(1);
            ossObject.setDeletedOwnerTime(new Date());
            this.updateById(ossObject);

            // 5. 记录日志
            if (refCount > 0) {
                log.info("文件被所有者软删除（有业务引用）: objectId={}, refCount={}, userId={}",
                    objectId, refCount, userId);
            } else {
                log.info("文件被所有者软删除（无业务引用）: objectId={}, userId={}",
                    objectId, userId);
            }

            // ✅ 不执行物理删除，保留文件以支持业务访问

        } catch (Exception e) {
            log.error("删除文件失败: objectId={}", objectId, e);
            throw new CustomException("删除文件失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void physicalDelete(String objectId) {
        try {
            OssV2Object ossObject = this.getById(objectId);
            if (ossObject == null) {
                return;
            }

            // 1. 从存储中删除
            storageServiceFactory.getActiveStorageService().deleteObject(storageServiceFactory.getBucketName(), ossObject.getObjectKey());

            // 2. 从数据库删除
            this.removeById(objectId);

            log.info("文件物理删除成功: objectId={}", objectId);

        } catch (Exception e) {
            log.error("物理删除文件失败: objectId={}", objectId, e);
            throw new CustomException("物理删除文件失败");
        }
    }

    @Override
    public OssV2ObjectVO getDetailVO(String objectId) {
        try {
            OssV2Object ossObject = this.getById(objectId);
            if (ossObject == null) {
                return null;
            }

            // 转换为VO
            OssV2ObjectVO vo = new OssV2ObjectVO();
            BeanUtils.copyProperties(ossObject, vo);

            // 填充文件夹名称
            if (StringUtils.isNotBlank(ossObject.getFolderId()) &&
                    !OssV2Constants.ROOT_FOLDER_ID.equals(ossObject.getFolderId())) {
                OssV2Folder folder = folderMapper.selectById(ossObject.getFolderId());
                if (folder != null) {
                    vo.setFolderName(folder.getFolderName());
                }
            }

            // 生成访问URL
            vo.setFileUrl(getAccessUrl(objectId));
            vo.setNeedToken(!AccessLevel.PUBLIC.getCode().equals(ossObject.getAccessLevel()));

            // 文件大小格式化
            vo.setFileSizeFormat(formatFileSize(ossObject.getFileSize()));

            // 是否可删除
            vo.setIsCanDelete(ossObject.getOwnerCanDelete() == 1);

            return vo;
        } catch (Exception e) {
            log.error("获取文件详情失败: objectId={}", objectId, e);
            throw new CustomException("获取文件详情失败");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OssV2Object updateObject(String objectId, MultipartFile file, String remark, String accessLevel, String userId) {
        // 1. 验证文件对象是否存在
        OssV2Object ossObject = this.getById(objectId);
        if (ossObject == null) {
            throw new CustomException("文件不存在");
        }

        // 2. 检查权限（是否是文件所有者）
        // ✅ 修复NPE：使用 Objects.equals 进行安全比较
        if (!Objects.equals(userId, ossObject.getUserId())) {
            throw new CustomException("无权修改该文件");
        }

        // 3. 处理文件重新上传（如果提供了新文件）
        if (file != null && !file.isEmpty()) {
            // 生成新的唯一文件名
            String uniqueFileName = generateUniqueFileName(userId, ossObject.getFolderId(), file.getOriginalFilename());

            // 生成新的对象键
            String objectKey = generateObjectKey(userId, uniqueFileName);

            // 上传新文件到存储
            String etag = null;
            try {
                etag = storageServiceFactory.getActiveStorageService().putObject(
                        storageServiceFactory.getBucketName(),
                        objectKey,
                        file.getInputStream(),
                        file.getContentType(),
                        file.getSize()
                );
            } catch (IOException e) {
                throw new RuntimeException(e);
            }

            // 更新文件信息
            ossObject.setObjectKey(objectKey);
            ossObject.setFileName(uniqueFileName);
            ossObject.setFileType(getFileExtension(file.getOriginalFilename()));
            ossObject.setFileSize(file.getSize());
            ossObject.setContentType(file.getContentType());
            ossObject.setEtag(etag);
            ossObject.setUpdateTime(new Date());

            log.info("文件重新上传成功: objectId={}, newFileName={}", objectId, uniqueFileName);

        }

        // 4. 更新备注（如果提供了）
        if (remark != null) {
            ossObject.setRemark(remark);
        }

        // 5. 更新访问级别（如果提供了）
        if (StringUtils.isNotBlank(accessLevel)) {
            // 验证访问级别是否有效
            if (!AccessLevel.PUBLIC.getCode().equals(accessLevel) &&
                    !AccessLevel.PRIVATE.getCode().equals(accessLevel)) {
                throw new CustomException("无效的访问级别");
            }
            ossObject.setAccessLevel(accessLevel);
            log.info("文件访问级别已修改: objectId={}, accessLevel={}", objectId, accessLevel);
        }

        // 6. 保存更新
        this.updateById(ossObject);

        log.info("文件对象修改成功: objectId={}", objectId);
        return ossObject;

    }

    @Override
    public boolean checkUserPermission(String objectId, String userId) {
        try {
            OssV2Object ossObject = this.getById(objectId);
            if (ossObject == null) {
                return false;
            }

            // 文件所有者
            if (ossObject.getUserId().equals(userId)) {
                return true;
            }

            // 检查是否有引用关系（用户是否可以使用被引用的文件）
            return referenceService.checkExists(objectId, "", userId);

        } catch (Exception e) {
            log.error("检查用户权限失败: objectId={}, userId={}", objectId, userId, e);
            return false;
        }
    }

    @Override
    public Map<String, String> batchGetAccessUrl(List<String> objectIds) {
        try {
            Map<String, String> urlMap = new HashMap<>();
            for (String objectId : objectIds) {
                try {
                    String url = getAccessUrl(objectId);
                    urlMap.put(objectId, url);
                } catch (Exception e) {
                    log.error("获取访问URL失败: objectId={}", objectId, e);
                    urlMap.put(objectId, "");
                }
            }
            return urlMap;

        } catch (Exception e) {
            log.error("批量获取访问URL失败", e);
            return new HashMap<>();
        }
    }

    // ========== 私有方法 ==========

    /**
     * 生成对象键（S3路径）
     * 格式：userId/年/月日/uuid.ext
     */
    private String generateObjectKey(String userId, String fileName) {
        String dateFolder = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String uuid = IdUtils.fastUUID().substring(0, 8);
        String extension = getFileExtension(fileName);
        return userId + "/" + dateFolder + "/" + uuid + "." + extension;
    }

    /**
     * 获取文件扩展名
     */
    private String getFileExtension(String fileName) {
        if (StringUtils.isEmpty(fileName)) {
            return "";
        }
        int lastDot = fileName.lastIndexOf('.');
        return lastDot > 0 ? fileName.substring(lastDot + 1) : "";
    }

    /**
     * 格式化文件大小
     */
    private String formatFileSize(Long fileSize) {
        if (fileSize == null) {
            return "0 B";
        }

        if (fileSize < 1024) {
            return fileSize + " B";
        } else if (fileSize < 1024 * 1024) {
            return String.format("%.2f KB", fileSize / 1024.0);
        } else if (fileSize < 1024 * 1024 * 1024) {
            return String.format("%.2f MB", fileSize / (1024.0 * 1024));
        } else {
            return String.format("%.2f GB", fileSize / (1024.0 * 1024 * 1024));
        }
    }

    /**
     * 获取或创建默认文件夹
     */
    private OssV2Folder getDefaultFolder(String userId) {
        QueryWrapper<OssV2Folder> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId)
                .eq("folder_type", FolderType.DEFAULT.getCode())
                .eq("del_flag", "0");

        return folderMapper.selectOne(wrapper);
    }

    /**
     * 创建默认文件夹
     */
    private OssV2Folder createDefaultFolder(String userId) {
        OssV2Folder folder = new OssV2Folder();
        folder.setId(IdUtils.fastUUID());
        folder.setFolderName("默认文件夹");
        folder.setParentId("0");
        folder.setUserId(userId);
        folder.setFolderType(FolderType.DEFAULT.getCode());
        folder.setPath("/默认文件夹");
        folder.setSortOrder(0);
        folder.setCreateTime(new Date());

        folderMapper.insert(folder);
        return folder;
    }

    /**
     * 生成唯一文件名（处理同名文件）
     * 如果同名文件存在，自动添加序号：a.png -> a(1).png -> a(2).png
     *
     * @param userId           用户ID
     * @param folderId         文件夹ID
     * @param originalFileName 原始文件名
     * @return 唯一的文件名
     */
    @Override
    public String generateUniqueFileName(String userId, String folderId, String originalFileName) {
        // 第一次先用原始文件名
        String fileName = originalFileName;
        int counter = 1;

        // 循环检查文件是否存在，如果存在则生成新的文件名
        while (checkFileExists(userId, folderId, fileName)) {
            fileName = generateFileNameWithCounter(originalFileName, counter);
            counter++;
        }

        // 如果文件名被修改了，记录日志
        if (!fileName.equals(originalFileName)) {
            log.info("检测到同名文件，自动重命名: {} -> {}", originalFileName, fileName);
        }

        return fileName;
    }

    /**
     * 分页查询文件对象（不集成基类，支持自定义复杂查询）
     *
     * @param page         分页对象
     * @param queryWrapper 查询条件包装器
     * @return 分页结果
     */
    public IPage<OssV2Object> selectOssV2ObjectPage(Page<OssV2Object> page, QueryWrapper<OssV2Object> queryWrapper) {
        // 添加逻辑删除过滤条件
        queryWrapper.eq("a.del_flag", "0");

        // 调用 Mapper 的自定义查询方法
        return baseMapper.selectOssV2ObjectListByWrapper(page, queryWrapper);
    }

    /**
     * 检查文件是否已存在（同一用户、同一文件夹下）
     *
     * @param userId   用户ID
     * @param folderId 文件夹ID
     * @param fileName 文件名
     * @return true-已存在，false-不存在
     */
    private boolean checkFileExists(String userId, String folderId, String fileName) {
        try {
            QueryWrapper<OssV2Object> wrapper = new QueryWrapper<>();
            wrapper.eq("user_id", userId)
                    .eq("folder_id", folderId)
                    .eq("file_name", fileName)
                    .eq("del_flag", "0");

            return this.baseMapper.selectCount(wrapper) > 0;
        } catch (Exception e) {
            log.error("检查文件是否存在失败: userId={}, folderId={}, fileName={}", userId, folderId, fileName, e);
            return false;
        }
    }

    /**
     * 生成带序号的文件名
     * 例如：a.png -> a(1).png
     *
     * @param originalFileName 原始文件名
     * @param counter          序号
     * @return 带序号的文件名
     */
    private String generateFileNameWithCounter(String originalFileName, int counter) {
        // 分离文件名和扩展名
        String nameWithoutExt;
        String extension;

        int dotIndex = originalFileName.lastIndexOf('.');
        if (dotIndex > 0) {
            nameWithoutExt = originalFileName.substring(0, dotIndex);
            extension = originalFileName.substring(dotIndex);
        } else {
            // 没有扩展名的情况
            nameWithoutExt = originalFileName;
            extension = "";
        }

        // 生成带序号的文件名
        return nameWithoutExt + "(" + counter + ")" + extension;
    }

    @Override
    public OssV2Object checkFileExists(String md5Hash, String fileName, String folderId, String userId) {
        if (StringUtils.isEmpty(md5Hash)) {
            return null;
        }

        // 查询相同MD5的文件
        QueryWrapper<OssV2Object> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("md5_hash", md5Hash)
                .eq("del_flag", "0");

        // 如果指定了文件夹，只在该文件夹内查找
        if (StringUtils.isNotEmpty(folderId)) {
            queryWrapper.eq("folder_id", folderId);
        }

        // 如果指定了用户，只查找该用户的文件
        if (StringUtils.isNotEmpty(userId)) {
            queryWrapper.eq("create_by", userId);
        }

        List<OssV2Object> existingObjects = baseMapper.selectList(queryWrapper);

        // 优先查找文件名完全相同的
        for (OssV2Object obj : existingObjects) {
            if (fileName.equals(obj.getFileName())) {
                return obj;
            }
        }

        // 如果没有找到同名文件，返回第一个（MD5相同，文件名不同）
        if (!existingObjects.isEmpty()) {
            return existingObjects.get(0);
        }

        return null;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OssV2Object fastUpload(OssV2Object existingObject, String newFileName, String folderId, String userId, String accessLevel) {
        if (existingObject == null) {
            throw new CustomException("秒传失败：原文件不存在");
        }

        // 创建新的文件对象记录
        OssV2Object newObject = new OssV2Object();
        newObject.setId(IdUtils.fastSimpleUUID());
        newObject.setFileName(StringUtils.isNotEmpty(newFileName) ? newFileName : existingObject.getFileName());
        newObject.setFolderId(StringUtils.isNotEmpty(folderId) ? folderId : existingObject.getFolderId());
        newObject.setFileSize(existingObject.getFileSize());
        newObject.setContentType(existingObject.getContentType());
        newObject.setStoreType(existingObject.getStoreType());
        newObject.setBucketName(existingObject.getBucketName());  // 设置存储桶名称
        newObject.setObjectKey(existingObject.getObjectKey());  // 使用同一个物理文件
        newObject.setAccessLevel(StringUtils.isNotEmpty(accessLevel) ? accessLevel : existingObject.getAccessLevel());
        newObject.setUserId(userId);  // 设置用户ID
        newObject.setFileType(existingObject.getFileType());  // 设置文件类型（扩展名）
        newObject.setMd5Hash(existingObject.getMd5Hash());
        newObject.setRefCount(0);  // 新记录的引用计数从0开始
        newObject.setCreateBy(userId);
        newObject.setCreateTime(new Date());
        newObject.setUpdateBy(userId);
        newObject.setUpdateTime(new Date());
        newObject.setDelFlag("0");

        // 保存到数据库
        baseMapper.insert(newObject);

        log.info("秒传成功: originalId={}, newId={}, fileName={}",
                existingObject.getId(), newObject.getId(), newObject.getFileName());

        return newObject;
    }

    @Override
    public List<OssV2Object> listByIds(List<String> objectIds) {
        if (objectIds == null || objectIds.isEmpty()) {
            return new java.util.ArrayList<>();
        }

        return baseMapper.selectList(
            new QueryWrapper<OssV2Object>()
                .in("id", objectIds)
                .eq("del_flag", "0")
        );
    }
}
