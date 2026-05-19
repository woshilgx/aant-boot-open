package vip.angryant.project.ossV2.service;

import com.baomidou.mybatisplus.extension.service.IService;
import vip.angryant.project.ossV2.entity.OssV2ObjectReference;

import java.util.List;

/**
 * 文件引用关系服务接口
 *
 * @author lgx
 * @date 2025-01-25
 */
public interface IOssV2ObjectReferenceService extends IService<OssV2ObjectReference> {

    /**
     * 创建引用关系
     *
     * @param objectId 文件ID
     * @param bizTable 业务表名
     * @param bizId 业务数据ID
     * @param bizField 业务字段名
     * @param refType 引用类型：FORMAL/TEMP
     */
    void createReference(String objectId, String bizTable, String bizId,
                         String bizField, String refType);

    /**
     * 批量创建引用关系
     *
     * @param objectIds 文件ID列表
     * @param bizTable 业务表名
     * @param bizId 业务数据ID
     * @param bizField 业务字段名
     * @param refType 引用类型
     */
    void batchCreateReferences(List<String> objectIds, String bizTable, String bizId,
                               String bizField, String refType);

    /**
     * 删除业务数据的引用关系
     * - 删除引用记录
     * - 更新文件引用计数
     * - 返回无引用的文件ID列表（可物理删除）
     *
     * @param bizTable 业务表名
     * @param bizId 业务数据ID
     * @return 无引用的文件ID列表
     */
    List<String> removeReferences(String bizTable, String bizId);

    /**
     * 删除单个引用关系
     *
     * @param objectId 文件ID
     * @param bizTable 业务表名
     * @param bizId 业务数据ID
     */
    void removeReference(String objectId, String bizTable, String bizId);

    /**
     * 检查是否可被所有者删除
     *
     * @param objectId 文件ID
     * @return 是否可删除
     */
    boolean canOwnerDelete(String objectId);

    /**
     * 获取文件的所有引用
     *
     * @param objectId 文件ID
     * @return 引用关系列表
     */
    List<OssV2ObjectReference> getReferences(String objectId);

    /**
     * 检查引用是否存在
     *
     * @param objectId 文件ID
     * @param bizTable 业务表名
     * @param bizId 业务数据ID
     * @return 是否存在
     */
    boolean checkExists(String objectId, String bizTable, String bizId);

    /**
     * 更新文件引用计数
     *
     * @param objectId 文件ID
     * @param delta 变化量（+1 或 -1）
     */
    void updateRefCount(String objectId, int delta);

    /**
     * 查询业务数据的所有引用关系（包含文件详情）
     *
     * @param bizTable 业务表名
     * @param bizId 业务数据ID
     * @return 引用关系列表（包含文件信息）
     */
    List<OssV2ObjectReference> queryReferencesByBiz(String bizTable, String bizId);
}
