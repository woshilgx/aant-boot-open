package vip.angryant.project.ossV2.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import vip.angryant.common.utils.SecurityUtils;
import vip.angryant.common.utils.PropertiesUtil;
import vip.angryant.framework.aspectj.lang.annotation.Log;
import vip.angryant.framework.aspectj.lang.enums.BusinessType;
import vip.angryant.framework.web.controller.BaseController;
import vip.angryant.framework.web.entity.AjaxResult;
import vip.angryant.project.ossV2.dto.OssV2ReferenceDTO;
import vip.angryant.project.ossV2.entity.OssV2ObjectReference;
import vip.angryant.project.ossV2.enums.RefType;
import vip.angryant.project.ossV2.service.IOssV2ObjectReferenceService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 引用关系控制器
 *
 * @author lgx
 * @date 2025-01-25
 */
@Slf4j
@RestController
@RequestMapping("/ossV2/reference")
@Api(tags = "ossV2-引用关系管理")
public class OssV2ReferenceController extends BaseController {

    @Autowired
    private IOssV2ObjectReferenceService referenceService;

    /**
     * 创建引用关系
     */
    @PostMapping("/create")
    @ApiOperation("创建引用关系")
    @Log(title = "创建引用关系", businessType = BusinessType.INSERT)
    public AjaxResult createReference(@RequestBody OssV2ReferenceDTO dto) {
        if (PropertiesUtil.get("demo.enabled", Boolean.class, false)) {
            return AjaxResult.error("演示环境，不允许操作");
        }
        try {
            referenceService.createReference(
                dto.getObjectId(),
                dto.getBizTable(),
                dto.getBizId(),
                dto.getBizField(),
                dto.getRefType() != null ? dto.getRefType() : RefType.FORMAL.getCode()
            );

            return AjaxResult.success("引用关系创建成功");

        } catch (Exception e) {
            log.error("创建引用关系失败", e);
            return AjaxResult.error("创建失败：" + e.getMessage());
        }
    }

    /**
     * 批量创建引用关系
     */
    @PostMapping("/batch")
    @ApiOperation("批量创建引用关系")
    @Log(title = "批量创建引用关系", businessType = BusinessType.INSERT)
    public AjaxResult batchCreateReferences(@RequestBody OssV2ReferenceDTO dto) {
        if (PropertiesUtil.get("demo.enabled", Boolean.class, false)) {
            return AjaxResult.error("演示环境，不允许操作");
        }
        try {
            referenceService.batchCreateReferences(
                dto.getObjectIds(),
                dto.getBizTable(),
                dto.getBizId(),
                dto.getBizField(),
                dto.getRefType() != null ? dto.getRefType() : RefType.FORMAL.getCode()
            );

            return AjaxResult.success("批量创建成功，共" + dto.getObjectIds().size() + "个文件");

        } catch (Exception e) {
            log.error("批量创建引用关系失败", e);
            return AjaxResult.error("批量创建失败：" + e.getMessage());
        }
    }

    /**
     * 删除业务数据的引用关系
     */
    @PostMapping("/remove")
    @ApiOperation("删除引用关系")
    @Log(title = "删除引用关系", businessType = BusinessType.DELETE)
    public AjaxResult removeReferences(@RequestParam String bizTable,
                                     @RequestParam String bizId) {
        if (PropertiesUtil.get("demo.enabled", Boolean.class, false)) {
            return AjaxResult.error("演示环境，不允许操作");
        }
        try {
            List<String> canDeleteIds = referenceService.removeReferences(bizTable, bizId);

            return AjaxResult.success("删除成功，可物理删除的文件数：" + canDeleteIds.size(),
                canDeleteIds);

        } catch (Exception e) {
            log.error("删除引用关系失败", e);
            return AjaxResult.error("删除失败：" + e.getMessage());
        }
    }

    /**
     * 获取文件的引用列表
     */
    @GetMapping("/list/{objectId}")
    @ApiOperation("获取文件的引用列表")
    public AjaxResult getReferences(@PathVariable String objectId) {
        try {
            List<OssV2ObjectReference> references = referenceService.getReferences(objectId);

            return AjaxResult.success(references);

        } catch (Exception e) {
            log.error("获取引用列表失败", e);
            return AjaxResult.error("获取失败：" + e.getMessage());
        }
    }

    /**
     * 检查文件是否可被所有者删除
     */
    @GetMapping("/can-delete/{objectId}")
    @ApiOperation("检查文件是否可被所有者删除")
    public AjaxResult canOwnerDelete(@PathVariable String objectId) {
        try {
            boolean canDelete = referenceService.canOwnerDelete(objectId);

            Map<String, Object> result = new HashMap<>();
            result.put("canDelete", canDelete);
            return AjaxResult.success(result);

        } catch (Exception e) {
            log.error("检查是否可删除失败", e);
            return AjaxResult.error("检查失败：" + e.getMessage());
        }
    }

    /**
     * 查询业务数据的所有引用关系
     */
    @GetMapping("/query-by-biz")
    @ApiOperation("查询业务数据的引用关系")
    public AjaxResult queryReferencesByBiz(@RequestParam String bizTable,
                                          @RequestParam String bizId) {
        try {
            List<OssV2ObjectReference> references = referenceService.queryReferencesByBiz(bizTable, bizId);

            return AjaxResult.success(references);

        } catch (Exception e) {
            log.error("查询业务引用关系失败: bizTable={}, bizId={}", bizTable, bizId, e);
            return AjaxResult.error("查询失败：" + e.getMessage());
        }
    }
}
