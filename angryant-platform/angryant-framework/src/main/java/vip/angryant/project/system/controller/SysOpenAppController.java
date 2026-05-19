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
import vip.angryant.project.system.entity.SysOpenApp;
import vip.angryant.project.system.service.ISysOpenAppService;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import vip.angryant.common.utils.IdUtils;

import javax.validation.Valid;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.Arrays;
import java.util.List;
import java.util.Map;



/**
 * 第三方开放应用Controller
 *
 * @author lgx
 * @date 2026-04-02
 */
@RestController
@RequestMapping("/system/openApp")
public class SysOpenAppController extends BaseController {
    @Autowired
    private ISysOpenAppService sysOpenAppService;

    /**
     * 查询第三方开放应用 分页查询
     */
    @PreAuthorize("@ss.hasPermi('sys:openApp:list')")
    @GetMapping("/page")
    public TableDataInfo page(SysOpenApp sysOpenApp) {
        QueryWrapper<SysOpenApp> queryWrapper = QueryUtil.buildWrapper(sysOpenApp);
        Page<SysOpenApp> page = new Page<>();
        TableSupport.initRequestPage(SysOpenApp.class, page);
        IPage<SysOpenApp> pages = sysOpenAppService.page(page, queryWrapper);
        return getDataTable(pages);
    }

    /**
     * 获取第三方开放应用详细信息
     */
    @PreAuthorize("@ss.hasPermi('sys:openApp:view')")
    @GetMapping(value = "/detail")
    public AjaxResult detail(@RequestParam("id") String id) {
        return AjaxResult.success(sysOpenAppService.getById(id));
    }

    /**
     * 新增第三方开放应用
     */
    @PreAuthorize("@ss.hasPermi('sys:openApp:add')")
    @Log(title = "第三方开放应用", businessType = BusinessType.INSERT)
    @PostMapping(value = "/add")
    public AjaxResult add(@RequestBody SysOpenApp sysOpenApp) {
        // 自动生成appId和appSecret
        sysOpenApp.setAppId(IdUtils.fastSimpleUUID().substring(0, 16));
        sysOpenApp.setAppSecret(IdUtils.fastSimpleUUID());
        sysOpenAppService.save(sysOpenApp);
        AjaxResult ret = AjaxResult.success("新增成功");
        ret.put("data", sysOpenApp);
        return ret;
    }

    /**
     * 修改第三方开放应用
     */
    @PreAuthorize("@ss.hasPermi('sys:openApp:edit')")
    @Log(title = "第三方开放应用", businessType = BusinessType.UPDATE)
    @RequestMapping(value = "/edit",method = {RequestMethod.POST, RequestMethod.PUT})
    public AjaxResult edit(@Valid @RequestBody SysOpenApp sysOpenApp) {
        return toAjax(sysOpenAppService.updateById(sysOpenApp));
    }

    /**
     * 根据id差异更新
     */
    @PreAuthorize("@ss.hasPermi('sys:openApp:edit')")
    @Log(title = "第三方开放应用", businessType = BusinessType.UPDATE)
    @PostMapping("/editDifferenceById")
    public AjaxResult editDifferenceById(@RequestBody Map<String, String> paramMap) {
        if (!paramMap.containsKey("id")) {
            return  AjaxResult.error("id参数不能为空");
        }

        return toAjax( sysOpenAppService.update(WrapperUtil.toWrapper(paramMap)));

    }

    /**
     * 删除第三方开放应用
     */
    @PreAuthorize("@ss.hasPermi('sys:openApp:remove')")
    @Log(title = "第三方开放应用", businessType = BusinessType.DELETE)
    @RequestMapping(value = "/delete", method = RequestMethod.POST)
    public AjaxResult delete(@RequestBody Map<String, String[]> requestMap) {
        String[] idsArr = requestMap.get("ids");
        if (idsArr == null || idsArr.length == 0) {
            return AjaxResult.error("参数不能为空");
        }
        return toAjax(sysOpenAppService.removeByIds(Arrays.asList(idsArr)));
    }

    /**
     * 导出第三方开放应用列表
     */
    @Log(title = "第三方开放应用", businessType = BusinessType.EXPORT)
    @PreAuthorize("@ss.hasPermi('sys:openApp:export')")
    @GetMapping("/export")
    public void export(SysOpenApp sysOpenApp, HttpServletResponse response) {
        try {
            QueryWrapper<SysOpenApp> queryWrapper = QueryUtil.buildWrapper(sysOpenApp);
            List<SysOpenApp> list = sysOpenAppService.list(queryWrapper);
            ExcelUtil<SysOpenApp> util = new ExcelUtil<SysOpenApp>(SysOpenApp. class);

            // 设置响应头
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            // 防止中文乱码
            String fileName = URLEncoder.encode("第三方开放应用", "UTF-8").replaceAll("\\+", "%20");
            response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
            // 获取输出流并导出Excel
            ServletOutputStream out = response.getOutputStream();
            util.exportExcelToStream(list, "第三方开放应用",out);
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
     * 导入第三方开放应用列表
     */
    @PreAuthorize("@ss.hasPermi('sys:openApp:import')")
    @Log(title = "第三方开放应用", businessType = BusinessType.IMPORT,methods = "POST")
    @RequestMapping("/importData")
    public AjaxResult importData(@RequestParam(required = false) MultipartFile file, HttpServletRequest request) throws Throwable {
        Object ret = this.sysOpenAppService.importData(file,SysOpenApp.class,request,"aa-notice-msg-import");
        if (ret instanceof  AjaxResult){
            return (AjaxResult) ret;
        }
        return AjaxResult.success(ret);
    }

}
