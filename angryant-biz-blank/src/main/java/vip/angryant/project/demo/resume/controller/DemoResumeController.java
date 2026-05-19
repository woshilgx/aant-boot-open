package vip.angryant.project.demo.resume.controller;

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
import vip.angryant.project.demo.resume.entity.DemoResume;
import vip.angryant.project.demo.resume.service.IDemoResumeService;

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
 * 个人简历管理Controller
 *
 * @author lgx
 * @date 2025-09-17
 */
@RestController
@RequestMapping("/demo/resume")
public class DemoResumeController extends BaseController {


    @Autowired
    private IDemoResumeService demoResumeService;

    /**
     * 查询个人简历管理 分页查询
     */
    @PreAuthorize("@ss.hasPermi('demo:resume:list')")
    @GetMapping("/page")
    public TableDataInfo page(DemoResume demoResume) {
        QueryWrapper<DemoResume> queryWrapper = QueryUtil.buildWrapper(demoResume);
        Page<DemoResume> page = new Page<>();
        TableSupport.initRequestPage(DemoResume.class, page);
        IPage<DemoResume> pages = demoResumeService.page(page, queryWrapper);
        return getDataTable(pages);
    }

    /**
     * 获取个人简历管理详细信息
     */
    @PreAuthorize("@ss.hasPermi('demo:resume:view')")
    @GetMapping(value = "/detail")
    public AjaxResult detail(@RequestParam("id") String id) {
        return AjaxResult.success(demoResumeService.getById(id));
    }

    /**
     * 新增个人简历管理
     */
    @PreAuthorize("@ss.hasPermi('demo:resume:add')")
    @Log(title = "个人简历管理", businessType = BusinessType.INSERT)
    @PostMapping(value = "/add")
    public AjaxResult add(@Valid @RequestBody DemoResume demoResume) {
         demoResumeService.save(demoResume);
         String id = demoResume.getId();
         AjaxResult ret = AjaxResult.success("ok");
         ret.put("data",id);
         return ret;
    }

    /**
     * 修改个人简历管理
     */
    @PreAuthorize("@ss.hasPermi('demo:resume:edit')")
    @Log(title = "个人简历管理", businessType = BusinessType.UPDATE)
    @RequestMapping(value = "/edit",method = {RequestMethod.POST, RequestMethod.PUT})
    public AjaxResult edit(@Valid @RequestBody DemoResume demoResume) {
        return toAjax(demoResumeService.updateById(demoResume));
    }

    /**
     * 根据id差异更新
     */
    @PreAuthorize("@ss.hasPermi('demo:resume:edit')")
    @Log(title = "个人简历管理", businessType = BusinessType.UPDATE)
    @PostMapping("/editDifferenceById")
    public AjaxResult editDifferenceById(@RequestBody Map<String, String> paramMap) {
        if (!paramMap.containsKey("id")) {
            return  AjaxResult.error("id参数不能为空");
        }

        return toAjax( demoResumeService.update(WrapperUtil.toWrapper(paramMap)));

    }

    /**
     * 删除个人简历管理
     */
    @PreAuthorize("@ss.hasPermi('demo:resume:remove')")
    @Log(title = "个人简历管理", businessType = BusinessType.DELETE)
    @RequestMapping(value = "/delete", method = RequestMethod.POST)
    public AjaxResult delete(@RequestBody Map<String, String[]> requestMap) {
        String[] idsArr = requestMap.get("ids");
        if (idsArr == null || idsArr.length == 0) {
            return AjaxResult.error("参数不能为空");
        }
        return toAjax(demoResumeService.removeByIds(Arrays.asList(idsArr)));
    }

    /**
     * 导出个人简历管理列表
     */
    @Log(title = "个人简历管理", businessType = BusinessType.EXPORT)
    @PreAuthorize("@ss.hasPermi('demo:resume:export')")
    @GetMapping("/export")
    public void export(DemoResume demoResume, HttpServletResponse response) {
        try {
            QueryWrapper<DemoResume> queryWrapper = QueryUtil.buildWrapper(demoResume);
            List<DemoResume> list = demoResumeService.list(queryWrapper);
            ExcelUtil<DemoResume> util = new ExcelUtil<DemoResume>(DemoResume. class);

            // 设置响应头
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            // 防止中文乱码
            String fileName = URLEncoder.encode("个人简历管理", "UTF-8").replaceAll("\\+", "%20");
            response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
            // 获取输出流并导出Excel
            ServletOutputStream out = response.getOutputStream();
            util.exportExcelToStream(list, "个人简历管理",out);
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
     * 导入个人简历管理列表
     */
    @PreAuthorize("@ss.hasPermi('demo:resume:import')")
    @Log(title = "个人简历管理", businessType = BusinessType.IMPORT,methods = "POST")
    @RequestMapping("/importData")
    public AjaxResult importData(@RequestParam(required = false) MultipartFile file, HttpServletRequest request) throws Throwable {
        Object ret = this.demoResumeService.importData(file,DemoResume.class,request,"aa-notice-msg-import");
        if (ret instanceof  AjaxResult){
            return (AjaxResult) ret;
        }
        return AjaxResult.success(ret);
    }

}
