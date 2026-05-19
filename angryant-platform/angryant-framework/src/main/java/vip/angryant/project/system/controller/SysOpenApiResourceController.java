package vip.angryant.project.system.controller;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import vip.angryant.common.utils.poi.ExcelUtil;
import vip.angryant.framework.aspectj.lang.annotation.Log;
import vip.angryant.framework.aspectj.lang.enums.BusinessType;
import vip.angryant.framework.mybatisplus.util.QueryUtil;
import vip.angryant.framework.mybatisplus.util.WrapperUtil;
import vip.angryant.framework.web.controller.BaseController;
import vip.angryant.framework.web.entity.AjaxResult;
import vip.angryant.framework.web.page.TableDataInfo;
import vip.angryant.framework.web.page.TableSupport;
import vip.angryant.project.system.entity.SysOpenApiResource;
import vip.angryant.project.system.service.ISysOpenApiResourceService;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.*;
import java.util.stream.Collectors;



/**
 * 开放API资源权限Controller
 *
 * @author lgx
 * @date 2026-04-02
 */
@RestController
@RequestMapping("/system/openApiResource")
public class SysOpenApiResourceController extends BaseController {
    @Autowired
    private ISysOpenApiResourceService sysOpenApiResourceService;

    /**
     * 查询开放API资源权限 分页查询
     */
    @PreAuthorize("@ss.hasPermi('sys:openApiResource:list')")
    @GetMapping("/page")
    public TableDataInfo page(SysOpenApiResource sysOpenApiResource) {
        QueryWrapper<SysOpenApiResource> queryWrapper = QueryUtil.buildWrapper(sysOpenApiResource);
        Page<SysOpenApiResource> page = new Page<>();
        TableSupport.initRequestPage(SysOpenApiResource.class, page);
        IPage<SysOpenApiResource> pages = sysOpenApiResourceService.page(page, queryWrapper);
        return getDataTable(pages);
    }

    /**
     * 获取开放API资源权限详细信息
     */
    @PreAuthorize("@ss.hasPermi('sys:openApiResource:view')")
    @GetMapping(value = "/detail")
    public AjaxResult detail(@RequestParam("id") String id) {
        return AjaxResult.success(sysOpenApiResourceService.getById(id));
    }

    /**
     * 新增开放API资源权限
     */
    @PreAuthorize("@ss.hasPermi('sys:openApiResource:add')")
    @Log(title = "开放API资源权限", businessType = BusinessType.INSERT)
    @PostMapping(value = "/add")
    public AjaxResult add(@Valid @RequestBody SysOpenApiResource sysOpenApiResource) {
         sysOpenApiResourceService.save(sysOpenApiResource);
         String id = sysOpenApiResource.getId();
         AjaxResult ret = AjaxResult.success("ok");
         ret.put("data",id);
         return ret;
    }

    /**
     * 修改开放API资源权限
     */
    @PreAuthorize("@ss.hasPermi('sys:openApiResource:edit')")
    @Log(title = "开放API资源权限", businessType = BusinessType.UPDATE)
    @RequestMapping(value = "/edit",method = {RequestMethod.POST, RequestMethod.PUT})
    public AjaxResult edit(@Valid @RequestBody SysOpenApiResource sysOpenApiResource) {
        return toAjax(sysOpenApiResourceService.updateById(sysOpenApiResource));
    }

    /**
     * 根据id差异更新
     */
    @PreAuthorize("@ss.hasPermi('sys:openApiResource:edit')")
    @Log(title = "开放API资源权限", businessType = BusinessType.UPDATE)
    @PostMapping("/editDifferenceById")
    public AjaxResult editDifferenceById(@RequestBody Map<String, String> paramMap) {
        if (!paramMap.containsKey("id")) {
            return  AjaxResult.error("id参数不能为空");
        }

        return toAjax( sysOpenApiResourceService.update(WrapperUtil.toWrapper(paramMap)));

    }

