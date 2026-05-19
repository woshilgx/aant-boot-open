package vip.angryant.project.ossV2.service;

import com.baomidou.mybatisplus.extension.service.IService;
import vip.angryant.project.ossV2.entity.OssV2Folder;
import vip.angryant.project.ossV2.vo.OssV2FolderVO;
import vip.angryant.project.ossV2.vo.TreeVO;

import java.util.List;

/**
 * 文件夹服务接口
 *
 * @author lgx
 * @date 2025-01-25
 */
public interface IOssV2FolderService extends IService<OssV2Folder> {

    /**
     * 获取用户的默认文件夹
     *
     * @param userId 用户ID
     * @return 默认文件夹
     */
    OssV2Folder getDefaultFolder(String userId);

    /**
     * 创建文件夹（完善版：支持备注和排序）
     *
     * @param folderName 文件夹名称
     * @param parentId 父文件夹ID
     * @param remark 备注
     * @param sortOrder 排序序号
     * @param userId 用户ID
     * @return 文件夹
     */
    OssV2Folder createFolder(String folderName, String parentId, String remark, Integer sortOrder, String userId);

    /**
     * 获取文件夹树
     *
     * @param userId 用户ID
     * @return 文件夹树
     */
    List<OssV2FolderVO> getFolderTree(String userId);

    /**
     * 删除文件夹
     *
     * @param folderId 文件夹ID
     * @param userId 用户ID
     */
    void deleteFolder(String folderId, String userId);

    /**
     * 更新文件夹信息（完善版：支持备注和排序）
     *
     * @param folderId 文件夹ID
     * @param folderName 新文件夹名称
     * @param remark 备注
     * @param sortOrder 排序序号
     * @param userId 用户ID
     */
    void updateFolder(String folderId, String folderName, String remark, Integer sortOrder, String userId);

    /**
     * 获取文件夹详情
     *
     * @param folderId 文件夹ID
     * @return 文件夹信息
     */
    OssV2Folder getFolderInfo(String folderId);

    /**
     * 检查文件夹是否可删除
     *
     * @param folderId 文件夹ID
     * @return true-可删除，false-不可删除
     */
    boolean checkFolderDeletable(String folderId);

    /**
     * 获取文件夹下的文件数量
     *
     * @param folderId 文件夹ID
     * @return 文件数量
     */
    Integer getFileCount(String folderId);

    /**
     * 更新文件夹路径
     *
     * @param folderId 文件夹ID
     */
    void updateFolderPath(String folderId);

    /**
     * 获取用户+文件夹混合树
     * 管理员返回所有用户的文件夹树，普通用户只返回自己的文件夹树
     *
     * @param userId 当前用户ID
     * @param isAdmin 是否为管理员
     * @return 混合树结构
     */
    List<TreeVO> getTreeWithUsers(String userId, boolean isAdmin);
}
