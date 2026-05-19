package vip.angryant.project.system.controller;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.google.common.collect.Maps;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import vip.angryant.common.utils.*;
import vip.angryant.common.utils.poi.ExcelUtil;
import vip.angryant.framework.aspectj.lang.annotation.Log;
import vip.angryant.framework.aspectj.lang.enums.BusinessType;
import vip.angryant.framework.interceptor.annotation.AdminValid;
import vip.angryant.framework.mybatisplus.util.QueryUtil;
import vip.angryant.framework.security.LoginUser;
import vip.angryant.framework.security.service.TokenService;
import vip.angryant.framework.web.controller.BaseController;
import vip.angryant.framework.web.entity.AjaxResult;
import vip.angryant.framework.web.page.TableDataInfo;
import vip.angryant.framework.web.page.TableSupport;
import vip.angryant.project.system.dto.SetUserBusyDto;
import vip.angryant.project.system.entity.SysPost;
import vip.angryant.project.system.entity.SysRole;
import vip.angryant.project.system.entity.SysUser;
import vip.angryant.project.system.entity.SysUserRole;
import vip.angryant.project.system.excel.SysUserImportVo;
import vip.angryant.project.system.mapper.SysUserRoleMapper;
import vip.angryant.project.system.request.NickNameRequest;
import vip.angryant.project.system.service.ISysPostService;
import vip.angryant.project.system.service.ISysRoleService;
import vip.angryant.project.system.service.ISysUserService;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 用户信息
 *
 * @author lgx
 * @date 2020-04-30
 */
@RestController
@RequestMapping("/system/user")
public class SysUserController extends BaseController {
    @Autowired
    private ISysUserService userService;

    @Autowired
    private ISysRoleService roleService;

    @Autowired
    private ISysPostService postService;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private SysUserRoleMapper sysUserRoleMapper;

    @Override
    protected TableDataInfo getDataTable(List<?> list) {
        return super.getDataTable(list);
    }

    /**
     * 获取用户列表
     */
    @PreAuthorize("@ss.hasPermi('system:user:list')")
    @GetMapping("/list")
    public TableDataInfo list(@RequestParam(required = false, value = "selRoleIds[]") String[] selRoleIds, SysUser user) {
        Page<SysUser> page = new Page<>();
        TableSupport.initRequestPage(SysUser.class, page, "u", null);
        if (selRoleIds != null && selRoleIds.length > 0) {
            user.setRoleIds(selRoleIds);
        }
        IPage<SysUser> pages = userService.selectUserPage(page, user);
        pages.getRecords().forEach(i -> {
            i.setIsBusy(userService.isBusy(i.getUserId()));
        });

        List<String> userIds = pages.getRecords().stream().map(i->i.getUserId()).collect(Collectors.toList());

        if(!userIds.isEmpty()){
            QueryWrapper ew = new QueryWrapper<>();
            ew.in("b.user_id",userIds);
            List<SysUserRole> userRoles = sysUserRoleMapper.selectRoleNameByUserIds(ew);

            pages.getRecords().forEach(i -> {
                i.setRoleNames(userRoles.stream().filter(r->r.getUserId().equalsIgnoreCase(i.getUserId())).map(r->r.getRoleName()).collect(Collectors.joining(",")));
            });

        }

        return getDataTable(pages);
    }

    @GetMapping("/nickNameList")
    public AjaxResult nickNameList(NickNameRequest request) {
        if (request.getUserIdList() == null || request.getUserIdList().size() == 0) {
            return AjaxResult.success(new ArrayList<>());
        }

        QueryWrapper ew = new QueryWrapper();

        ew.select("user_id", "nick_name");
        ew.in("user_id", request.getUserIdList());
        return AjaxResult.success(userService.list(ew));
    }

    @Override
    protected AjaxResult toAjax(int rows) {
        return super.toAjax(rows);
    }

    @GetMapping("busy/info")
    public AjaxResult busyInfo() {
        AjaxResult ret = AjaxResult.success("ok");
        String result = userService.busyInfo();
        ret.put("data", result);
        return ret;
    }

    @PostMapping("busy/set/{busy}")
    public AjaxResult setBusy(@PathVariable("busy") String busy) {
        String userId = SecurityUtils.getLoginUser().getUser().getUserId();
        userService.setBusy(userId, busy);
        return AjaxResult.success("ok");
    }

    @PreAuthorize("@ss.hasPermi('system:user:busy')")
    @PostMapping("busy/set/batch/ids")
    public AjaxResult setBusyByIds(@RequestBody SetUserBusyDto data) {
        userService.setBusyByIds(data);
        return AjaxResult.success("ok");
    }

