package vip.angryant.project.ossV2.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import vip.angryant.common.utils.SecurityUtils;
import vip.angryant.common.utils.PropertiesUtil;
import vip.angryant.framework.aspectj.lang.annotation.Log;
import vip.angryant.framework.aspectj.lang.enums.BusinessType;
import vip.angryant.framework.mybatisplus.util.QueryUtil;
import vip.angryant.framework.web.controller.BaseController;
import vip.angryant.framework.web.entity.AjaxResult;
import vip.angryant.framework.web.page.TableDataInfo;
import vip.angryant.framework.web.page.TableSupport;
import vip.angryant.project.ossV2.entity.OssV2Folder;
import vip.angryant.project.ossV2.service.IOssV2FolderService;
import vip.angryant.project.ossV2.vo.OssV2FolderVO;
import vip.angryant.project.ossV2.vo.TreeVO;

import java.util.List;
import java.util.Map;

/**
 * 文件夹控制器
 *
 * @author lgx
 * @date 2025-01-25
 */
@Slf4j
@RestController
@RequestMapping("/ossV2/folder")
@Api(tags = "ossV2-文件夹管理")
public class OssV2FolderController extends BaseController {

    @Autowired
    private IOssV2FolderService folderService;

    /**
     * 创建文件夹（完善版）
     */
    @PostMapping("/create")
    @ApiOperation("创建文件夹")
    @Log(title = "文件夹创建", businessType = BusinessType.INSERT)
    public AjaxResult create(@RequestParam String folderName,
                             @RequestParam(defaultValue = "0") String parentId,
                             @RequestParam(required = false) String remark,
                             @RequestParam(required = false) Integer sortOrder) {
        if (PropertiesUtil.get("demo.enabled", Boolean.class, false)) {
            return AjaxResult.error("演示环境，不允许操作");
        }
        try {
            String userId = SecurityUtils.getUserId();
            OssV2Folder folder = folderService.createFolder(folderName, parentId, remark, sortOrder, userId);

            return AjaxResult.success("创建成功", folder);

        } catch (Exception e) {
            log.error("创建文件夹失败", e);
            return AjaxResult.error("创建失败：" + e.getMessage());
        }
    }

    /**
     * 查询文件夹列表（分页）
     */
    @GetMapping("/page")
    @ApiOperation("查询文件夹列表")
    public TableDataInfo page(OssV2Folder ossV2Folder) {
        // 只查询当前用户的文件夹
        ossV2Folder.setUserId(SecurityUtils.getUserId());

        QueryWrapper<OssV2Folder> queryWrapper = QueryUtil.buildWrapper(ossV2Folder);
        Page<OssV2Folder> page = new Page<>();
        TableSupport.initRequestPage(OssV2Folder.class, page);
        IPage<OssV2Folder> pages = folderService.page(page, queryWrapper);

        return getDataTable(pages);
    }

    /**
     * 删除文件夹
     */
    @DeleteMapping("/{folderId}")
    @ApiOperation("删除文件夹")
    @Log(title = "文件夹删除", businessType = BusinessType.DELETE)
    @RequestMapping(value = "/delete", method = RequestMethod.POST)
    public AjaxResult delete(@RequestBody Map<String, String[]> requestMap) {
        if (PropertiesUtil.get("demo.enabled", Boolean.class, false)) {
            return AjaxResult.error("演示环境，不允许操作");
        }
        try {
            String[] idsArr = requestMap.get("folderId");

            String userId = SecurityUtils.getUserId();
            folderService.deleteFolder(idsArr[0], userId);

            return AjaxResult.success("删除成功");

        } catch (Exception e) {
            log.error("删除文件夹失败", e);
            return AjaxResult.error("删除失败：" + e.getMessage());
        }
    }

