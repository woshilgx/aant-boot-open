package vip.angryant.project.ossV2.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.angryant.common.exception.CustomException;
import vip.angryant.common.utils.IdUtils;
import vip.angryant.common.utils.SecurityUtils;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.project.ossV2.constants.OssV2Constants;
import vip.angryant.project.ossV2.entity.OssV2Folder;
import vip.angryant.project.ossV2.entity.OssV2Object;
import vip.angryant.project.ossV2.enums.FolderType;
import vip.angryant.project.ossV2.mapper.OssV2FolderMapper;
import vip.angryant.project.ossV2.mapper.OssV2ObjectMapper;
import vip.angryant.project.ossV2.service.IOssV2FolderService;
import vip.angryant.project.ossV2.vo.OssV2FolderVO;
import vip.angryant.project.ossV2.vo.TreeVO;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 文件夹服务实现
 *
 * @author lgx
 * @date 2025-01-25
 */
@Slf4j
@Service
public class OssV2FolderServiceImpl extends ServiceImpl<OssV2FolderMapper, OssV2Folder>
        implements IOssV2FolderService {

    @Autowired
    private OssV2FolderMapper folderMapper;

    @Autowired
    private OssV2ObjectMapper objectMapper;

    @Override
    public OssV2Folder getDefaultFolder(String userId) {
        try {
            QueryWrapper<OssV2Folder> wrapper = new QueryWrapper<>();
            wrapper.eq("user_id", userId)
                    .eq("folder_type", FolderType.DEFAULT.getCode())
                    .eq("del_flag", "0");

            OssV2Folder folder = folderMapper.selectOne(wrapper);

            // 如果默认文件夹不存在，自动创建
            if (folder == null) {
                log.info("默认文件夹不存在，自动创建: userId={}", userId);
                folder = createDefaultFolder(userId);
            }

            return folder;

        } catch (Exception e) {
            log.error("获取默认文件夹失败: userId={}", userId, e);
            return null;
        }
    }

    /**
     * 创建默认文件夹
     */
    @Transactional(rollbackFor = Exception.class)
    public OssV2Folder createDefaultFolder(String userId) {
        try {
            OssV2Folder folder = new OssV2Folder();
            folder.setId(IdUtils.fastUUID());
            folder.setFolderName("默认文件夹");
            folder.setParentId("0");
            folder.setUserId(userId);
            folder.setFolderType(FolderType.DEFAULT.getCode());
            folder.setPath("/默认文件夹");
            folder.setSortOrder(0);
            folder.setCreateTime(new java.util.Date());

            folderMapper.insert(folder);

            log.info("默认文件夹创建成功: userId={}, folderId={}", userId, folder.getId());
            return folder;

        } catch (Exception e) {
            log.error("创建默认文件夹失败: userId={}", userId, e);
            throw new CustomException("创建默认文件夹失败");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OssV2Folder createFolder(String folderName, String parentId, String remark, Integer sortOrder, String userId) {
        // 1. 验证父文件夹
        if (!OssV2Constants.ROOT_FOLDER_ID.equals(parentId)) {
            OssV2Folder parentFolder = folderMapper.selectById(parentId);
            if (parentFolder == null || !parentFolder.getUserId().equals(userId)) {
                throw new CustomException("无权创建：只能创建自己账号下的文件");
            }
        }

        // 2. 创建文件夹
        OssV2Folder folder = new OssV2Folder();
        folder.setId(IdUtils.fastUUID());
        folder.setFolderName(folderName);
        folder.setParentId(parentId);
        folder.setUserId(userId);
        folder.setFolderType(FolderType.CUSTOM.getCode());
        folder.setRemark(remark); // ✅ 设置备注
        folder.setSortOrder(sortOrder != null ? sortOrder : 0); // ✅ 设置排序，默认0
        folder.setCreateTime(new java.util.Date());

        // 3. 生成路径
        StringBuilder pathBuilder = new StringBuilder("/").append(folderName);
        if (!OssV2Constants.ROOT_FOLDER_ID.equals(parentId)) {
            OssV2Folder parentFolder = folderMapper.selectById(parentId);
            if (parentFolder != null && StringUtils.isNotBlank(parentFolder.getPath())) {
                pathBuilder.insert(0, parentFolder.getPath());
            }
        }
        folder.setPath(pathBuilder.toString());

        // ✅ 检查层级深度（最多5层）
        int folderDepth = calculateFolderDepth(folder.getPath());
        if (folderDepth > 5) {
            throw new CustomException("文件夹层级不能超过5层，当前层级：" + folderDepth);
        }

        folderMapper.insert(folder);

        // 4. 更新父路径
        updateFolderPath(folder.getId());

        log.info("文件夹创建成功: userId={}, folderName={}, sortOrder={}", userId, folderName, sortOrder);
        return folder;

    }

    @Override
    public List<OssV2FolderVO> getFolderTree(String userId) {
        try {
            // 1. 查询所有文件夹
            QueryWrapper<OssV2Folder> wrapper = new QueryWrapper<>();
            wrapper.eq("user_id", userId)
                    .eq("del_flag", "0")
                    .orderByAsc("sort_order");

            List<OssV2Folder> folders = folderMapper.selectList(wrapper);

            // 2. 转换为VO
            List<OssV2FolderVO> folderVOs = folders.stream()
                    .map(this::convertToVO)
                    .collect(Collectors.toList());

            // 3. 构建树形结构
            return buildTree(folderVOs, "0");

        } catch (Exception e) {
            log.error("获取文件夹树失败: userId={}", userId, e);
            return new ArrayList<>();
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteFolder(String folderId, String userId) {

        OssV2Folder folder = folderMapper.selectById(folderId);
        if (folder == null) {
            throw new CustomException("文件夹不存在");
        }

        // 检查权限
        if (!folder.getUserId().equals(userId)) {
            throw new CustomException("无权删除该文件夹");
        }

        // 检查是否有子文件夹
        QueryWrapper<OssV2Folder> childWrapper = new QueryWrapper<>();
        childWrapper.eq("parent_id", folderId)
                .eq("del_flag", "0");
        long childCount = folderMapper.selectCount(childWrapper);
        if (childCount > 0) {
            throw new CustomException("文件夹下有子文件夹，无法删除");
        }

        // 检查是否有文件
        QueryWrapper<OssV2Object> objectWrapper =
                new QueryWrapper<>();
        objectWrapper.eq("folder_id", folderId)
                .eq("del_flag", "0");
        long fileCount = objectMapper.selectCount(objectWrapper);
        if (fileCount > 0) {
            throw new CustomException("文件夹下有文件，无法删除");
        }

        folderMapper.deleteById(folderId);

        log.info("文件夹删除成功: folderId={}", folderId);

    }

    @Override
    public Integer getFileCount(String folderId) {
        // ✅ 简化实现：直接返回0，不查询数据库（性能优化）
        return 0;
    }

    @Override
    public void updateFolderPath(String folderId) {
        try {
            OssV2Folder folder = folderMapper.selectById(folderId);
            if (folder == null) {
                return;
            }

            // 生成完整路径
            StringBuilder pathBuilder = new StringBuilder();
            pathBuilder.append("/").append(folder.getFolderName());

            String currentParentId = folder.getParentId();
            while (!OssV2Constants.ROOT_FOLDER_ID.equals(currentParentId)) {
                OssV2Folder parentFolder = folderMapper.selectById(currentParentId);
                if (parentFolder == null) {
                    break;
                }
                pathBuilder.insert(0, "/" + parentFolder.getFolderName());
                currentParentId = parentFolder.getParentId();
            }

            folder.setPath(pathBuilder.toString());
            folderMapper.updateById(folder);

        } catch (Exception e) {
            log.error("更新文件夹路径失败: folderId={}", folderId, e);
        }
    }

    @Override
    public List<TreeVO> getTreeWithUsers(String userId, boolean isAdmin) {
        List<TreeVO> result = new ArrayList<>();

        try {
            if (isAdmin) {
                // 1. 管理员：查询所有用户的文件夹树
                List<OssV2Folder> userFolders = getUsersWithNames();

                // 2. 为每个用户构建文件夹树
                for (OssV2Folder userFolder : userFolders) {
                    String uid = userFolder.getUserId();
                    String userName = userFolder.getUserName();

                    // ✅ 跳过用户名为空的记录（数据异常）
                    if (StringUtils.isBlank(userName)) {
                        log.warn("跳过用户名为空的记录: userId={}", uid);
                        continue;
                    }

                    TreeVO userNode = buildUserTree(uid, userName);
                    if (userNode != null) {
                        result.add(userNode);
                    }
                }
            } else {
                // ✅ 普通用户：直接从 SecurityUtils 获取当前登录用户名
                String currentUserName = SecurityUtils.getUsername();
                TreeVO userNode = buildUserTree(userId, currentUserName);

                if (userNode != null) {
                    result.add(userNode);
                }
            }

        } catch (Exception e) {
            log.error("获取混合树失败: userId={}, isAdmin={}", userId, isAdmin, e);
        }

        return result;
    }

    // ========== 私有方法 ==========

    /**
     * 查询所有有文件的用户及其用户名（使用 LEFT JOIN）
     *
     * @return 用户文件夹列表（包含 userName）
     */
    private List<OssV2Folder> getUsersWithNames() {
        return folderMapper.selectUsersWithNames();
    }

    /**
     * 转换为VO
     */
    private OssV2FolderVO convertToVO(OssV2Folder folder) {
        OssV2FolderVO vo = new OssV2FolderVO();
        vo.setId(folder.getId());
        vo.setFolderName(folder.getFolderName());
        vo.setParentId(folder.getParentId());
        vo.setUserId(folder.getUserId());
        vo.setFolderType(folder.getFolderType());
        vo.setPath(folder.getPath());
        vo.setSortOrder(folder.getSortOrder());
        vo.setIcon(folder.getIcon());
        vo.setRemark(folder.getRemark());
        vo.setCreateTime(folder.getCreateTime());
        vo.setUpdateTime(folder.getUpdateTime());

        // ✅ 不查询文件数量，固定设置为0（性能优化）
        vo.setFileCount(0);

        return vo;
    }

    /**
     * 构建树形结构
     */
    private List<OssV2FolderVO> buildTree(List<OssV2FolderVO> folders, String parentId) {
        List<OssV2FolderVO> tree = new ArrayList<>();

        for (OssV2FolderVO folder : folders) {
            if (parentId.equals(folder.getParentId())) {
                // 递归查找子节点
                List<OssV2FolderVO> children = buildTree(folders, folder.getId());
                folder.setChildren(children);
                tree.add(folder);
            }
        }

        return tree;
    }

    /**
     * 为指定用户构建树节点
     *
     * @param userId   用户ID
     * @param userName 用户名
     */
    private TreeVO buildUserTree(String userId, String userName) {
        try {
            // 1. 查询该用户的所有文件夹
            QueryWrapper<OssV2Folder> wrapper = new QueryWrapper<>();
            wrapper.eq("user_id", userId)
                    .eq("del_flag", "0")
                    .orderByAsc("sort_order");

            List<OssV2Folder> folders = folderMapper.selectList(wrapper);

            // ✅ 如果用户没有任何文件夹，自动创建默认文件夹
            if (folders.isEmpty()) {
                log.info("用户没有任何文件夹，自动创建默认文件夹: userId={}", userId);
                OssV2Folder defaultFolder = getDefaultFolder(userId);

                if (defaultFolder != null) {
                    // 重新查询文件夹列表
                    folders = folderMapper.selectList(wrapper);
                }

                // 如果创建失败仍然为空，返回用户节点（不包含文件夹）
                if (folders.isEmpty()) {
                    TreeVO userNode = new TreeVO();
                    userNode.setId("user-" + userId);
                    userNode.setLabel(userName);
                    userNode.setType("USER");
                    userNode.setUserId(userId);
                    userNode.setFileCount(0);
                    userNode.setChildren(new ArrayList<>());
                    log.warn("默认文件夹创建失败，返回空文件夹树: userId={}", userId);
                    return userNode;
                }
            }

            // 2. 构建用户节点
            TreeVO userNode = new TreeVO();
            userNode.setId("user-" + userId);
            userNode.setLabel(userName);
            userNode.setType("USER");
            userNode.setUserId(userId);
            userNode.setFileCount(0);  // ✅ 固定设置为0，不统计

            // 3. 构建文件夹树（只统计根文件夹）
            List<TreeVO> children = new ArrayList<>();
            for (OssV2Folder folder : folders) {
                if ("0".equals(folder.getParentId())) {
                    TreeVO folderNode = convertFolderToTreeVO(folder, folders);
                    children.add(folderNode);
                }
            }
            userNode.setChildren(children);

            return userNode;

        } catch (Exception e) {
            log.error("构建用户树失败: userId={}", userId, e);
            return null;
        }
    }

    /**
     * 将文件夹转换为TreeVO
     */
    private TreeVO convertFolderToTreeVO(OssV2Folder folder, List<OssV2Folder> allFolders) {
        TreeVO node = new TreeVO();
        node.setId(folder.getId());
        node.setLabel(folder.getFolderName());
        node.setType("FOLDER");
        node.setFolderId(folder.getId());
        node.setFolderType(folder.getFolderType()); // ✅ 设置文件夹类型
        node.setPath(folder.getPath()); // ✅ 设置文件夹路径
        node.setFileCount(0);  // ✅ 固定设置为0，不统计

        // 递归处理子文件夹
        List<TreeVO> children = new ArrayList<>();
        for (OssV2Folder child : allFolders) {
            if (folder.getId().equals(child.getParentId())) {
                children.add(convertFolderToTreeVO(child, allFolders));
            }
        }
        node.setChildren(children);

        return node;
    }

    /**
     * 获取用户名（临时实现，后续需要从用户服务获取）
     */
    // private String getUserName(String userId) {
    //     // TODO: 从用户服务获取用户名
    //     // 暂时返回用户ID
    //     return "用户" + userId;
    // }

    /**
     * 更新文件夹信息（完善版）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateFolder(String folderId, String folderName, String remark, Integer sortOrder, String userId) {
        try {
            OssV2Folder folder = folderMapper.selectById(folderId);

            // 验证文件夹存在
            if (folder == null) {
                throw new CustomException("文件夹不存在");
            }

            // 验证权限
            if (!folder.getUserId().equals(userId)) {
                throw new CustomException("无权修改该文件夹");
            }

            // 默认文件夹不允许修改
            if (FolderType.DEFAULT.getCode().equals(folder.getFolderType())) {
                throw new CustomException("默认文件夹不允许修改");
            }

            // ✅ 更新文件夹信息（包含备注和排序）
            folder.setFolderName(folderName);
            folder.setRemark(remark);
            folder.setSortOrder(sortOrder != null ? sortOrder : 0);
            folder.setUpdateTime(new java.util.Date());

            folderMapper.updateById(folder);

            // 更新路径
            updateFolderPath(folderId);

            log.info("文件夹修改成功: folderId={}, folderName={}, sortOrder={}", folderId, folderName, sortOrder);

        } catch (Exception e) {
            log.error("修改文件夹失败: folderId={}", folderId, e);
            throw new CustomException("修改文件夹失败");
        }
    }

    /**
     * 获取文件夹详情
     */
    @Override
    public OssV2Folder getFolderInfo(String folderId) {
        return folderMapper.selectById(folderId);
    }

    /**
     * 检查文件夹是否可删除
     */
    @Override
    public boolean checkFolderDeletable(String folderId) {
        try {
            // 检查是否有子文件夹
            QueryWrapper<OssV2Folder> childWrapper = new QueryWrapper<>();
            childWrapper.eq("parent_id", folderId).eq("del_flag", "0");
            long childCount = folderMapper.selectCount(childWrapper);
            if (childCount > 0) {
                return false;
            }

            // 检查是否有文件
            QueryWrapper<vip.angryant.project.ossV2.entity.OssV2Object> objectWrapper = new QueryWrapper<>();
            objectWrapper.eq("folder_id", folderId).eq("del_flag", "0");
            long fileCount = objectMapper.selectCount(objectWrapper);
            return fileCount == 0;

        } catch (Exception e) {
            log.error("检查文件夹可删除性失败: folderId={}", folderId, e);
            return false;
        }
    }

    /**
     * 计算文件夹层级深度
     *
     * @param path 文件夹路径（例如：/默认文件夹/员工合同/IT部门）
     * @return 层级深度
     */
    private int calculateFolderDepth(String path) {
        if (StringUtils.isBlank(path)) {
            return 0;
        }
        // 路径格式：/文件夹名/文件夹名/...
        // 层级 = path.split("/").length - 1（第一个是空字符串）
        String[] parts = path.split("/");
        return parts.length - 1;
    }
}
