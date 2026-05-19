package vip.angryant.project.monitor.controller;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.common.utils.poi.ExcelUtil;
import vip.angryant.framework.aspectj.lang.annotation.Log;
import vip.angryant.framework.aspectj.lang.enums.BusinessType;
import vip.angryant.framework.mybatisplus.util.QueryUtil;
import vip.angryant.framework.web.controller.BaseController;
import vip.angryant.framework.web.entity.AjaxResult;
import vip.angryant.framework.web.page.TableDataInfo;
import vip.angryant.framework.web.page.TableSupport;
import vip.angryant.project.monitor.entity.SysLogininfor;
import vip.angryant.project.monitor.entity.SysOperLog;
import vip.angryant.project.monitor.service.ISysLogininforService;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.List;

/**
 * 系统访问记录
 *
  * @author lgx

 * @date 2020-04-30
 */
@RestController
@RequestMapping("/monitor/logininfor")
public class SysLogininforController extends BaseController
{
    @Autowired
    private ISysLogininforService logininforService;

    @PreAuthorize("@ss.hasPermi('monitor:logininfor:list')")
    @GetMapping("/list")
    public TableDataInfo list(SysLogininfor logininfor){

        QueryWrapper<SysLogininfor> queryWrapper = QueryUtil.buildWrapper(logininfor);
        queryWrapper.orderByDesc("login_time");
        Page<SysLogininfor> page = new Page<>();
        TableSupport.initRequestPage(SysLogininfor.class, page);
        IPage<SysLogininfor> pages = logininforService.selectSysDictDataPage(page, queryWrapper);
        return getDataTable(pages);
    }


    @PreAuthorize("@ss.hasPermi('monitor:logininfor:remove')")
    @Log(title = "登陆日志", businessType = BusinessType.DELETE)
    @DeleteMapping("/{infoIds}")
    public AjaxResult remove(@PathVariable String[] infoIds){
        return toAjax(logininforService.deleteLogininforByIds(infoIds));
    }

    @PreAuthorize("@ss.hasPermi('monitor:logininfor:remove')")
    @Log(title = "登陆日志", businessType = BusinessType.CLEAN)
    @DeleteMapping("/clean")
    public AjaxResult clean(){
        logininforService.cleanLogininfor();
        return AjaxResult.success();
    }

//    @Log(title = "登陆日志", businessType = BusinessType.EXPORT)
//    @PreAuthorize("@ss.hasPermi('monitor:logininfor:export')")
//    @GetMapping("/export")
//    public AjaxResult export(SysLogininfor logininfor){
//        List<SysLogininfor> list = logininforService.selectLogininforList(logininfor);
//        ExcelUtil<SysLogininfor> util = new ExcelUtil<SysLogininfor>(SysLogininfor.class);
//        return util.exportExcel(list, "登陆日志");
//    }

    @Log(title = "登陆日志", businessType = BusinessType.EXPORT)
    @PreAuthorize("@ss.hasPermi('monitor:logininfor:export')")
    @GetMapping("/export")
    public void export(SysLogininfor logininfor, HttpServletResponse response) {
        try {
            List<SysLogininfor> list = logininforService.selectLogininforList(logininfor);
            ExcelUtil<SysLogininfor> util = new ExcelUtil<>(SysLogininfor.class);

            // 设置响应头
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            // 防止中文乱码
            String fileName = URLEncoder.encode("用户数据", "UTF-8").replaceAll("\\+", "%20");
            response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
            // 获取输出流并导出Excel
            ServletOutputStream out = response.getOutputStream();
            util.exportExcelToStream(list, "用户数据",out);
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
     * 初始化查询条件，提供给导出和列表查询等前端条件查询
     * @param sysLogininfor
     * @return com.baomidou.mybatisplus.core.conditions.query.QueryWrapper
     */
    private QueryWrapper<SysLogininfor> initQueryWrapper(SysLogininfor sysLogininfor) {
        QueryWrapper<SysLogininfor> queryWrapper = new  QueryWrapper<>();

        //queryWrapper.eq("del_flag","0");

        if(!StringUtils.isBlank(sysLogininfor.getIpaddr())){
            queryWrapper.like("ipaddr",sysLogininfor.getIpaddr());
        }
        if(!StringUtils.isBlank(sysLogininfor.getStatus())){
            queryWrapper.eq("status",sysLogininfor.getStatus());
        }
        if(!StringUtils.isBlank(sysLogininfor.getUserName())){
            queryWrapper.like("user_name",sysLogininfor.getUserName());
        }
        if(!StringUtils.isBlank(sysLogininfor.getBeginTime()) && !StringUtils.isBlank(sysLogininfor.getEndTime())){
            queryWrapper.between("login_time",sysLogininfor.getBeginTime(),sysLogininfor.getEndTime());
        }

        return  queryWrapper;
    }
}