    /**
     * 获取文件夹详情
     */
    @GetMapping("/{folderId}")
    @ApiOperation("获取文件夹详情")
    public AjaxResult getInfo(@PathVariable String folderId) {
        try {
            String userId = SecurityUtils.getUserId();
            OssV2Folder folder = folderService.getFolderInfo(folderId);

            // 验证权限
            if (folder == null || !folder.getUserId().equals(userId)) {
                return AjaxResult.error("文件夹不存在或无权访问");
            }

            return AjaxResult.success(folder);

        } catch (Exception e) {
            log.error("获取文件夹详情失败", e);
            return AjaxResult.error("获取失败：" + e.getMessage());
        }
    }

    /**
     * 修改文件夹（完善版）
     */
    @PutMapping("/{folderId}")
    @ApiOperation("修改文件夹")
    @Log(title = "文件夹修改", businessType = BusinessType.UPDATE)
    public AjaxResult update(@PathVariable String folderId,
                             @RequestParam String folderName,
                             @RequestParam(required = false) String remark,
                             @RequestParam(required = false) Integer sortOrder) {
        if (PropertiesUtil.get("demo.enabled", Boolean.class, false)) {
            return AjaxResult.error("演示环境，不允许操作");
        }
        try {
            String userId = SecurityUtils.getUserId();
            folderService.updateFolder(folderId, folderName, remark, sortOrder, userId);

            return AjaxResult.success("修改成功");

        } catch (Exception e) {
            log.error("修改文件夹失败", e);
            return AjaxResult.error("修改失败：" + e.getMessage());
        }
    }

    /**
     * 检查文件夹是否可删除
     */
    @GetMapping("/{folderId}/checkDeletable")
    @ApiOperation("检查文件夹是否可删除")
    public AjaxResult checkDeletable(@PathVariable String folderId) {
        try {
            boolean deletable = folderService.checkFolderDeletable(folderId);

            return AjaxResult.success(deletable);

        } catch (Exception e) {
            log.error("检查失败", e);
            return AjaxResult.error("检查失败：" + e.getMessage());
        }
    }

    /**
     * 获取文件夹下的文件数量
     */
    @GetMapping("/{folderId}/getFileCount")
    @ApiOperation("获取文件夹下的文件数量")
    public AjaxResult getFileCount(@PathVariable String folderId) {
        try {
            Integer count = folderService.getFileCount(folderId);

            return AjaxResult.success(count);

        } catch (Exception e) {
            log.error("获取文件数量失败", e);
            return AjaxResult.error("获取失败：" + e.getMessage());
        }
    }

    /**
     * 获取用户+文件夹混合树
     * 管理员返回所有用户的文件夹树，普通用户只返回自己的文件夹树
     */
    @GetMapping("/getOssV2FolderTreeWithUsers")
    @ApiOperation("获取用户+文件夹混合树")
    public AjaxResult getOssV2FolderTreeWithUsers() {
        try {
            String userId = SecurityUtils.getUserId();
            boolean isAdmin = SecurityUtils.isAdmin(userId);

            List<TreeVO> tree = folderService.getTreeWithUsers(userId, isAdmin);

            return AjaxResult.success(tree);

        } catch (Exception e) {
            log.error("获取混合树失败", e);
            return AjaxResult.error("获取失败：" + e.getMessage());
        }
    }

    /**
     * 获取文件夹树（文件库使用）
     */
    @GetMapping("/tree")
    @ApiOperation("获取文件夹树")
    public AjaxResult tree() {
        try {
            String userId = SecurityUtils.getUserId();
            List<OssV2FolderVO> tree = folderService.getFolderTree(userId);

            return AjaxResult.success(tree);

        } catch (Exception e) {
            log.error("获取文件夹树失败", e);
            return AjaxResult.error("获取失败：" + e.getMessage());
        }
    }


    /**
     * 获取文件夹树（组件使用）
     */
    @GetMapping("/getMyTree")
    @ApiOperation("获取我的文件夹树")
    public AjaxResult getMyTree() {
        try {
            String userId = SecurityUtils.getUserId();
            List<TreeVO> tree = folderService.getTreeWithUsers(userId, false);

            return AjaxResult.success(tree);

        } catch (Exception e) {
            log.error("获取文件夹树失败", e);
            return AjaxResult.error("获取失败：" + e.getMessage());
        }
    }
}
