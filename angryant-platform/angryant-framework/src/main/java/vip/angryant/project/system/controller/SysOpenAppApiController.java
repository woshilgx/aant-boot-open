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
import vip.angryant.project.system.entity.SysOpenAppApi;
import vip.angryant.project.system.service.ISysOpenAppApiService;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.*;
import java.util.stream.Collectors;



/**
 * 开放应用API权限关联Controller
 *
 * @author lgx
 * @date 2026-04-02
 */
@RestController
@RequestMapping("/sys/openAppApi")
public class SysOpenAppApiController extends BaseController {
    @Autowired
    private ISysOpenAppApiService sysOpenAppApiService;

    /**
     * 查询开放应用API权限关联 分页查询
     */
    @PreAuthorize("@ss.hasPermi('sys:openAppApi:list')")
    @GetMapping("/page")
    public TableDataInfo page(SysOpenAppApi sysOpenAppApi) {
        QueryWrapper<SysOpenAppApi> queryWrapper = QueryUtil.buildWrapper(sysOpenAppApi);
        Page<SysOpenAppApi> page = new Page<>();
        TableSupport.initRequestPage(SysOpenAppApi.class, page);
        IPage<SysOpenAppApi> pages = sysOpenAppApiService.page(page, queryWrapper);
        return getDataTable(pages);
    }

    /**
     * 获取开放应用API权限关联详细信息
     */
    @PreAuthorize("@ss.hasPermi('sys:openAppApi:view')")
    @GetMapping(value = "/detail")
    public AjaxResult detail(@RequestParam("id") String id) {
        return AjaxResult.success(sysOpenAppApiService.getById(id));
    }

    /**
     * 新增开放应用API权限关联
     */
    @PreAuthorize("@ss.hasPermi('sys:openAppApi:add')")
    @Log(title = "开放应用API权限关联", businessType = BusinessType.INSERT)
    @PostMapping(value = "/add")
    public AjaxResult add(@Valid @RequestBody SysOpenAppApi sysOpenAppApi) {
         sysOpenAppApiService.save(sysOpenAppApi);
         String id = sysOpenAppApi.getId();
         AjaxResult ret = AjaxResult.success("ok");
         ret.put("data",id);
         return ret;
    }

    /**
     * 修改开放应用API权限关联
     */
    @PreAuthorize("@ss.hasPermi('sys:openAppApi:edit')")
    @Log(title = "开放应用API权限关联", businessType = BusinessType.UPDATE)
    @RequestMapping(value = "/edit",method = {RequestMethod.POST, RequestMethod.PUT})
    public AjaxResult edit(@Valid @RequestBody SysOpenAppApi sysOpenAppApi) {
        return toAjax(sysOpenAppApiService.updateById(sysOpenAppApi));
    }

    /**
     * 根据id差异更新
     */
    @PreAuthorize("@ss.hasPermi('sys:openAppApi:edit')")
    @Log(title = "开放应用API权限关联", businessType = BusinessType.UPDATE)
    @PostMapping("/editDifferenceById")
    public AjaxResult editDifferenceById(@RequestBody Map<String, String> paramMap) {
        if (!paramMap.containsKey("id")) {
            return  AjaxResult.error("id参数不能为空");
        }

        return toAjax( sysOpenAppApiService.update(WrapperUtil.toWrapper(paramMap)));

    }

    /**
     * 删除开放应用API权限关联
     */
    @PreAuthorize("@ss.hasPermi('sys:openAppApi:remove')")
    @Log(title = "开放应用API权限关联", businessType = BusinessType.DELETE)
    @RequestMapping(value = "/delete", method = RequestMethod.POST)
    public AjaxResult delete(@RequestBody Map<String, String[]> requestMap) {
        String[] idsArr = requestMap.get("ids");
        if (idsArr == null || idsArr.length == 0) {
            return AjaxResult.error("参数不能为空");
        }
        return toAjax(sysOpenAppApiService.removeByIds(Arrays.asList(idsArr)));
    }

    /**
     * 导出开放应用API权限关联列表
     */
    @Log(title = "开放应用API权限关联", businessType = BusinessType.EXPORT)
    @PreAuthorize("@ss.hasPermi('sys:openAppApi:export')")
    @GetMapping("/export")
    public void export(SysOpenAppApi sysOpenAppApi, HttpServletResponse response) {
        try {
            QueryWrapper<SysOpenAppApi> queryWrapper = QueryUtil.buildWrapper(sysOpenAppApi);
            List<SysOpenAppApi> list = sysOpenAppApiService.list(queryWrapper);
            ExcelUtil<SysOpenAppApi> util = new ExcelUtil<SysOpenAppApi>(SysOpenAppApi. class);

            // 设置响应头
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            // 防止中文乱码
            String fileName = URLEncoder.encode("开放应用API权限关联", "UTF-8").replaceAll("\\+", "%20");
            response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
            // 获取输出流并导出Excel
            ServletOutputStream out = response.getOutputStream();
            util.exportExcelToStream(list, "开放应用API权限关联",out);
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
     * 导入开放应用API权限关联列表
     */
    @PreAuthorize("@ss.hasPermi('sys:openAppApi:import')")
    @Log(title = "开放应用API权限关联", businessType = BusinessType.IMPORT,methods = "POST")
    @RequestMapping("/importData")
    public AjaxResult importData(@RequestParam(required = false) MultipartFile file, HttpServletRequest request) throws Throwable {
        Object ret = this.sysOpenAppApiService.importData(file,SysOpenAppApi.class,request,"aa-notice-msg-import");
        if (ret instanceof  AjaxResult){
            return (AjaxResult) ret;
        }
        return AjaxResult.success(ret);
    }

    /**
     * 根据应用ID查询已授权的资源ID列表
     */
    @PreAuthorize("@ss.hasPermi('sys:openAppApi:list')")
    @GetMapping("/listByAppId")
    public AjaxResult listByAppId(@RequestParam("appId") String appId) {
        List<String> resourceIds = sysOpenAppApiService.listResourceIdsByAppId(appId);
        return AjaxResult.success(resourceIds);
    }

    /**
     * 批量分配API资源权限给应用
     */
    @PreAuthorize("@ss.hasPermi('sys:openAppApi:edit')")
    @Log(title = "开放应用API权限关联", businessType = BusinessType.UPDATE)
    @PostMapping("/assignResources")
    public AjaxResult assignResources(@RequestBody Map<String, Object> paramMap) {
        String appId = (String) paramMap.get("appId");
        @SuppressWarnings("unchecked")
        List<String> resourceIds = (List<String>) paramMap.get("resourceIds");
        if (appId == null || appId.isEmpty()) {
            return AjaxResult.error("appId不能为空");
        }
        sysOpenAppApiService.assignResources(appId, resourceIds);
        return AjaxResult.success();
    }

}
