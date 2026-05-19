package vip.angryant.project.ossV2.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import vip.angryant.common.exception.CustomException;
import vip.angryant.common.utils.DateUtils;
import vip.angryant.common.utils.IdUtils;
import vip.angryant.common.utils.SecurityUtils;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.common.utils.file.FileUtils;
import vip.angryant.project.ossV2.config.OssV2ConfigHelper;
import vip.angryant.project.ossV2.config.OssV2LocalConfig;
import vip.angryant.project.ossV2.dto.InitUploadDTO;
import vip.angryant.project.ossV2.vo.InitUploadResultVO;
import vip.angryant.project.ossV2.entity.OssV2Object;
import vip.angryant.project.ossV2.entity.OssV2UploadChunk;
import vip.angryant.project.ossV2.entity.OssV2UploadTask;
import vip.angryant.project.ossV2.mapper.OssV2UploadChunkMapper;
import vip.angryant.project.ossV2.mapper.OssV2UploadTaskMapper;
import vip.angryant.project.ossV2.service.IOssV2ChunkUploadService;
import vip.angryant.project.ossV2.service.IOssV2FolderService;
import vip.angryant.project.ossV2.service.IOssV2ObjectService;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 分片上传服务实现（修复版本 v2.0）
 *
 * @author lgx
 * @date 2025-01-26
 * @version 2.0 - 修复文件名安全、临时目录、异步清理等问题
 */
@Slf4j
@Service
public class OssV2ChunkUploadServiceImpl implements IOssV2ChunkUploadService {

    @Autowired
    private OssV2UploadTaskMapper taskMapper;

    @Autowired
    private OssV2UploadChunkMapper chunkMapper;

    @Autowired
    private IOssV2ObjectService objectService;

    @Autowired
    private IOssV2FolderService folderService;

    @Autowired
    private OssV2ConfigHelper configHelper;

    /**
     * 任务过期时间（天）
     */
    private static final int TASK_EXPIRE_DAYS = 7;

    /**
     * 文件名最大长度
     */
    private static final int MAX_FILENAME_LENGTH = 200;

