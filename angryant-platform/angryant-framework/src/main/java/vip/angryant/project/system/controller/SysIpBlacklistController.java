package vip.angryant.project.system.controller;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import vip.angryant.common.utils.poi.ExcelUtil;
import vip.angryant.framework.aspectj.lang.annotation.Log;
import vip.angryant.framework.aspectj.lang.enums.BusinessType;
import vip.angryant.framework.mybatisplus.util.QueryUtil;
import vip.angryant.framework.web.controller.BaseController;
import vip.angryant.framework.web.entity.AjaxResult;
import vip.angryant.framework.web.page.TableDataInfo;
import vip.angryant.framework.web.page.TableSupport;
import vip.angryant.project.system.entity.SysIpBlacklist;
import vip.angryant.project.system.service.ISysIpBlacklistService;
import vip.angryant.project.system.service.ISysIpWarnService;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * IP黑名单Controller
 *
 * @author lgx
 * @date 2026-04-06
 */
@RestController
@RequestMapping("/system/ipBlacklist")
public class SysIpBlacklistController extends BaseController {

    @Autowired
    private ISysIpBlacklistService sysIpBlacklistService;

    @Autowired
    private ISysIpWarnService sysIpWarnService;

    /**
     * 查询IP黑名单分页列表
     */
    @PreAuthorize("@ss.hasPermi('sys:ipBlacklist:list')")
    @GetMapping("/page")
    public TableDataInfo page(SysIpBlacklist query) {
        QueryWrapper<SysIpBlacklist> queryWrapper = QueryUtil.buildWrapper(query);
        Page<SysIpBlacklist> page = new Page<>();
        TableSupport.initRequestPage(SysIpBlacklist.class, page);
        IPage<SysIpBlacklist> pages = sysIpBlacklistService.page(page, queryWrapper);
        return getDataTable(pages);
    }

    /**
     * 获取IP黑名单详细信息
     */
    @PreAuthorize("@ss.hasPermi('sys:ipBlacklist:view')")
    @GetMapping(value = "/detail")
    public AjaxResult detail(@RequestParam("id") String id) {
        return AjaxResult.success(sysIpBlacklistService.getById(id));
    }

    /**
     * 将预警IP加入黑名单
     * 参数：id 、 reason（原因）
     */
    @PreAuthorize("@ss.hasPermi('sys:ipBlacklist:add')")
    @Log(title = "IP预警拉黑", businessType = BusinessType.UPDATE)
    @PostMapping("/blockFromWarn")
    public AjaxResult blockFromWarn(@RequestBody Map<String, String> paramMap) {
        String id = paramMap.get("id");
        String reason = paramMap.get("reason");
        if (id == null || id.isEmpty()) {
            return AjaxResult.error("id参数不能为空");
        }
        return toAjax(sysIpWarnService.blockById(id, reason));
    }

    /**
     * 批量将预警IP加入黑名单
     * 参数 ids
     */
    @PreAuthorize("@ss.hasPermi('sys:ipBlacklist:add')")
    @Log(title = "IP预警批量拉黑", businessType = BusinessType.UPDATE)
    @PostMapping("/batchBlockFromWarn")
    public AjaxResult batchBlockFromWarn(@RequestBody Map<String, Object> paramMap) {
        String[] ids = null;
        Object idsObj = paramMap.get("ids");
        if (idsObj instanceof List) {
            List<String> idsList = (List<String>) idsObj;
            ids = idsList.toArray(new String[0]);
        }
        String reason = (String) paramMap.get("reason");
        if (ids == null || ids.length == 0) {
            return AjaxResult.error("ids参数不能为空");
        }
        return toAjax(sysIpWarnService.batchBlock(ids, reason));
    }

    /**
     * 根据IP地址拉黑（从登录日志等场景调用）
     * 参数：ipAddress、reason
     */
    @PreAuthorize("@ss.hasPermi('sys:ipBlacklist:add')")
    @Log(title = "IP拉黑", businessType = BusinessType.INSERT)
    @PostMapping("/blockByIp")
    public AjaxResult blockByIp(@RequestBody Map<String, String> paramMap) {
        String ipAddress = paramMap.get("ipAddress");
        String reason = paramMap.get("reason");
        if (ipAddress == null || ipAddress.isEmpty()) {
            return AjaxResult.error("ipAddress参数不能为空");
        }
        SysIpBlacklist blacklist = new SysIpBlacklist();
        blacklist.setIpAddress(ipAddress);
        blacklist.setSource("manual");
        blacklist.setReason(reason);
        blacklist.setStatus("0");
        return toAjax(sysIpBlacklistService.addBlacklist(blacklist));
    }

