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
import vip.angryant.project.system.entity.SysIpWarn;
import vip.angryant.project.system.service.ISysIpWarnService;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * IP预警记录Controller
 *
 * @author lgx
 * @date 2026-04-06
 */
@RestController
@RequestMapping("/system/ipWarn")
public class SysIpWarnController extends BaseController {

    @Autowired
    private ISysIpWarnService sysIpWarnService;

    /**
     * 查询IP预警记录分页列表
     */
    @PreAuthorize("@ss.hasPermi('sys:ipWarn:list')")
    @GetMapping("/page")
    public TableDataInfo page(SysIpWarn query) {
        QueryWrapper<SysIpWarn> queryWrapper = QueryUtil.buildWrapper(query);
        Page<SysIpWarn> page = new Page<>();
        TableSupport.initRequestPage(SysIpWarn.class, page);
        IPage<SysIpWarn> pages = sysIpWarnService.page(page, queryWrapper);
        return getDataTable(pages);
    }

    /**
     * 获取IP预警记录详细信息
     */
    @PreAuthorize("@ss.hasPermi('sys:ipWarn:view')")
    @GetMapping(value = "/detail")
    public AjaxResult detail(@RequestParam("id") String id) {
        return AjaxResult.success(sysIpWarnService.getById(id));
    }

    /**
     * 忽略预警
     */
    @PreAuthorize("@ss.hasPermi('sys:ipWarn:handle')")
    @Log(title = "IP预警忽略", businessType = BusinessType.UPDATE)
    @PostMapping("/ignore")
    public AjaxResult ignore(@RequestBody Map<String, String> paramMap) {
        String id = paramMap.get("id");
        String remark = paramMap.get("remark");
        if (id == null || id.isEmpty()) {
            return AjaxResult.error("id参数不能为空");
        }
        return toAjax(sysIpWarnService.ignoreById(id, remark));
    }

    /**
     * 删除IP预警记录
     */
    @PreAuthorize("@ss.hasPermi('sys:ipWarn:remove')")
    @Log(title = "IP预警记录", businessType = BusinessType.DELETE)
    @RequestMapping(value = "/delete", method = RequestMethod.POST)
    public AjaxResult delete(@RequestBody Map<String, String[]> requestMap) {
        String[] idsArr = requestMap.get("ids");
        if (idsArr == null || idsArr.length == 0) {
            return AjaxResult.error("参数不能为空");
        }
        return toAjax(sysIpWarnService.removeByIds(Arrays.asList(idsArr)));
    }

    /**
     * 导出IP预警记录列表
     */
    @Log(title = "IP预警记录", businessType = BusinessType.EXPORT)
    @PreAuthorize("@ss.hasPermi('sys:ipWarn:export')")
    @GetMapping("/export")
    public void export(SysIpWarn query, HttpServletResponse response) {
        try {
            QueryWrapper<SysIpWarn> queryWrapper = QueryUtil.buildWrapper(query);
            List<SysIpWarn> list = sysIpWarnService.list(queryWrapper);
            ExcelUtil<SysIpWarn> util = new ExcelUtil<SysIpWarn>(SysIpWarn.class);

            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            String fileName = URLEncoder.encode("IP预警记录", "UTF-8").replaceAll("\\+", "%20");
            response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
            ServletOutputStream out = response.getOutputStream();
            util.exportExcelToStream(list, "IP预警记录", out);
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
