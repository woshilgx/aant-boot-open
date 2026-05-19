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
import vip.angryant.project.system.entity.SysOpenApiLog;
import vip.angryant.project.system.service.ISysOpenApiLogService;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.Arrays;
import java.util.List;
import java.util.Map;



/**
 * 开放接口调用日志Controller
 *
 * @author lgx
 * @date 2026-04-06
 */
@RestController
@RequestMapping("/system/openApiLog")
public class SysOpenApiLogController extends BaseController {
    @Autowired
    private ISysOpenApiLogService sysOpenApiLogService;

    /**
     * 查询开放接口调用日志 分页查询
     */
    @PreAuthorize("@ss.hasPermi('sys:openApiLog:list')")
    @GetMapping("/page")
    public TableDataInfo page(SysOpenApiLog sysOpenApiLog) {
        QueryWrapper<SysOpenApiLog> queryWrapper = QueryUtil.buildWrapper(sysOpenApiLog);
        Page<SysOpenApiLog> page = new Page<>();
        TableSupport.initRequestPage(SysOpenApiLog.class, page);
        IPage<SysOpenApiLog> pages = sysOpenApiLogService.page(page, queryWrapper);
        return getDataTable(pages);
    }

    /**
     * 获取开放接口调用日志详细信息
     */
    @PreAuthorize("@ss.hasPermi('sys:openApiLog:view')")
    @GetMapping(value = "/detail")
    public AjaxResult detail(@RequestParam("id") String id) {
        return AjaxResult.success(sysOpenApiLogService.getById(id));
    }

    /**
     * 新增开放接口调用日志
     */
    @PreAuthorize("@ss.hasPermi('sys:openApiLog:add')")
    @Log(title = "开放接口调用日志", businessType = BusinessType.INSERT)
    @PostMapping(value = "/add")
    public AjaxResult add(@Valid @RequestBody SysOpenApiLog sysOpenApiLog) {
         sysOpenApiLogService.save(sysOpenApiLog);
         String id = sysOpenApiLog.getId();
         AjaxResult ret = AjaxResult.success("ok");
         ret.put("data",id);
         return ret;
    }

    /**
     * 修改开放接口调用日志
     */
    @PreAuthorize("@ss.hasPermi('sys:openApiLog:edit')")
    @Log(title = "开放接口调用日志", businessType = BusinessType.UPDATE)
    @RequestMapping(value = "/edit",method = {RequestMethod.POST, RequestMethod.PUT})
    public AjaxResult edit(@Valid @RequestBody SysOpenApiLog sysOpenApiLog) {
        return toAjax(sysOpenApiLogService.updateById(sysOpenApiLog));
    }

    /**
     * 根据id差异更新
     */
    @PreAuthorize("@ss.hasPermi('sys:openApiLog:edit')")
    @Log(title = "开放接口调用日志", businessType = BusinessType.UPDATE)
    @PostMapping("/editDifferenceById")
    public AjaxResult editDifferenceById(@RequestBody Map<String, String> paramMap) {
        if (!paramMap.containsKey("id")) {
            return  AjaxResult.error("id参数不能为空");
        }

        return toAjax( sysOpenApiLogService.update(WrapperUtil.toWrapper(paramMap)));

    }

    /**
     * 删除开放接口调用日志
     */
    @PreAuthorize("@ss.hasPermi('sys:openApiLog:remove')")
    @Log(title = "开放接口调用日志", businessType = BusinessType.DELETE)
    @RequestMapping(value = "/delete", method = RequestMethod.POST)
    public AjaxResult delete(@RequestBody Map<String, String[]> requestMap) {
        String[] idsArr = requestMap.get("ids");
        if (idsArr == null || idsArr.length == 0) {
            return AjaxResult.error("参数不能为空");
        }
        return toAjax(sysOpenApiLogService.removeByIds(Arrays.asList(idsArr)));
    }

    /**
     * 导出开放接口调用日志列表
     */
    @Log(title = "开放接口调用日志", businessType = BusinessType.EXPORT)
    @PreAuthorize("@ss.hasPermi('sys:openApiLog:export')")
    @GetMapping("/export")
    public void export(SysOpenApiLog sysOpenApiLog, HttpServletResponse response) {
        try {
            QueryWrapper<SysOpenApiLog> queryWrapper = QueryUtil.buildWrapper(sysOpenApiLog);
            List<SysOpenApiLog> list = sysOpenApiLogService.list(queryWrapper);
            ExcelUtil<SysOpenApiLog> util = new ExcelUtil<SysOpenApiLog>(SysOpenApiLog. class);

            // 设置响应头
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            // 防止中文乱码
            String fileName = URLEncoder.encode("开放接口调用日志", "UTF-8").replaceAll("\\+", "%20");
            response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
            // 获取输出流并导出Excel
            ServletOutputStream out = response.getOutputStream();
            util.exportExcelToStream(list, "开放接口调用日志",out);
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
     * 导入开放接口调用日志列表
     */
    @PreAuthorize("@ss.hasPermi('sys:openApiLog:import')")
    @Log(title = "开放接口调用日志", businessType = BusinessType.IMPORT,methods = "POST")
    @RequestMapping("/importData")
    public AjaxResult importData(@RequestParam(required = false) MultipartFile file, HttpServletRequest request) throws Throwable {
        Object ret = this.sysOpenApiLogService.importData(file,SysOpenApiLog.class,request,"aa-notice-msg-import");
        if (ret instanceof  AjaxResult){
            return (AjaxResult) ret;
        }
        return AjaxResult.success(ret);
    }

}
