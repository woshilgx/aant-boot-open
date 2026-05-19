package vip.angryant.project.system.controller;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vip.angryant.common.constant.UserConstants;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.common.utils.poi.ExcelUtil;
import vip.angryant.framework.aspectj.lang.annotation.Log;
import vip.angryant.framework.aspectj.lang.enums.BusinessType;
import vip.angryant.framework.mybatisplus.util.QueryUtil;
import vip.angryant.framework.web.controller.BaseController;
import vip.angryant.framework.web.entity.AjaxResult;
import vip.angryant.framework.web.page.TableDataInfo;
import vip.angryant.framework.web.page.TableSupport;
import vip.angryant.project.system.entity.SysPost;
import vip.angryant.project.system.service.ISysPostService;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.List;

/**
 * 岗位信息操作处理
 *
 * @author lgx
 * @date 2020-04-30
 */
@RestController
@RequestMapping("/system/post")
public class SysPostController extends BaseController {

    @Autowired
    private ISysPostService postService;

    /**
     * 获取岗位列表
     */
    @PreAuthorize("@ss.hasPermi('system:post:list')")
    @GetMapping("/page")
    public TableDataInfo page(SysPost post) {
        //查询条件 自己设置
        QueryWrapper<SysPost> queryWrapper = this.initQueryWrapper(post);

        Page<SysPost> page = new Page<>();
        TableSupport.initRequestPage(SysPost.class, page);
        OrderItem item = OrderItem.asc("post_sort");
        page.getOrders().add(item);
        IPage<SysPost> pages = postService.selectSysPostPage(page, queryWrapper);

        return getDataTable(pages);
    }

    @Log(title = "岗位管理", businessType = BusinessType.EXPORT)
    @PreAuthorize("@ss.hasPermi('system:config:export')")
    @GetMapping("/export")
    public void export(SysPost post, HttpServletResponse response) {
        try {
            QueryWrapper<SysPost> queryWrapper = this.initQueryWrapper(post);
            List<SysPost> list = postService.list(queryWrapper);
            ExcelUtil<SysPost> util = new ExcelUtil<SysPost>(SysPost.class);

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
     * 根据岗位编号获取详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:post:view')")
    @GetMapping(value = "/{postId}")
    public AjaxResult getInfo(@PathVariable String postId) {
        return AjaxResult.success(postService.getById(postId));
    }

    /**
     * 新增岗位
     */
    @PreAuthorize("@ss.hasPermi('system:post:add')")
    @Log(title = "岗位管理", businessType = BusinessType.INSERT)
    @PostMapping("add")
    public AjaxResult add(@Validated @RequestBody SysPost post) {
        if (UserConstants.NOT_UNIQUE.equals(postService.checkPostNameUnique(post))) {
            return AjaxResult.error("新增岗位'" + post.getPostName() + "'失败，岗位名称已存在");
        } else if (UserConstants.NOT_UNIQUE.equals(postService.checkPostCodeUnique(post))) {
            return AjaxResult.error("新增岗位'" + post.getPostName() + "'失败，岗位编码已存在");
        }
        return toAjax(postService.insertPost(post));
    }

    /**
     * 修改岗位
     */
    @PreAuthorize("@ss.hasPermi('system:post:edit')")
    @Log(title = "岗位管理", businessType = BusinessType.UPDATE)
    @PostMapping("edit")
    public AjaxResult edit(@Validated @RequestBody SysPost post) {
        if (UserConstants.NOT_UNIQUE.equals(postService.checkPostNameUnique(post))) {
            return AjaxResult.error("修改岗位'" + post.getPostName() + "'失败，岗位名称已存在");
        } else if (UserConstants.NOT_UNIQUE.equals(postService.checkPostCodeUnique(post))) {
            return AjaxResult.error("修改岗位'" + post.getPostName() + "'失败，岗位编码已存在");
        }
        return toAjax(postService.updatePost(post));
    }

    /**
     * 删除岗位
     */
    @PreAuthorize("@ss.hasPermi('system:post:remove')")
    @Log(title = "岗位管理", businessType = BusinessType.DELETE)
    @RequestMapping(value = "/{postIds}", method = {RequestMethod.POST, RequestMethod.DELETE})
    public AjaxResult remove(@PathVariable String[] postIds) {

        return toAjax(postService.deletePostByIds(postIds));
    }

    /**
     * 获取岗位选择框列表
     */
    @GetMapping("/optionselect")
    public AjaxResult optionselect() {
        List<SysPost> posts = postService.selectPostAll();
        return AjaxResult.success(posts);
    }


    /**
     * 初始化查询条件，提供给导出和列表查询等前端条件查询
     * @param post
     * @return com.baomidou.mybatisplus.core.conditions.query.QueryWrapper
     */
    private QueryWrapper<SysPost> initQueryWrapper(SysPost post) {
        QueryWrapper<SysPost> queryWrapper = new  QueryWrapper<>();

        queryWrapper.eq("del_flag","0");

        if(!StringUtils.isBlank(post.getPostCode())){
            queryWrapper.like("post_code",post.getPostCode());
        }
        if(!StringUtils.isBlank(post.getStatus())){
            queryWrapper.eq("status",post.getStatus());
        }
        if(!StringUtils.isBlank(post.getPostName())){
            queryWrapper.like("post_name",post.getPostName());
        }

        return  queryWrapper;
    }
}
