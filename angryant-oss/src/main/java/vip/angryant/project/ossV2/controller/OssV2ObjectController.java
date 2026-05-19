package vip.angryant.project.ossV2.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import vip.angryant.common.utils.SecurityUtils;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.framework.aspectj.lang.annotation.Log;
import vip.angryant.framework.aspectj.lang.enums.BusinessType;
import vip.angryant.framework.mybatisplus.util.QueryUtil;
import vip.angryant.common.utils.PropertiesUtil;
import vip.angryant.framework.web.controller.BaseController;
import vip.angryant.framework.web.entity.AjaxResult;
import vip.angryant.framework.web.page.TableDataInfo;
import vip.angryant.framework.web.page.TableSupport;
import vip.angryant.project.ossV2.config.OssV2ConfigHelper;
import vip.angryant.project.ossV2.constants.OssV2FileTypes;
import vip.angryant.project.ossV2.entity.OssV2Folder;
import vip.angryant.project.ossV2.entity.OssV2Object;
import vip.angryant.project.ossV2.enums.AccessLevel;
import vip.angryant.project.ossV2.service.IOssV2FolderService;
import vip.angryant.project.ossV2.service.IOssV2ObjectService;
import vip.angryant.project.ossV2.vo.OssV2ObjectVO;

import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 文件对象控制器
 *
 * @author lgx
 * @date 2025-01-25
 */
@Slf4j
@RestController
@RequestMapping("/ossV2/object")
@Api(tags = "ossV2-文件对象管理")
public class OssV2ObjectController extends BaseController {

    @Autowired
    private IOssV2ObjectService objectService;

    @Autowired
    private IOssV2FolderService folderService;

    @Autowired
    private OssV2ConfigHelper configHelper;


    /**
     * 查询文件列表（分页）
     *
     * @param ossV2Object 查询条件
     * @param fileTypeGroup 文件类型组（可选）：image/document/video/audio/archive
     * @return 文件列表
     */
    @PreAuthorize("@ss.hasPermi('ossV2:object:list')")
    @GetMapping("/page")
    @ApiOperation("查询文件列表")
    public TableDataInfo page(
            OssV2Object ossV2Object,
            @RequestParam(value = "fileTypeGroup", required = false) String fileTypeGroup) {

        String currentUserId = SecurityUtils.getUserId();
        boolean isAdmin = SecurityUtils.isAdmin(currentUserId);

        Page<OssV2Object> page = new Page<>();
        TableSupport.initRequestPage(OssV2Object.class, page);

        QueryWrapper<OssV2Object> queryWrapper;

        if (isAdmin) {
            // ✅ 管理员：使用前端传递的 userId 和 folderId
            queryWrapper = QueryUtil.buildWrapper(ossV2Object);
        } else {
            // ✅ 普通用户：强制限制只能查询自己的文件
            ossV2Object.setUserId(currentUserId);
            queryWrapper = QueryUtil.buildWrapper(ossV2Object);
        }

        // ✅ 处理文件类型组查询
        queryWrapper = buildFileTypeQuery(queryWrapper, ossV2Object.getFileType(), fileTypeGroup);

        IPage<OssV2Object> pages = objectService.selectOssV2ObjectPage(page, queryWrapper);
        return getDataTable(pages);
    }

    /**
     * 查询当前登录用户的文件列表（分页）
     * 专用于个人文件选择场景，强制只返回当前用户的文件，即使用户是管理员也只能看到自己的文件
     *
     * @param ossV2Object 查询条件
     * @param fileTypeGroup 文件类型组（可选）：image/document/video/audio/archive
     * @return 文件列表
     */
    @PreAuthorize("@ss.hasPermi('ossV2:object:list')")
    @GetMapping("/myFiles")
    @ApiOperation("查询当前登录用户的文件列表")
    public TableDataInfo myFiles(
            OssV2Object ossV2Object,
            @RequestParam(value = "fileTypeGroup", required = false) String fileTypeGroup) {

        // 获取当前登录用户ID
        String currentUserId = SecurityUtils.getUserId();

        // ✅ 强制限制：只能查询自己的文件（即使用户是管理员）
        ossV2Object.setUserId(currentUserId);

        Page<OssV2Object> page = new Page<>();
        TableSupport.initRequestPage(OssV2Object.class, page);

        QueryWrapper<OssV2Object> queryWrapper = QueryUtil.buildWrapper(ossV2Object);

        // ✅ 新增：过滤掉被所有者删除的文件
        queryWrapper.eq("deleted_owner", 0);

        // ✅ 处理文件类型组查询
        queryWrapper = buildFileTypeQuery(queryWrapper, ossV2Object.getFileType(), fileTypeGroup);

        IPage<OssV2Object> pages = objectService.selectOssV2ObjectPage(page, queryWrapper);

        return getDataTable(pages);
    }

