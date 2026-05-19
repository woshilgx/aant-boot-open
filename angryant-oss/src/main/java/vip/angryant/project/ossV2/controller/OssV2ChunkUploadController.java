package vip.angryant.project.ossV2.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import vip.angryant.common.utils.PropertiesUtil;
import vip.angryant.framework.aspectj.lang.annotation.Log;
import vip.angryant.framework.aspectj.lang.enums.BusinessType;
import vip.angryant.framework.web.controller.BaseController;
import vip.angryant.framework.web.entity.AjaxResult;
import vip.angryant.project.ossV2.dto.InitUploadDTO;
import vip.angryant.project.ossV2.vo.InitUploadResultVO;
import vip.angryant.project.ossV2.entity.OssV2Object;
import vip.angryant.project.ossV2.service.IOssV2ChunkUploadService;

/**
 * 分片上传控制器
 *
 * @author lgx
 * @date 2025-01-26
 */
@Slf4j
@Api(tags = "OSS V2 分片上传管理")
@RestController
@RequestMapping("/ossV2/upload")
public class OssV2ChunkUploadController extends BaseController {

    @Autowired
    private IOssV2ChunkUploadService chunkUploadService;

    /**
     * 初始化上传任务
     */
    @ApiOperation("初始化上传任务")
    @Log(title = "分片上传", businessType = BusinessType.INSERT)
    @PostMapping("/init")
    public AjaxResult initUpload(@Validated @RequestBody InitUploadDTO param) {
        if (PropertiesUtil.get("demo.enabled", Boolean.class, false)) {
            return AjaxResult.error("演示环境，不允许操作");
        }
        InitUploadResultVO result = chunkUploadService.initUpload(param);
        return AjaxResult.success(result);
    }

    /**
     * 上传单个分片
     */
    @ApiOperation("上传单个分片")
    @PostMapping("/chunk")
    public AjaxResult uploadChunk(
            @ApiParam(value = "分片文件", required = true) @RequestParam("file") MultipartFile file,
            @ApiParam(value = "任务ID", required = true) @RequestParam("taskId") String taskId,
            @ApiParam(value = "分片序号", required = true) @RequestParam("chunkNumber") Integer chunkNumber,
            @ApiParam(value = "分片MD5") @RequestParam(value = "chunkMd5", required = false) String chunkMd5) {

        if (PropertiesUtil.get("demo.enabled", Boolean.class, false)) {
            return AjaxResult.error("演示环境，不允许操作");
        }
        Boolean needMerge = chunkUploadService.uploadChunk(file, taskId, chunkNumber, chunkMd5);

        AjaxResult result = AjaxResult.success("分片上传成功");
        result.put("needMerge", needMerge);
        return result;
    }

    /**
     * 合并分片
     */
    @ApiOperation("合并分片")
    @Log(title = "分片上传", businessType = BusinessType.UPDATE)
    @PostMapping("/merge")
    public AjaxResult mergeChunks(@RequestParam String taskId) {
        if (PropertiesUtil.get("demo.enabled", Boolean.class, false)) {
            return AjaxResult.error("演示环境，不允许操作");
        }
        OssV2Object object = chunkUploadService.mergeChunks(taskId);
        return AjaxResult.success(object);
    }

    /**
     * 取消上传任务
     */
    @ApiOperation("取消上传任务")
    @Log(title = "分片上传", businessType = BusinessType.DELETE)
    @DeleteMapping("/task/{taskId}")
    public AjaxResult cancelUpload(
            @ApiParam(value = "任务ID", required = true) @PathVariable("taskId") String taskId) {
        if (PropertiesUtil.get("demo.enabled", Boolean.class, false)) {
            return AjaxResult.error("演示环境，不允许操作");
        }
        chunkUploadService.cancelUpload(taskId);
        return AjaxResult.success("取消成功");
    }

    /**
     * 查询任务状态
     */
    @ApiOperation("查询任务状态")
    @GetMapping("/task/{taskId}")
    public AjaxResult getTaskStatus(
            @ApiParam(value = "任务ID", required = true) @PathVariable("taskId") String taskId) {

        InitUploadResultVO result = chunkUploadService.getTaskStatus(taskId);
        return AjaxResult.success(result);
    }

    /**
     * 暂停上传任务
     */
    @ApiOperation("暂停上传任务")
    @Log(title = "分片上传", businessType = BusinessType.UPDATE)
    @PostMapping("/pause/{taskId}")
    public AjaxResult pauseUpload(
            @ApiParam(value = "任务ID", required = true) @PathVariable("taskId") String taskId) {
        if (PropertiesUtil.get("demo.enabled", Boolean.class, false)) {
            return AjaxResult.error("演示环境，不允许操作");
        }
        chunkUploadService.pauseUpload(taskId);
        return AjaxResult.success("暂停成功");
    }

    /**
     * 恢复上传任务
     */
    @ApiOperation("恢复上传任务")
    @Log(title = "分片上传", businessType = BusinessType.UPDATE)
    @PostMapping("/resume/{taskId}")
    public AjaxResult resumeUpload(
            @ApiParam(value = "任务ID", required = true) @PathVariable("taskId") String taskId) {
        if (PropertiesUtil.get("demo.enabled", Boolean.class, false)) {
            return AjaxResult.error("演示环境，不允许操作");
        }
        InitUploadResultVO result = chunkUploadService.resumeUpload(taskId);
        return AjaxResult.success(result);
    }
}
