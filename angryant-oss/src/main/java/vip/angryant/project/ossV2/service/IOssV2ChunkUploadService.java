package vip.angryant.project.ossV2.service;

import vip.angryant.project.ossV2.dto.InitUploadDTO;
import vip.angryant.project.ossV2.vo.InitUploadResultVO;
import vip.angryant.project.ossV2.entity.OssV2Object;
import org.springframework.web.multipart.MultipartFile;

/**
 * 分片上传服务接口
 *
 * @author lgx
 * @date 2025-01-26
 */
public interface IOssV2ChunkUploadService {

    /**
     * 初始化上传任务
     *
     * @param param 初始化参数
     * @return 上传任务信息
     */
    InitUploadResultVO initUpload(InitUploadDTO param);

    /**
     * 上传单个分片
     *
     * @param file 分片文件
     * @param taskId 任务ID
     * @param chunkNumber 分片序号
     * @param chunkMd5 分片MD5
     * @return 是否所有分片都上传完成
     */
    Boolean uploadChunk(MultipartFile file, String taskId, Integer chunkNumber, String chunkMd5);

    /**
     * 合并分片
     *
     * @param taskId 任务ID
     * @return 文件对象
     */
    OssV2Object mergeChunks(String taskId);

    /**
     * 取消上传任务
     *
     * @param taskId 任务ID
     */
    void cancelUpload(String taskId);

    /**
     * 查询任务状态
     *
     * @param taskId 任务ID
     * @return 任务状态信息
     */
    InitUploadResultVO getTaskStatus(String taskId);

    /**
     * 暂停上传任务
     *
     * @param taskId 任务ID
     */
    void pauseUpload(String taskId);

    /**
     * 恢复上传任务
     *
     * @param taskId 任务ID
     * @return 任务信息（包含已上传分片列表）
     */
    InitUploadResultVO resumeUpload(String taskId);
}