    /**
     * 批量根据IP地址拉黑
     * 参数：ipAddresses、reason
     */
    @PreAuthorize("@ss.hasPermi('sys:ipBlacklist:add')")
    @Log(title = "IP批量拉黑", businessType = BusinessType.INSERT)
    @PostMapping("/batchBlockByIp")
    public AjaxResult batchBlockByIp(@RequestBody Map<String, Object> paramMap) {
        Object ipListObj = paramMap.get("ipAddresses");
        String reason = (String) paramMap.get("reason");
        if (!(ipListObj instanceof List) || ((List<?>) ipListObj).isEmpty()) {
            return AjaxResult.error("ipAddresses参数不能为空");
        }
        List<String> ipList = (List<String>) ipListObj;
        int successCount = 0;
        for (String ip : ipList) {
            SysIpBlacklist blacklist = new SysIpBlacklist();
            blacklist.setIpAddress(ip);
            blacklist.setSource("manual");
            blacklist.setReason(reason);
            blacklist.setStatus("0");
            if (sysIpBlacklistService.addBlacklist(blacklist)) {
                successCount++;
            }
        }
        return toAjax(successCount > 0);
    }

    /**
     * 新增IP黑名单
     */
    @PreAuthorize("@ss.hasPermi('sys:ipBlacklist:add')")
    @Log(title = "IP黑名单", businessType = BusinessType.INSERT)
    @PostMapping(value = "/add")
    public AjaxResult add(@RequestBody SysIpBlacklist blacklist) {
        return toAjax(sysIpBlacklistService.addBlacklist(blacklist));
    }

    /**
     * 修改IP黑名单
     */
    @PreAuthorize("@ss.hasPermi('sys:ipBlacklist:edit')")
    @Log(title = "IP黑名单", businessType = BusinessType.UPDATE)
    @RequestMapping(value = "/edit", method = {RequestMethod.POST, RequestMethod.PUT})
    public AjaxResult edit(@RequestBody SysIpBlacklist blacklist) {
        boolean result = sysIpBlacklistService.updateById(blacklist);
        if (result) {
            sysIpBlacklistService.refreshCache();
        }
        return toAjax(result);
    }

    /**
     * 删除IP黑名单
     */
    @PreAuthorize("@ss.hasPermi('sys:ipBlacklist:remove')")
    @Log(title = "IP黑名单", businessType = BusinessType.DELETE)
    @RequestMapping(value = "/delete", method = RequestMethod.POST)
    public AjaxResult delete(@RequestBody Map<String, String[]> requestMap) {
        String[] idsArr = requestMap.get("ids");
        if (idsArr == null || idsArr.length == 0) {
            return AjaxResult.error("参数不能为空");
        }
        boolean result = sysIpBlacklistService.removeByIds(Arrays.asList(idsArr));
        if (result) {
            sysIpBlacklistService.refreshCache();
        }
        return toAjax(result);
    }

    /**
     * 导出IP黑名单列表
     */
    @Log(title = "IP黑名单", businessType = BusinessType.EXPORT)
    @PreAuthorize("@ss.hasPermi('sys:ipBlacklist:export')")
    @GetMapping("/export")
    public void export(SysIpBlacklist query, HttpServletResponse response) {
        try {
            QueryWrapper<SysIpBlacklist> queryWrapper = QueryUtil.buildWrapper(query);
            List<SysIpBlacklist> list = sysIpBlacklistService.list(queryWrapper);
            ExcelUtil<SysIpBlacklist> util = new ExcelUtil<SysIpBlacklist>(SysIpBlacklist.class);

            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            String fileName = URLEncoder.encode("IP黑名单", "UTF-8").replaceAll("\\+", "%20");
            response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
            ServletOutputStream out = response.getOutputStream();
            util.exportExcelToStream(list, "IP黑名单", out);
            out.flush();
        } catch (IOException e) {
            logger.error("导出Excel失败", e);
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
}