    /**
     * 根据文件ID列表获取文件信息
     * 用于组件初始化时显示已选文件
     *
     * @param objectIds 文件ID列表（逗号分隔）
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @return 文件列表
     */
    @GetMapping("/listByIds")
    @ApiOperation("根据文件ID列表获取文件信息")
    public AjaxResult listByIds(
            @RequestParam("objectIds") String objectIds,
            @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        try {
            String userId = SecurityUtils.getUserId();
            if (StringUtils.isEmpty(objectIds)) {
                return AjaxResult.error("文件ID不能为空");
            }

            String[] objectIdArray = objectIds.split(",");
            if (objectIdArray.length == 0) {
                return AjaxResult.error("文件ID不能为空");
            }

            // 查询文件列表
            List<OssV2Object> objects = objectService.listByIds(java.util.Arrays.asList(objectIdArray));

            // 返回分页格式（保持和前端一致）
            Map<String, Object> result = new HashMap<>();
            result.put("rows", objects);
            result.put("total", objects.size());

            log.info("根据ID列表查询文件: userId={}, 请求ID数量={}, 实际返回数量={}",
                userId, objectIdArray.length, objects.size());

            return AjaxResult.success(result);

        } catch (Exception e) {
            log.error("获取文件信息失败", e);
            return AjaxResult.error("获取文件信息失败");
        }
    }