    @Log(title = "用户管理", businessType = BusinessType.EXPORT)
    @PreAuthorize("@ss.hasPermi('system:user:export')")
    @GetMapping("/export")
    public void export(SysUser user, HttpServletResponse response) {
        try {
            List<SysUser> list = userService.selectUserList(user);
            ExcelUtil<SysUser> util = new ExcelUtil<SysUser>(SysUser.class);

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

    @Log(title = "用户管理", businessType = BusinessType.IMPORT)
    @PreAuthorize("@ss.hasPermi('system:user:import')")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception {
        ExcelUtil<SysUser> util = new ExcelUtil<SysUser>(SysUser.class);
        List<SysUser> userList = util.importExcel(file.getInputStream());
        LoginUser loginUser = tokenService.getLoginUser(ServletUtils.getRequest());
        String operName = loginUser.getUsername();
        String message = userService.importUser(userList, updateSupport, operName);
        return AjaxResult.success(message);
    }



    @GetMapping("/importTemplate")
    public AjaxResult importTemplate() {
        ExcelUtil<SysUser> util = new ExcelUtil<SysUser>(SysUser.class);
        return util.importTemplateExcel("用户数据");
    }


    @PreAuthorize("@ss.hasPermi('system:user:import')")
    @RequestMapping("importUser")
    public AjaxResult importUser(@RequestParam(required = false) MultipartFile file, HttpServletRequest request) throws Throwable {
        Object ret = this.userService.importData(file, SysUserImportVo.class,request,"导入数据");
        if (ret instanceof  AjaxResult){
            return (AjaxResult) ret;
        }
        return AjaxResult.success(ret);
    }

    /**
     * 根据用户编号获取详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:user:query')")
    @GetMapping(value = {"/", "/{userId}"})
    public AjaxResult getInfo(@PathVariable(value = "userId", required = false) String userId) {
        AjaxResult ajax = AjaxResult.success();
        ajax.put("roles", roleService.selectRoleAll());
        ajax.put("posts", postService.selectPostAll());
        if (StringUtils.isNotNull(userId)) {
            ajax.put(AjaxResult.DATA_TAG, userService.selectUserById(userId));
            List<String> list1 = postService.selectPostListByUserId(userId);
            List<String> list2 = roleService.selectRoleListByUserId(userId);
            ajax.put("postIds", postService.selectPostListByUserId(userId));
            ajax.put("roleIds", roleService.selectRoleListByUserId(userId));
        }
        return ajax;
    }

    /**
     * 获取过期时间
     * <br/>author: lgx
     * <br/>date: 2022-05-31
     *
     * @return vip.angryant.framework.web.entity.AjaxResult
     */
    @PreAuthorize("@ss.hasPermi('system:user:query')")
    @GetMapping(value = {"/getPasswordTimeout"})
    public AjaxResult getPasswordTimeout() {
        int passwordExpirationTime = PropertiesUtil.get("angryant.passwordExpirationTime", Integer.class, 90);
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DATE, passwordExpirationTime);
        Map<String, Object> map = Maps.newHashMap();
        map.put("passwordTimeout", c.getTime());
        return AjaxResult.success("获取过期时间成功", map);
    }

    /**
     * 新增用户
     */
    @PreAuthorize("@ss.hasPermi('system:user:add')")
    @Log(title = "用户管理", businessType = BusinessType.INSERT)
//    @PostMapping
    public AjaxResult add(@Validated @RequestBody SysUser user) {

        // 是否开启了密码过期时间验证  add by xhq
//        int passwordExpirationTime = PropertiesUtil.get("angryant.passwordExpirationTime", Integer.class, 0);
//        Calendar c = Calendar.getInstance();
//        c.add(Calendar.DATE, passwordExpirationTime);
//        user.setPasswordTimeout(c.getTime());
        user.setCreateBy(SecurityUtils.getUserId());
        boolean valid = PropertiesUtil.get("angryant.password.valid", Boolean.class, false);
        if (valid) {
            String passValidReg = PropertiesUtil.get("angryant.password.validReg", String.class, RegexUtil.PASSWORD);
            boolean ret = Pattern.matches(passValidReg, user.getPassword());
            if (!ret) {
                return AjaxResult.error("密码过于简单，请重新输入");
            }
        }
        user.setPassword(SecurityUtils.encryptPassword(user.getPassword()));
        int ret = userService.insertUser(user);
        if (ret == 1) {
            AjaxResult ar = AjaxResult.success();
            ar.put("data", user.getUserId());
            return ar;
        }
        return AjaxResult.error("失败");
    }


    /**
     * 修改用户
     */
    @PreAuthorize("@ss.hasPermi('system:user:edit')")
    @Log(title = "用户管理", businessType = BusinessType.UPDATE)
    @RequestMapping(method = {RequestMethod.POST, RequestMethod.PUT},value = {"","adminValidCode"})
    @AdminValid(busCode = "editUser",msgTem = "{}正在修改用户，操作验证码：{}")
    public AjaxResult edit(@Validated @RequestBody SysUser user) {
        if (StringUtils.isBlank(user.getUserId())) {
            return this.add(user);
        }
        userService.checkUserAllowed(user);
        user.setUpdateBy(SecurityUtils.getUserId());
        return toAjax(userService.updateUser(user));
    }

    /**
     * 删除用户
     */
    @PreAuthorize("@ss.hasPermi('system:user:remove')")
    @Log(title = "用户管理", businessType = BusinessType.DELETE)
    @RequestMapping(value = "/{userIds}", method = {RequestMethod.POST, RequestMethod.DELETE})
    public AjaxResult remove(@PathVariable String[] userIds) {
        return toAjax(userService.deleteUserByIds(userIds));
    }

    /**
     * 重置密码
     */
    @PreAuthorize("@ss.hasPermi('system:user:edit')")
    @Log(title = "用户管理", businessType = BusinessType.UPDATE)
    @RequestMapping(value = "/resetPwd", method = {RequestMethod.POST, RequestMethod.PUT})
    public AjaxResult resetPwd(@RequestBody SysUser user) {
        userService.checkUserAllowed(user);
//        user.setUpdateBy(SecurityUtils.getUserId());
        return toAjax(userService.resetPwd(user));
    }

    /**
     * 状态修改
     */
    @PreAuthorize("@ss.hasPermi('system:user:changeStatus')")
    @Log(title = "用户管理", businessType = BusinessType.UPDATE)
    @RequestMapping(value = "/changeStatus", method = {RequestMethod.POST, RequestMethod.PUT})
    public AjaxResult changeStatus(@RequestBody SysUser user) {
        userService.checkUserAllowed(user);
        user.setUpdateBy(SecurityUtils.getUserId());
        return toAjax(userService.updateUserStatus(user));
    }

    /**
     * 获取用户列表
     */
    @PreAuthorize("@ss.hasPermi('system:user:list')")
    @GetMapping("/getRoleNames")
    public AjaxResult getRoleNames(String userId) {
        LambdaQueryWrapper<SysUserRole> ew = new LambdaQueryWrapper<>();
        ew.eq(SysUserRole::getUserId,userId);
        List<SysUserRole> list = this.sysUserRoleMapper.selectList(ew);
        if(list.isEmpty()){
            return AjaxResult.success(new ArrayList<>());
        }

        List<String> roleIds = list.stream().map(i->i.getRoleId()).collect(Collectors.toList());
        List<SysRole> ret = this.roleService.listByIds(roleIds);
        List<String> roleNames = ret.stream().map(i->i.getRoleName()).collect(Collectors.toList());

        return AjaxResult.success(roleNames);
    }

    /**
     * 弹框选择用户
     */
    @PreAuthorize("@ss.hasPermi('system:user:list')")
    @GetMapping("/selectUsers")
    public TableDataInfo selectUsers(
            @RequestParam(value = "userIds", required = false) String userIds,
            SysUser user) {

        QueryWrapper<SysUser> queryWrapper = QueryUtil.buildWrapper(user);

        if (StringUtils.isNotEmpty(userIds)) {
            String[] idArray = userIds.split(",");
            if (idArray.length > 0) {
                queryWrapper.in("u.user_id", Arrays.asList(idArray));
            }
        }
        if(StringUtils.isNotBlank(user.getDeptId())){
            queryWrapper.and(wrapper -> wrapper
                    .eq("u.dept_id", user.getDeptId())
                    .or()
                    .apply("u.dept_id IN (SELECT t.dept_id FROM sys_dept t WHERE FIND_IN_SET({0}, ancestors))", user.getDeptId())
            );
        }

        Page<SysUser> page = new Page<>();
        TableSupport.initRequestPage(SysUser.class, page,"u",true);
        IPage<SysUser> pages = userService.selectUsers(page, queryWrapper);

        return getDataTable(pages);
    }
}