    @Override
    public InitUploadResultVO initUpload(InitUploadDTO param) {
        String userId = SecurityUtils.getUserId();

        // 1. 检查是否已有上传任务（断点续传）
        QueryWrapper<OssV2UploadTask> taskQuery = new QueryWrapper<>();
        taskQuery.eq("user_id", userId)
                .eq("file_md5", param.getFileMd5())
                .eq("del_flag", "0")
                .in("status", Arrays.asList("UPLOADING", "PAUSED"));

        OssV2UploadTask existingTask = taskMapper.selectOne(taskQuery);

        if (existingTask != null) {
            log.info("检测到未完成的上传任务: taskId={}, fileName={}", existingTask.getId(), existingTask.getFileName());

            // 检查任务是否过期
            if (existingTask.getExpireTime() != null && existingTask.getExpireTime().before(new Date())) {
                // 任务已过期，删除旧任务
                deleteTask(existingTask.getId());
                return createNewTask(param, userId);
            }

            // 返回已上传的分片列表（断点续传）
            List<Integer> uploadedChunks = getUploadedChunkNumbers(existingTask.getId());
            log.info("已上传分片: {}", uploadedChunks);

            InitUploadResultVO result = new InitUploadResultVO();
            result.setTaskId(existingTask.getId());
            result.setCanResume(true);
            result.setUploadedChunks(uploadedChunks);
            result.setTotalChunks(existingTask.getTotalChunks());
            result.setChunkSize(existingTask.getChunkSize());
            return result;
        }

        // 2. 创建新任务
        return createNewTask(param, userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean uploadChunk(MultipartFile file, String taskId, Integer chunkNumber, String chunkMd5) {
        // 1. 验证任务
        OssV2UploadTask task = validateTask(taskId);

        // 2. 验证分片序号
        if (chunkNumber < 0 || chunkNumber >= task.getTotalChunks()) {
            throw new CustomException("分片序号无效: " + chunkNumber);
        }

        // 3. 检查分片是否已上传
        QueryWrapper<OssV2UploadChunk> chunkQuery = new QueryWrapper<>();
        chunkQuery.eq("task_id", taskId)
                .eq("chunk_number", chunkNumber)
                .eq("del_flag", "0");

        OssV2UploadChunk existingChunk = chunkMapper.selectOne(chunkQuery);
        if (existingChunk != null && "COMPLETED".equals(existingChunk.getStatus())) {
            log.warn("分片 {} 已上传，跳过", chunkNumber);
            return checkAllChunksUploaded(taskId);
        }

        // 4. 保存分片到临时目录（getTempPath内部已确保目录创建成功）
        String tempPath = getTempPath(taskId);

        String chunkFileName = "chunk_" + chunkNumber + ".tmp";
        String chunkPath = tempPath + File.separator + chunkFileName;

        try {
            file.transferTo(new File(chunkPath));
        } catch (IOException e) {
            log.error("保存分片文件失败: chunkNumber={}, path={}", chunkNumber, chunkPath, e);
            throw new CustomException("保存分片文件失败: " + e.getMessage());
        }

        // 5. 记录分片信息
        OssV2UploadChunk chunk = new OssV2UploadChunk();
        if (existingChunk == null) {
            // 只在新建时设置ID，更新时使用已有ID
            chunk.setId(IdUtils.fastSimpleUUID());  // 手动设置ID，与其他实体保持一致
        }
        chunk.setTaskId(taskId);
        chunk.setChunkNumber(chunkNumber);
        chunk.setChunkSize((int) file.getSize());
        chunk.setChunkMd5(chunkMd5);
        chunk.setStoragePath(chunkPath);
        chunk.setStatus("COMPLETED");
        chunk.setUploadTime(new Date());

        if (existingChunk != null) {
            // 更新已有记录
            chunk.setId(existingChunk.getId());
            chunkMapper.updateById(chunk);
        } else {
            // 插入新记录
            chunkMapper.insert(chunk);
        }

        // 6. 更新任务的分片状态
        updateTaskChunkStatus(taskId, chunkNumber);

        log.info("分片上传成功: taskId={}, chunkNumber={}, size={}", taskId, chunkNumber, file.getSize());

        // 7. 检查是否全部上传完成
        return checkAllChunksUploaded(taskId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OssV2Object mergeChunks(String taskId) {
        // 1. 验证任务
        OssV2UploadTask task = validateTask(taskId);

        // ✅ 修复：幂等性保护 - 检查任务是否已完成
        if ("COMPLETED".equals(task.getStatus())) {
            log.warn("任务已完成，直接返回已创建的文件对象: taskId={}", taskId);

            // 查询已创建的文件对象（通过 userId、fileName、fileMd5 查询）
            QueryWrapper<OssV2Object> objectQuery = new QueryWrapper<>();
            objectQuery.eq("user_id", task.getUserId())
                    .eq("file_name", task.getFileName())
                    .eq("md5_hash", task.getFileMd5())
                    .eq("del_flag", "0")
                    .orderByDesc("create_time")
                    .last("LIMIT 1");

            vip.angryant.project.ossV2.entity.OssV2Object existingObject = objectService.getOne(objectQuery);
            if (existingObject != null) {
                log.info("返回已存在的文件对象: objectId={}, fileName={}", existingObject.getId(), existingObject.getFileName());
                return existingObject;
            }

            // 如果找不到（异常情况），抛出错误
            log.error("任务已完成但找不到对应的文件对象: taskId={}, fileName={}", taskId, task.getFileName());
            throw new CustomException("任务已完成但找不到对应的文件对象，可能已被删除");
        }

        // ✅ 修复：检查任务是否已删除
        if ("1".equals(task.getDelFlag())) {
            log.warn("任务已删除: taskId={}", taskId);
            throw new CustomException("任务已完成或已删除: " + taskId);
        }

        // 2. 验证所有分片都已上传
        QueryWrapper<OssV2UploadChunk> chunkQuery = new QueryWrapper<>();
        chunkQuery.eq("task_id", taskId)
                .eq("status", "COMPLETED")
                .eq("del_flag", "0");

        List<OssV2UploadChunk> chunks = chunkMapper.selectList(chunkQuery);
        if (chunks.size() < task.getTotalChunks()) {
            throw new CustomException(String.format("还有分片未上传完成: %d/%d",
                    chunks.size(), task.getTotalChunks()));
        }

        // 3. 按序号排序分片
        chunks.sort(Comparator.comparing(OssV2UploadChunk::getChunkNumber));

        // 4. 合并分片
        String tempPath = getTempPath(taskId);
        // ✅ 修复 #2: 使用安全的文件名处理
        String safeFileName = sanitizeFileName(task.getFileName());
        String mergedFilePath = tempPath + File.separator + "merged_" + safeFileName;

        try (FileOutputStream fos = new FileOutputStream(mergedFilePath)) {
            for (OssV2UploadChunk chunk : chunks) {
                File chunkFile = new File(chunk.getStoragePath());
                if (!chunkFile.exists()) {
                    throw new CustomException("分片文件不存在: " + chunk.getStoragePath());
                }

                try (FileInputStream fis = new FileInputStream(chunkFile)) {
                    byte[] buffer = new byte[8192];
                    int bytesRead;
                    while ((bytesRead = fis.read(buffer)) != -1) {
                        fos.write(buffer, 0, bytesRead);
                    }
                }
            }
        } catch (IOException e) {
            log.error("合并分片失败: taskId={}", taskId, e);
            throw new CustomException("合并分片失败: " + e.getMessage());
        }

        // 5. 验证文件MD5
        File mergedFile = new File(mergedFilePath);
        String actualMd5 = FileUtils.getMd5(mergedFile);
        if (!actualMd5.equals(task.getFileMd5())) {
            // MD5不一致，删除合并后的文件
            mergedFile.delete();
            throw new CustomException("文件MD5校验失败: 期望=" + task.getFileMd5() + ", 实际=" + actualMd5);
        }

        // 6. 保存到OSS（将File转换为MultipartFile后调用现有服务）
        try {
            // 创建MultipartFile包装器
            MultipartFile multipartFile = new MultipartFile() {
                @Override
                public String getName() {
                    return mergedFile.getName();
                }

                @Override
                public String getOriginalFilename() {
                    return task.getFileName();
                }

                @Override
                public String getContentType() {
                    return "application/octet-stream";
                }

                @Override
                public boolean isEmpty() {
                    return mergedFile.length() == 0;
                }

                @Override
                public long getSize() {
                    return mergedFile.length();
                }

                @Override
                public byte[] getBytes() throws IOException {
                    try (FileInputStream fis = new FileInputStream(mergedFile);
                         ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
                        byte[] buffer = new byte[8192];
                        int bytesRead;
                        while ((bytesRead = fis.read(buffer)) != -1) {
                            baos.write(buffer, 0, bytesRead);
                        }
                        return baos.toByteArray();
                    }
                }

                @Override
                public InputStream getInputStream() throws IOException {
                    return new FileInputStream(mergedFile);
                }

                @Override
                public void transferTo(File dest) throws IOException, IllegalStateException {
                    try (FileInputStream fis = new FileInputStream(mergedFile);
                         FileOutputStream fos = new FileOutputStream(dest)) {
                        byte[] buffer = new byte[8192];
                        int bytesRead;
                        while ((bytesRead = fis.read(buffer)) != -1) {
                            fos.write(buffer, 0, bytesRead);
                        }
                    }
                }
            };

            // 调用现有的上传服务
            OssV2Object object = objectService.uploadToFolder(
                    multipartFile,
                    task.getFolderId(),
                    task.getUserId(),
                    task.getAccessLevel()
            );

            // 设置MD5哈希值
            object.setMd5Hash(task.getFileMd5());
            objectService.updateById(object);

            // 7. 更新任务状态为完成，并标记为删除（允许重新上传相同文件）
            task.setStatus("COMPLETED");
            task.setUploadedChunks(task.getTotalChunks());
            task.setDelFlag("1");  // ✅ 标记为删除，允许同一用户重新上传相同文件
            taskMapper.updateById(task);

            log.info("分片合并成功: taskId={}, objectId={}", taskId, object.getId());

            // 8. 异步清理临时文件
            asyncCleanupTempFiles(taskId);

            return object;

        } catch (Exception e) {
            log.error("保存文件到OSS失败: taskId={}", taskId, e);
            throw new CustomException("保存文件失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelUpload(String taskId) {
        OssV2UploadTask task = validateTask(taskId);

        // 1. 删除临时文件
        cleanupTempFiles(taskId);

        // 2. 删除分片记录（逻辑删除）
        QueryWrapper<OssV2UploadChunk> chunkQuery = new QueryWrapper<>();
        chunkQuery.eq("task_id", taskId);
        List<OssV2UploadChunk> chunks = chunkMapper.selectList(chunkQuery);
        for (OssV2UploadChunk chunk : chunks) {
            chunk.setDelFlag("1");
            chunkMapper.updateById(chunk);
        }

        // 3. 删除任务（逻辑删除）
        task.setDelFlag("1");
        taskMapper.updateById(task);

        log.info("取消上传任务成功: taskId={}", taskId);
    }

    @Override
    public InitUploadResultVO getTaskStatus(String taskId) {
        OssV2UploadTask task = validateTask(taskId);

        List<Integer> uploadedChunks = getUploadedChunkNumbers(taskId);

        InitUploadResultVO result = new InitUploadResultVO();
        result.setTaskId(task.getId());
        result.setCanResume(false);
        result.setUploadedChunks(uploadedChunks);
        result.setTotalChunks(task.getTotalChunks());
        result.setChunkSize(task.getChunkSize());

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void pauseUpload(String taskId) {
        OssV2UploadTask task = validateTask(taskId);

        if (!"UPLOADING".equals(task.getStatus())) {
            throw new CustomException("只有上传中的任务才能暂停");
        }

        task.setStatus("PAUSED");
        taskMapper.updateById(task);

        log.info("暂停上传任务成功: taskId={}", taskId);
    }

    @Override
    public InitUploadResultVO resumeUpload(String taskId) {
        OssV2UploadTask task = validateTask(taskId);

        // ✅ 容错处理：允许从 PAUSED 或 UPLOADING 状态恢复
        // （例如：前端已暂停但后端暂停请求还未到达的情况）
        String currentStatus = task.getStatus();
        if (!"PAUSED".equals(currentStatus) && !"UPLOADING".equals(currentStatus)) {
            throw new CustomException("只能恢复暂停或上传中的任务，当前状态：" + currentStatus);
        }

        // 如果当前是 UPLOADING 状态，先标记为 PAUSED（容错处理）
        if ("UPLOADING".equals(currentStatus)) {
            log.warn("任务状态为UPLOADING但前端请求恢复，自动容错处理: taskId={}", taskId);
            task.setStatus("PAUSED");
            taskMapper.updateById(task);
        }

        // 更新任务状态为上传中
        task.setStatus("UPLOADING");
        taskMapper.updateById(task);

        // 返回已上传的分片列表
        List<Integer> uploadedChunks = getUploadedChunkNumbers(taskId);

        InitUploadResultVO result = new InitUploadResultVO();
        result.setTaskId(task.getId());
        result.setCanResume(true);
        result.setUploadedChunks(uploadedChunks);
        result.setTotalChunks(task.getTotalChunks());
        result.setChunkSize(task.getChunkSize());

        log.info("恢复上传任务成功: taskId={}, 已上传分片={}", taskId, uploadedChunks);

        return result;
    }

    // ========== 私有方法 ==========

    /**
     * 创建新的上传任务
     */
    private InitUploadResultVO createNewTask(InitUploadDTO param, String userId) {
        // ✅ 修复问题1：处理默认文件夹
        String targetFolderId = param.getFolderId();
        if (StringUtils.isBlank(targetFolderId)) {
            // 获取或创建默认文件夹（getDefaultFolder 内部会自动创建如果不存在）
            vip.angryant.project.ossV2.entity.OssV2Folder defaultFolder = folderService.getDefaultFolder(userId);
            if (defaultFolder != null) {
                targetFolderId = defaultFolder.getId();
                log.info("分片上传使用默认文件夹: userId={}, folderId={}", userId, targetFolderId);
            } else {
                throw new CustomException("获取默认文件夹失败");
            }
        }

        // ✅ 修复问题2：生成唯一文件名（防止重复）
        String uniqueFileName = objectService.generateUniqueFileName(
            userId,
            targetFolderId,
            param.getFileName()
        );

        // 如果文件名被修改了，记录日志
        if (!uniqueFileName.equals(param.getFileName())) {
            log.info("分片上传检测到同名文件，自动重命名: {} -> {}", param.getFileName(), uniqueFileName);
        }

        OssV2UploadTask task = new OssV2UploadTask();
        task.setId(IdUtils.fastSimpleUUID());  // 手动设置ID，与其他实体保持一致
        task.setUserId(userId);
        task.setFileName(uniqueFileName);  // ✅ 使用去重后的文件名
        task.setFileSize(param.getFileSize());
        task.setFileMd5(param.getFileMd5());
        task.setChunkSize(param.getChunkSize());
        task.setTotalChunks((int) Math.ceil((double) param.getFileSize() / param.getChunkSize()));
        task.setUploadedChunks(0);
        task.setChunkStatus("{}");
        task.setFolderId(targetFolderId);  // ✅ 使用处理后的 folderId
        task.setAccessLevel(StringUtils.defaultIfBlank(param.getAccessLevel(), "PRIVATE"));
        task.setStatus("UPLOADING");
        task.setExpireTime(DateUtils.addDays(new Date(), TASK_EXPIRE_DAYS));

        taskMapper.insert(task);

        log.info("创建上传任务成功: taskId={}, fileName={}, totalChunks={}, folderId={}",
                task.getId(), uniqueFileName, task.getTotalChunks(), targetFolderId);

        InitUploadResultVO result = new InitUploadResultVO();
        result.setTaskId(task.getId());
        result.setCanResume(false);
        result.setUploadedChunks(new ArrayList<>());
        result.setTotalChunks(task.getTotalChunks());
        result.setChunkSize(task.getChunkSize());

        return result;
    }

    /**
     * 验证任务
     */
    private OssV2UploadTask validateTask(String taskId) {
        QueryWrapper<OssV2UploadTask> query = new QueryWrapper<>();
        query.eq("id", taskId).eq("del_flag", "0");

        OssV2UploadTask task = taskMapper.selectOne(query);
        if (task == null) {
            throw new CustomException("上传任务不存在: " + taskId);
        }

        return task;
    }

    /**
     * 获取已上传的分片序号列表
     */
    private List<Integer> getUploadedChunkNumbers(String taskId) {
        QueryWrapper<OssV2UploadChunk> query = new QueryWrapper<>();
        query.eq("task_id", taskId)
                .eq("status", "COMPLETED")
                .eq("del_flag", "0")
                .orderByAsc("chunk_number");

        List<OssV2UploadChunk> chunks = chunkMapper.selectList(query);
        return chunks.stream()
                .map(OssV2UploadChunk::getChunkNumber)
                .collect(Collectors.toList());
    }

    /**
     * 更新任务的分片状态
     */
    private void updateTaskChunkStatus(String taskId, Integer chunkNumber) {
        OssV2UploadTask task = validateTask(taskId);

        // 解析现有的分片状态JSON
        Map<String, Boolean> chunkStatus = new HashMap<>();
        if (StringUtils.isNotEmpty(task.getChunkStatus())) {
            try {
                chunkStatus = JSON.parseObject(task.getChunkStatus(), Map.class);
            } catch (Exception e) {
                throw new CustomException("分片状态JSON解析错误: " + e.getMessage());
            }
        }

        // 更新分片状态
        chunkStatus.put(String.valueOf(chunkNumber), true);

        // 更新已上传分片数
        int uploadedCount = chunkStatus.size();
        task.setUploadedChunks(uploadedCount);
        task.setChunkStatus(JSON.toJSONString(chunkStatus));

        taskMapper.updateById(task);
    }

    /**
     * 检查是否所有分片都已上传
     */
    private Boolean checkAllChunksUploaded(String taskId) {
        OssV2UploadTask task = validateTask(taskId);
        return task.getUploadedChunks() >= task.getTotalChunks();
    }

    /**
     * ✅ 获取临时文件路径（从配置读取，自动创建目录）
     */
    private String getTempPath(String taskId) {
        OssV2LocalConfig localConfig = configHelper.getLocalConfig();
        String basePath = localConfig.getTempPath();

        // ===== 新增：配置校验 =====
        if (basePath == null || basePath.trim().isEmpty()) {
            throw new CustomException("临时路径配置为空，请检查系统配置");
        }
        basePath = basePath.trim(); // 去除首尾空格

        // 检测是否包含空格（路径中一般不应有空格，若有则可能是配置错误）
        if (basePath.contains(" ")) {
            log.error("临时路径配置包含空格，请检查配置文件中的 temp.path: [{}]", basePath);
            throw new CustomException("临时路径配置无效，包含空格，请检查配置文件中的 temp.path");
        }

        // 检测是否包含多个路径分隔符（如 C:\path1 C:\path2 这种明显错误）
        if (basePath.matches(".*[a-zA-Z]:\\\\.*[a-zA-Z]:\\\\.*")) {
            log.error("临时路径配置包含多个盘符，请检查配置文件中的 temp.path: [{}]", basePath);
            throw new CustomException("临时路径配置无效，包含多个盘符，请检查配置文件中的 temp.path");
        }
        // ===== 配置校验结束 =====

        // 使用 java.nio.file.Paths 进行安全拼接（自动处理分隔符）
        Path tempUploadsDir = Paths.get(basePath, "temp_uploads");
        Path taskDir = tempUploadsDir.resolve(taskId);

        // 创建目录（如果不存在）
        try {
            Files.createDirectories(taskDir);
            log.info("临时目录创建成功: {}", taskDir.toAbsolutePath());
        } catch (IOException e) {
            log.error("创建临时目录失败: {}", taskDir.toAbsolutePath(), e);
            throw new CustomException("创建临时目录失败: " + taskDir.toAbsolutePath());
        }

        return taskDir.toString();
    }

    /**
     * 清理临时文件
     */
    private void cleanupTempFiles(String taskId) {
        String tempPath = getTempPath(taskId);
        File tempDir = new File(tempPath);

        if (tempDir.exists()) {
            File[] files = tempDir.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.delete()) {
                        log.debug("删除临时文件: {}", file.getPath());
                    }
                }
            }
            if (tempDir.delete()) {
                log.debug("删除临时目录: {}", tempPath);
            }
        }
    }

    /**
     * ✅ 修复 #4: 异步清理临时文件（使用 @Async）
     *
     * @param taskId 任务ID
     */
    @Async
    public void asyncCleanupTempFiles(String taskId) {
        try {
            // 等待1秒后清理，确保文件已释放
            Thread.sleep(1000);
            cleanupTempFiles(taskId);
            log.info("临时文件清理成功: taskId={}", taskId);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("临时文件清理被中断: taskId={}", taskId);
        } catch (Exception e) {
            log.error("临时文件清理失败: taskId={}", taskId, e);
        }
    }

    /**
     * ✅ 修复 #2: 安全化文件名（防止路径穿越攻击）
     *
     * @param fileName 原始文件名
     * @return 安全的文件名
     */
    private String sanitizeFileName(String fileName) {
        if (StringUtils.isEmpty(fileName)) {
            return "unnamed_file";
        }

        // 1. 移除路径分隔符（防止路径穿越攻击）
        fileName = fileName.replaceAll("[/\\\\]", "");

        // 2. 移除特殊字符（只保留字母、数字、点、下划线、连字符、空格）
        // 使用正则表达式替换非法字符为下划线
        Pattern pattern = Pattern.compile("[^a-zA-Z0-9._\\-\\s\\u4e00-\\u9fa5]");
        fileName = pattern.matcher(fileName).replaceAll("_");

        // 3. 处理文件名长度限制
        if (fileName.length() > MAX_FILENAME_LENGTH) {
            // 保留文件扩展名
            String ext = "";
            int lastDotIndex = fileName.lastIndexOf('.');
            if (lastDotIndex > 0) {
                ext = fileName.substring(lastDotIndex);
            }

            // 截断文件名
            String baseName = fileName.substring(0, MAX_FILENAME_LENGTH - ext.length());
            fileName = baseName + ext;

            log.warn("文件名过长，已截断: 原长度={}, 新长度={}",
                fileName.length(), MAX_FILENAME_LENGTH);
        }

        // 4. 确保文件名不为空
        if (fileName.trim().isEmpty()) {
            fileName = "sanitized_file_" + System.currentTimeMillis();
        }

        return fileName;
    }

    /**
     * 删除任务（物理删除）
     */
    private void deleteTask(String taskId) {
        // 删除分片记录
        QueryWrapper<OssV2UploadChunk> chunkQuery = new QueryWrapper<>();
        chunkQuery.eq("task_id", taskId);
        chunkMapper.delete(chunkQuery);

        // 删除任务记录
        taskMapper.deleteById(taskId);

        // 清理临时文件
        cleanupTempFiles(taskId);

        log.info("删除过期任务: taskId={}", taskId);
    }
}