    /**
     * 上传文件到默认文件夹
     */
    @PostMapping("/upload/default-folder")
    @ApiOperation("上传文件到默认文件夹")
    @Log(title = "文件上传", businessType = BusinessType.INSERT)
    public AjaxResult uploadToDefaultFolder(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "accessLevel", defaultValue = "PRIVATE") String accessLevel) {
        if (PropertiesUtil.get("demo.enabled", Boolean.class, false)) {
            return AjaxResult.error("演示环境，不允许操作");
        }
        try {
            // 验证文件
            if (file == null || file.isEmpty()) {
                return AjaxResult.error("请选择要上传的文件");
            }

            // ✅ 验证文件大小（从配置读取）
            long maxSizeBytes = configHelper.getMaxFileSize() * 1024 * 1024;  // MB 转字节
            if (file.getSize() > maxSizeBytes) {
                return AjaxResult.error("上传文件大小不能超过 " + configHelper.getMaxFileSize() + "MB");
            }

            String userId = SecurityUtils.getUserId();
            String originalFileName = file.getOriginalFilename();
            OssV2Object result = objectService.uploadToDefaultFolder(file, userId, accessLevel);

            // 构建返回数据
            Map<String, Object> data = new HashMap<>();
            data.put("objectId", result.getId());
            data.put("fileName", result.getFileName());
            data.put("originalFileName", originalFileName); // 原始文件名
            data.put("fileRenamed", !originalFileName.equals(result.getFileName())); // 文件是否被重命名
            data.put("fileSize", result.getFileSize());
            data.put("fileType", result.getFileType());
            data.put("accessLevel", result.getAccessLevel());

            // 根据访问级别返回不同信息
            if (AccessLevel.PUBLIC.getCode().equals(accessLevel)) {
                data.put("fileUrl", objectService.getAccessUrl(result.getId()));
                data.put("needToken", false);
            } else {
                data.put("fileUrl", null);
                data.put("needToken", true);
            }

            return AjaxResult.success("上传成功", data);

        } catch (Exception e) {
            log.error("文件上传失败", e);
            return AjaxResult.error("上传失败：" + e.getMessage());
        }
    }

    /**
     * 上传文件到指定文件夹
     */
    @PostMapping("/upload/{folderId}")
    @ApiOperation("上传文件到指定文件夹")
    @Log(title = "文件上传", businessType = BusinessType.INSERT)
    public AjaxResult uploadToFolder(
            @RequestParam("file") MultipartFile file,
            @PathVariable String folderId,
            @RequestParam(value = "accessLevel", defaultValue = "PRIVATE") String accessLevel) {
        if (PropertiesUtil.get("demo.enabled", Boolean.class, false)) {
            return AjaxResult.error("演示环境，不允许操作");
        }
        try {
            if (file == null || file.isEmpty()) {
                return AjaxResult.error("请选择要上传的文件");
            }

            // ✅ 验证文件大小（从配置读取）
            long maxSizeBytes = configHelper.getMaxFileSize() * 1024 * 1024;  // MB 转字节
            if (file.getSize() > maxSizeBytes) {
                return AjaxResult.error("上传文件大小不能超过 " + configHelper.getMaxFileSize() + "MB");
            }

            String userId = SecurityUtils.getUserId();
            String originalFileName = file.getOriginalFilename();
            OssV2Object result = objectService.uploadToFolder(file, folderId, userId, accessLevel);

            Map<String, Object> data = new HashMap<>();
            data.put("objectId", result.getId());
            data.put("fileName", result.getFileName());
            data.put("originalFileName", originalFileName); // 原始文件名
            data.put("fileRenamed", !originalFileName.equals(result.getFileName())); // 文件是否被重命名
            data.put("folderId", result.getFolderId());

            return AjaxResult.success("上传成功", data);

        } catch (Exception e) {
            log.error("文件上传失败", e);
            return AjaxResult.error("上传失败：" + e.getMessage());
        }
    }

    /**
     * 上传文件并建立引用关系
     */
    @PostMapping("/upload/with-reference")
    @ApiOperation("上传文件并建立引用关系")
    @Log(title = "文件上传", businessType = BusinessType.INSERT)
    public AjaxResult uploadWithReference(
            @RequestParam("file") MultipartFile file,
            @RequestParam("bizTable") String bizTable,
            @RequestParam(value = "bizId", required = false) String bizId,
            @RequestParam("bizField") String bizField) {
        if (PropertiesUtil.get("demo.enabled", Boolean.class, false)) {
            return AjaxResult.error("演示环境，不允许操作");
        }
        try {
            if (file == null || file.isEmpty()) {
                return AjaxResult.error("请选择要上传的文件");
            }

            OssV2Object result = objectService.uploadWithReference(file, bizTable, bizId, bizField,null);

            Map<String, Object> data = new HashMap<>();
            data.put("objectId", result.getId());
            data.put("fileName", result.getFileName());
            data.put("refCreated", StringUtils.isNotBlank(bizId));

            return AjaxResult.success("上传成功", data);

        } catch (Exception e) {
            log.error("文件上传失败", e);
            return AjaxResult.error("上传失败：" + e.getMessage());
        }
    }

    /**
     * 检查文件是否存在（秒传检查）
     */
    @PostMapping("/check-exists")
    @ApiOperation("检查文件是否存在（秒传检查）")
    public AjaxResult checkFileExists(
            @RequestParam("md5Hash") String md5Hash,
            @RequestParam("fileName") String fileName,
            @RequestParam(value = "folderId", required = false) String folderId) {
        try {
            String userId = SecurityUtils.getUserId();

            // ✅ 修复：如果 folderId 为空，获取默认文件夹ID
            String targetFolderId = folderId;
            if (StringUtils.isBlank(targetFolderId)) {
                OssV2Folder defaultFolder = folderService.getDefaultFolder(userId);
                if (defaultFolder != null) {
                    targetFolderId = defaultFolder.getId();
                    log.info("秒传检查使用默认文件夹: userId={}, folderId={}", userId, targetFolderId);
                }
            }

            OssV2Object existingObject = objectService.checkFileExists(md5Hash, fileName, targetFolderId, userId);

            Map<String, Object> result = new HashMap<>();
            if (existingObject != null) {
                // 文件存在，生成唯一的文件名（避免重复）
                // ✅ 使用处理后的 targetFolderId 生成唯一文件名
                String suggestedFileName = objectService.generateUniqueFileName(userId, targetFolderId, fileName);

                result.put("exists", true);
                result.put("objectId", existingObject.getId());
                result.put("fileName", existingObject.getFileName());
                result.put("suggestedFileName", suggestedFileName);  // 建议的新文件名
                result.put("fileSize", existingObject.getFileSize());
                result.put("uploadTime", existingObject.getCreateTime());
                result.put("canFastUpload", true);
            } else {
                result.put("exists", false);
                result.put("canFastUpload", false);
            }

            return AjaxResult.success(result);

        } catch (Exception e) {
            log.error("检查文件是否存在失败", e);
            return AjaxResult.error("检查失败：" + e.getMessage());
        }
    }

    /**
     * 秒传：使用已存在的文件
     */
    @PostMapping("/fast-upload")
    @ApiOperation("秒传")
    @Log(title = "文件秒传", businessType = BusinessType.INSERT)
    public AjaxResult fastUpload(
            @RequestParam("existingObjectId") String existingObjectId,
            @RequestParam("fileName") String fileName,
            @RequestParam(value = "folderId", required = false) String folderId,
            @RequestParam(value = "accessLevel", defaultValue = "PRIVATE") String accessLevel) {
        if (PropertiesUtil.get("demo.enabled", Boolean.class, false)) {
            return AjaxResult.error("演示环境，不允许操作");
        }
        try {
            String userId = SecurityUtils.getUserId();

            // 获取原文件对象
            OssV2Object existingObject = objectService.getById(existingObjectId);
            if (existingObject == null) {
                return AjaxResult.error("原文件不存在");
            }

            // 执行秒传
            OssV2Object newObject = objectService.fastUpload(
                    existingObject, fileName, folderId, userId, accessLevel);

            Map<String, Object> data = new HashMap<>();
            data.put("objectId", newObject.getId());
            data.put("fileName", newObject.getFileName());
            data.put("fileSize", newObject.getFileSize());
            data.put("fastUpload", true);

            return AjaxResult.success("秒传成功", data);

        } catch (Exception e) {
            log.error("秒传失败", e);
            return AjaxResult.error("秒传失败：" + e.getMessage());
        }
    }

    /**
     * 获取文件访问URL
     */
    @GetMapping("/get-access-url/{objectId}")
    @ApiOperation("获取文件访问URL")
    public AjaxResult getAccessUrl(
            @PathVariable String objectId,
            @RequestParam(defaultValue = "PREVIEW") String accessType) {
        try {
            String url = objectService.getAccessUrl(objectId);

            Map<String, Object> data = new HashMap<>();
            data.put("url", url);
            data.put("objectId", objectId);

            return AjaxResult.success(data);

        } catch (Exception e) {
            log.error("获取访问URL失败", e);
            return AjaxResult.error("获取访问URL失败：" + e.getMessage());
        }
    }

    /**
     * 获取文件详情
     */
    @GetMapping("/{objectId}")
    @ApiOperation("获取文件详情")
    public AjaxResult getInfo(@PathVariable String objectId) {
        try {
            OssV2ObjectVO vo = objectService.getDetailVO(objectId);
            if (vo == null) {
                return AjaxResult.error("文件不存在");
            }

            return AjaxResult.success(vo);

        } catch (Exception e) {
            log.error("获取文件详情失败", e);
            return AjaxResult.error("获取文件详情失败：" + e.getMessage());
        }
    }

    /**
     * 修改文件对象
     */
    @PutMapping("/{objectId}")
    @ApiOperation("修改文件对象")
    @Log(title = "文件对象修改", businessType = BusinessType.UPDATE)
    public AjaxResult updateObject(
            @PathVariable String objectId,
            @RequestParam(required = false) MultipartFile file,
            @RequestParam(required = false) String remark,
            @RequestParam(required = false) String accessLevel
    ) {
        if (PropertiesUtil.get("demo.enabled", Boolean.class, false)) {
            return AjaxResult.error("演示环境，不允许操作");
        }
        try {
            String userId = SecurityUtils.getUserId();
            OssV2Object updatedObject = objectService.updateObject(objectId, file, remark, accessLevel, userId);

            // 构建返回数据
            Map<String, Object> data = new HashMap<>();
            data.put("objectId", updatedObject.getId());
            data.put("fileName", updatedObject.getFileName());
            data.put("fileSize", updatedObject.getFileSize());
            data.put("fileType", updatedObject.getFileType());
            data.put("accessLevel", updatedObject.getAccessLevel());
            data.put("remark", updatedObject.getRemark());

            return AjaxResult.success("修改成功", data);

        } catch (Exception e) {
            log.error("修改文件对象失败", e);
            return AjaxResult.error("修改失败：" + e.getMessage());
        }
    }


    /**
     * 删除文件（用户视角）
     */
    @DeleteMapping("/owner/delete/{objectId}")
    @ApiOperation("删除文件")
    @Log(title = "文件删除", businessType = BusinessType.DELETE)
    public AjaxResult deleteByOwner(@PathVariable String objectId) {
        if (PropertiesUtil.get("demo.enabled", Boolean.class, false)) {
            return AjaxResult.error("演示环境，不允许操作");
        }
        try {
            String userId = SecurityUtils.getUserId();
            objectService.deleteByOwner(objectId, userId);

            return AjaxResult.success("删除成功");

        } catch (Exception e) {
            log.error("文件删除失败", e);
            return AjaxResult.error("删除失败：" + e.getMessage());
        }
    }

    /**
     * 批量删除文件
     */
    @DeleteMapping("/owner/delete")
    @ApiOperation("批量删除文件")
    @Log(title = "文件批量删除", businessType = BusinessType.DELETE)
    public AjaxResult deleteBatch(@RequestBody List<String> objectIds) {
        if (PropertiesUtil.get("demo.enabled", Boolean.class, false)) {
            return AjaxResult.error("演示环境，不允许操作");
        }
        try {
            String userId = SecurityUtils.getUserId();

            int successCount = 0;
            int failCount = 0;
            List<String> failedIds = new ArrayList<>();
            List<String> errorMessages = new ArrayList<>();

            for (String objectId : objectIds) {
                try {
                    objectService.deleteByOwner(objectId, userId);
                    successCount++;
                } catch (Exception e) {
                    failCount++;
                    failedIds.add(objectId);
                    errorMessages.add(objectId + ": " + e.getMessage());
                    log.error("删除文件失败: objectId={}", objectId, e);
                }
            }

            // 构建返回结果
            Map<String, Object> result = new HashMap<>();
            result.put("total", objectIds.size());
            result.put("successCount", successCount);
            result.put("failCount", failCount);
            result.put("success", successCount == objectIds.size());
            result.put("failedIds", failedIds);
            result.put("errorMessages", errorMessages);

            String message;
            if (failCount == 0) {
                message = "批量删除成功";
            } else if (successCount == 0) {
                message = "批量删除全部失败";
            } else {
                message = String.format("批量删除完成：成功 %d 个，失败 %d 个", successCount, failCount);
            }

            return AjaxResult.success(message, result);

        } catch (Exception e) {
            log.error("批量删除失败", e);
            return AjaxResult.error("批量删除失败：" + e.getMessage());
        }
    }

    /**
     * 下载文件
     *
     * @param objectId 文件对象ID
     * @param token    访问令牌（私有文件需要，可选）
     * @param response HTTP响应
     */
    @GetMapping("/download/{objectId}")
    @ApiOperation("下载文件")
    @Log(title = "文件下载", businessType = BusinessType.OTHER)
    public void downloadFile(
            @PathVariable String objectId,
            @RequestParam(required = false) String token,
            HttpServletResponse response
    ) {
        objectService.downloadFile(objectId, token, response);
    }

    /**
     * 检查用户权限
     */
    @GetMapping("/check-permission/{objectId}")
    @ApiOperation("检查用户权限")
    public AjaxResult checkPermission(@PathVariable String objectId) {
        try {
            String userId = SecurityUtils.getUserId();
            boolean hasPermission = objectService.checkUserPermission(objectId, userId);

            Map<String, Object> result = new HashMap<>();
            result.put("hasPermission", hasPermission);
            return AjaxResult.success(result);

        } catch (Exception e) {
            log.error("权限检查失败", e);
            return AjaxResult.error("权限检查失败：" + e.getMessage());
        }
    }

    /**
     * 批量获取访问URL
     */
    @PostMapping("/batch/get-access-url")
    @ApiOperation("批量获取访问URL")
    public AjaxResult batchGetAccessUrl(@RequestBody List<String> objectIds) {
        try {
            Map<String, String> urlMap = objectService.batchGetAccessUrl(objectIds);

            return AjaxResult.success(urlMap);

        } catch (Exception e) {
            log.error("批量获取URL失败", e);
            return AjaxResult.error("批量获取URL失败：" + e.getMessage());
        }
    }

    /**
     * 构建文件类型查询条件
     *
     * @param queryWrapper    查询包装器
     * @param fileType        单个文件类型（如：jpg、pdf）
     * @param fileTypeGroup   文件类型组（如：image、document、video、audio、archive）
     * @return 查询包装器
     */
    private QueryWrapper<OssV2Object> buildFileTypeQuery(
            QueryWrapper<OssV2Object> queryWrapper,
            String fileType,
            String fileTypeGroup) {

        // ✅ 优先处理文件类型组查询
        if (StringUtils.isNotEmpty(fileTypeGroup)) {
            List<String> extensions = OssV2FileTypes.getExtensionsByGroup(fileTypeGroup);
            if (!extensions.isEmpty()) {
                // 如果指定了文件类型组，使用 in 查询
                queryWrapper.in("file_type", extensions);
            } else {
                // 如果分组代码无效，返回空结果（使用不可能的条件）
                queryWrapper.eq("id", "INVALID_ID_FOR_EMPTY_RESULT");
            }
        } else if (StringUtils.isNotEmpty(fileType)) {
            // ✅ 保持原有单个文件类型查询的兼容性
            queryWrapper.eq("file_type", fileType);
        }

        return queryWrapper;
    }
}