    /**
     * 删除开放API资源权限
     */
    @PreAuthorize("@ss.hasPermi('sys:openApiResource:remove')")
    @Log(title = "开放API资源权限", businessType = BusinessType.DELETE)
    @RequestMapping(value = "/delete", method = RequestMethod.POST)
    public AjaxResult delete(@RequestBody Map<String, String[]> requestMap) {
        String[] idsArr = requestMap.get("ids");
        if (idsArr == null || idsArr.length == 0) {
            return AjaxResult.error("参数不能为空");
        }
        return toAjax(sysOpenApiResourceService.removeByIds(Arrays.asList(idsArr)));
    }

    /**
     * 导出开放API资源权限列表
     */
    @Log(title = "开放API资源权限", businessType = BusinessType.EXPORT)
    @PreAuthorize("@ss.hasPermi('sys:openApiResource:export')")
    @GetMapping("/export")
    public void export(SysOpenApiResource sysOpenApiResource, HttpServletResponse response) {
        try {
            QueryWrapper<SysOpenApiResource> queryWrapper = QueryUtil.buildWrapper(sysOpenApiResource);
            List<SysOpenApiResource> list = sysOpenApiResourceService.list(queryWrapper);
            ExcelUtil<SysOpenApiResource> util = new ExcelUtil<SysOpenApiResource>(SysOpenApiResource. class);

            // 设置响应头
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            // 防止中文乱码
            String fileName = URLEncoder.encode("开放API资源权限", "UTF-8").replaceAll("\\+", "%20");
            response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
            // 获取输出流并导出Excel
            ServletOutputStream out = response.getOutputStream();
            util.exportExcelToStream(list, "开放API资源权限",out);
            out.flush();
        } catch (IOException e) {
            logger.error("导出Excel失败", e);
            // 返回错误信息，但需要确保不会与流输出冲突
            try {
                response.reset();
                response.setContentType("application/json");
                response.setCharacterEncoding("utf-8");
                response.getWriter().println(JSON.toJSONString(AjaxResult.error("导出失败")));

            } catch (IOException ex) {
                logger.error("返回错误信息失败", ex);
            }
        }
    }

    /**
     * 导入开放API资源权限列表
     */
    @PreAuthorize("@ss.hasPermi('sys:openApiResource:import')")
    @Log(title = "开放API资源权限", businessType = BusinessType.IMPORT,methods = "POST")
    @RequestMapping("/importData")
    public AjaxResult importData(@RequestParam(required = false) MultipartFile file, HttpServletRequest request) throws Throwable {
        Object ret = this.sysOpenApiResourceService.importData(file,SysOpenApiResource.class,request,"aa-notice-msg-import");
        if (ret instanceof  AjaxResult){
            return (AjaxResult) ret;
        }
        return AjaxResult.success(ret);
    }

    /**
     * 获取API资源树形结构（用于权限分配）
     */
    @PreAuthorize("@ss.hasPermi('sys:openApiResource:list')")
    @GetMapping("/treeselect")
    public AjaxResult treeselect() {
        List<SysOpenApiResource> resources = sysOpenApiResourceService.list(
                new QueryWrapper<SysOpenApiResource>().orderByAsc("order_num")
        );
        List<SysOpenApiResource> tree = buildResourceTree(resources);
        return AjaxResult.success(tree);
    }

    /**
     * 构建API资源树形结构
     */
    private List<SysOpenApiResource> buildResourceTree(List<SysOpenApiResource> resources) {
        Map<String, SysOpenApiResource> resourceMap = new LinkedHashMap<>();
        List<SysOpenApiResource> roots = new ArrayList<>();

        for (SysOpenApiResource resource : resources) {
            resource.setChildren(new ArrayList<>());
            resourceMap.put(resource.getId(), resource);
        }

        for (SysOpenApiResource resource : resources) {
            String parentId = resource.getParentId();
            if ("0".equals(parentId) || parentId == null || parentId.isEmpty()) {
                roots.add(resource);
            } else {
                SysOpenApiResource parent = resourceMap.get(parentId);
                if (parent != null) {
                    parent.getChildren().add(resource);
                } else {
                    roots.add(resource);
                }
            }
        }

        return roots;
    }

}
