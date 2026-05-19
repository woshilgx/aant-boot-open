package vip.angryant.project.ossV2.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springframework.web.multipart.MultipartFile;
import vip.angryant.project.ossV2.entity.OssV2Object;
import vip.angryant.project.ossV2.vo.OssV2ObjectVO;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;

/**
 * 文件对象服务接口
 *
 * @author lgx
 * @date 2025-01-25
 */
public interface IOssV2ObjectService extends IService<OssV2Object> {

    /**
     * 上传文件到默认文件夹
     *
     * @param file 文件
     * @param userId 用户ID
     * @param accessLevel 访问级别：PUBLIC-公开，PRIVATE-私有
     * @return 文件对象
     */
    OssV2Object uploadToDefaultFolder(MultipartFile file, String userId, String accessLevel);

    /**
     * 上传文件到指定文件夹
     *
     * @param file 文件
     * @param folderId 文件夹ID
     * @param userId 用户ID
     * @param accessLevel 访问级别  PUBLIC 公开，PRIVATE 私有
     * @return 文件对象
     */
    OssV2Object uploadToFolder(MultipartFile file, String folderId, String userId, String accessLevel);

    /**
     * 上传文件并建立业务引用
     *
     * @param file 文件
     * @param bizTable 业务表名
     * @param bizId 业务数据ID
     * @param bizField 业务字段名
     * @param accessLevel 访问级别  PUBLIC 公开，PRIVATE 私有
     * @return 文件对象
     */
    OssV2Object uploadWithReference(MultipartFile file, String bizTable, String bizId, String bizField,String accessLevel);

    /**
     * 获取文件访问URL
     *
     * @param objectId 文件ID
     * @return 访问URL
     */
    String getAccessUrl(String objectId);

    /**
     * 下载文件
     *
     * @param objectId 文件ID
     * @param token 访问令牌（私有文件需要）
     * @param response HTTP响应
     */
    void downloadFile(String objectId, String token, HttpServletResponse response);

    /**
     * 删除文件（用户视角）
     * - 如果 ref_count > 0：只能逻辑删除
     * - 如果 ref_count = 0：物理删除
     *
     * @param objectId 文件ID
     * @param userId 用户ID
     */
    void deleteByOwner(String objectId, String userId);

    /**
     * 物理删除文件（系统调用）
     *
     * @param objectId 文件ID
     */
    void physicalDelete(String objectId);

    /**
     * 获取文件详情（包含URL）
     *
     * @param objectId 文件ID
     * @return 文件VO
     */
    OssV2ObjectVO getDetailVO(String objectId);

    /**
     * 修改文件对象
     *
     * @param objectId 文件ID
     * @param file 新文件（可选）
     * @param remark 备注（可选）
     * @param accessLevel 访问级别（可选）
     * @param userId 用户ID
     * @return 更新后的文件对象
     */
    OssV2Object updateObject(String objectId, MultipartFile file, String remark, String accessLevel, String userId);

    /**
     * 检查用户权限
     *
     * @param objectId 文件ID
     * @param userId 用户ID
     * @return 是否有权限
     */
    boolean checkUserPermission(String objectId, String userId);

    /**
     * 批量获取文件访问URL
     *
     * @param objectIds 文件ID列表
     * @return 文件ID -> URL 的映射
     */
    Map<String, String> batchGetAccessUrl(List<String> objectIds);

    /**
     * 分页查询文件对象（不集成基类，支持自定义复杂查询）
     *
     * @param page 分页对象
     * @param queryWrapper 查询条件包装器
     * @return 分页结果
     */
    IPage<OssV2Object> selectOssV2ObjectPage(
            Page<OssV2Object> page, QueryWrapper<OssV2Object> queryWrapper
    );

    /**
     * 检查文件是否已存在（秒传检查）
     *
     * @param md5Hash 文件MD5
     * @param fileName 文件名
     * @param folderId 文件夹ID
     * @param userId 用户ID
     * @return 如果存在返回文件对象，否则返回null
     */
    OssV2Object checkFileExists(String md5Hash, String fileName, String folderId, String userId);

    /**
     * 秒传：复制已存在的文件记录
     *
     * @param existingObject 已存在的文件对象
     * @param newFileName 新文件名
     * @param folderId 目标文件夹ID
     * @param userId 用户ID
     * @param accessLevel 访问级别
     * @return 新创建的文件对象
     */
    OssV2Object fastUpload(OssV2Object existingObject, String newFileName, String folderId, String userId, String accessLevel);

    /**
     * 生成唯一文件名（如果文件名已存在，自动添加序号）
     * 用于秒传时避免文件名重复
     *
     * @param userId 用户ID
     * @param folderId 文件夹ID
     * @param fileName 原始文件名（如：test.pdf）
     * @return 唯一的文件名（如：test.pdf, test(1).pdf, test(2).pdf）
     */
    String generateUniqueFileName(String userId, String folderId, String fileName);

    /**
     * 根据文件ID列表查询文件
     *
     * @param objectIds 文件ID列表
     * @return 文件列表
     */
    List<OssV2Object> listByIds(List<String> objectIds);
}
