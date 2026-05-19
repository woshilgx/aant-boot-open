package vip.angryant.project.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vip.angryant.common.constant.UserConstants;
import vip.angryant.common.utils.SecurityUtils;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.common.utils.poi.ExcelUtil;
import vip.angryant.framework.aspectj.lang.annotation.Log;
import vip.angryant.framework.aspectj.lang.enums.BusinessType;
import vip.angryant.framework.interceptor.annotation.AdminValid;
import vip.angryant.framework.web.controller.BaseController;
import vip.angryant.framework.web.entity.AjaxResult;
import vip.angryant.framework.web.page.TableDataInfo;
import vip.angryant.framework.web.page.TableSupport;
import vip.angryant.project.system.entity.SysRole;
import vip.angryant.project.system.service.ISysRoleService;

import java.util.List;

/**
 * 角色信息
 *
 * @author lgx
 * @date 2020-04-30
 */
@RestController
@RequestMapping("/system/role")
public class SysRoleController extends BaseController {
    @Autowired
    private ISysRoleService roleService;

    @PreAuthorize("@ss.hasPermi('system:role:list')")
    @GetMapping("/list")
    public TableDataInfo list(SysRole role) {
        QueryWrapper<SysRole> queryWrapper = this.initQueryWrapper(role);
        Page<SysRole> page = new Page<>();
        TableSupport.initRequestPage(SysRole.class, page,"",false);
        queryWrapper.lambda().orderByAsc(SysRole::getRoleSort);
        IPage<SysRole> pages = roleService.selectPage(page, queryWrapper);
        return getDataTable(pages);
    }

    @Log(title = "角色管理", businessType = BusinessType.EXPORT)
    @PreAuthorize("@ss.hasPermi('system:role:export')")
    @GetMapping("/export")
    public AjaxResult export(SysRole role) {
        List<SysRole> list = roleService.selectRoleList(role);
        ExcelUtil<SysRole> util = new ExcelUtil<SysRole>(SysRole.class);
        return util.exportExcel(list, "角色数据");
    }

    /**
     * 根据角色编号获取详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:role:query')")
    @GetMapping(value = "/{roleId}")
    public AjaxResult getInfo(@PathVariable String roleId) {
        return AjaxResult.success(roleService.selectRoleById(roleId));
    }

    /**
     * 新增角色
     */
    @PreAuthorize("@ss.hasPermi('system:role:add')")
    @Log(title = "角色管理", businessType = BusinessType.INSERT)
//    @PostMapping
    public AjaxResult add(@Validated @RequestBody SysRole role) {
        if (UserConstants.NOT_UNIQUE.equals(roleService.checkRoleNameUnique(role))) {
            return AjaxResult.error("新增角色'" + role.getRoleName() + "'失败，角色名称已存在");
        } else if (UserConstants.NOT_UNIQUE.equals(roleService.checkRoleKeyUnique(role))) {
            return AjaxResult.error("新增角色'" + role.getRoleKey() + "'失败，角色编码已存在");
        }
        role.setCreateBy(SecurityUtils.getUserId());
        return toAjax(roleService.insertRole(role));

    }

    /**
     * 修改保存角色
     */
    @PreAuthorize("@ss.hasPermi('system:role:edit')")
    @Log(title = "角色管理", businessType = BusinessType.UPDATE)
    @RequestMapping(method = {RequestMethod.POST, RequestMethod.PUT},value = {"","adminValidCode"})
    @AdminValid(busCode = "editRole",msgTem = "{}正在修改角色，操作验证码：{}")
    public AjaxResult edit(@Validated @RequestBody SysRole role) {
        if (StringUtils.isBlank(role.getRoleId())) {
            return this.add(role);
        }
        roleService.checkRoleAllowed(role);
        if (UserConstants.NOT_UNIQUE.equals(roleService.checkRoleNameUnique(role))) {
            return AjaxResult.error("修改角色'" + role.getRoleName() + "'失败，角色名称已存在");
        } else if (UserConstants.NOT_UNIQUE.equals(roleService.checkRoleKeyUnique(role))) {
            return AjaxResult.error("修改角色'" + role.getRoleName() + "'失败，角色权限已存在");
        }
        role.setUpdateBy(SecurityUtils.getUserId());
        return toAjax(roleService.updateRole(role));
    }

    /**
     * 修改保存数据权限
     */
    @PreAuthorize("@ss.hasPermi('system:role:edit')")
    @Log(title = "角色管理", businessType = BusinessType.UPDATE)
    @RequestMapping(value = "/dataScope", method = {RequestMethod.POST, RequestMethod.PUT})
    public AjaxResult dataScope(@RequestBody SysRole role) {
        roleService.checkRoleAllowed(role);
        return toAjax(roleService.authDataScope(role));
    }

    /**
     * 状态修改
     */
    @PreAuthorize("@ss.hasPermi('system:role:edit')")
    @Log(title = "角色管理", businessType = BusinessType.UPDATE)
    @RequestMapping(value = "/changeStatus", method = {RequestMethod.POST, RequestMethod.PUT})
    public AjaxResult changeStatus(@RequestBody SysRole role) {
        roleService.checkRoleAllowed(role);
        role.setUpdateBy(SecurityUtils.getUserId());
        return toAjax(roleService.updateRoleStatus(role));
    }

    /**
     * 删除角色
     */
    @PreAuthorize("@ss.hasPermi('system:role:remove')")
    @Log(title = "角色管理", businessType = BusinessType.DELETE)
    @RequestMapping(value = "/{roleIds}", method = {RequestMethod.POST, RequestMethod.DELETE})
    public AjaxResult remove(@PathVariable String[] roleIds) {
        return toAjax(roleService.deleteRoleByIds(roleIds));
    }

    /**
     * 获取角色选择框列表
     */
    @PreAuthorize("@ss.hasPermi('system:role:query')")
    @GetMapping("/optionselect")
    public AjaxResult optionselect() {
        return AjaxResult.success(roleService.selectRoleAll());
    }


    /**
     * 初始化查询条件，提供给导出和列表查询等前端条件查询
     *
     * @param role
     * @return com.baomidou.mybatisplus.core.conditions.query.QueryWrapper
     */
    private QueryWrapper<SysRole> initQueryWrapper(SysRole role) {
        QueryWrapper<SysRole> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("del_flag", "0");

        if (!StringUtils.isBlank(role.getRoleName())) {
            queryWrapper.like("role_name", role.getRoleName());
        }
        if (!StringUtils.isBlank(role.getStatus())) {
            queryWrapper.eq("status", role.getStatus());
        }
        if (!StringUtils.isBlank(role.getRoleKey())) {
            queryWrapper.like("role_key", role.getRoleKey());
        }
        if (!StringUtils.isBlank(role.getBeginTime()) && !StringUtils.isBlank(role.getEndTime())) {
            queryWrapper.between("create_time", role.getBeginTime(), role.getEndTime());
        }

        return queryWrapper;
    }
}
