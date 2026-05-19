package vip.angryant.project.system.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vip.angryant.common.utils.SecurityUtils;
import vip.angryant.common.utils.ServletUtils;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.framework.aspectj.lang.annotation.Log;
import vip.angryant.framework.aspectj.lang.enums.BusinessType;
import vip.angryant.framework.security.LoginUser;
import vip.angryant.framework.security.service.TokenService;
import vip.angryant.framework.web.controller.BaseController;
import vip.angryant.framework.web.entity.AjaxResult;
import vip.angryant.project.system.entity.SysMenu;
import vip.angryant.project.system.mapper.SysMenuMapper;
import vip.angryant.project.system.service.ISysMenuService;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 菜单信息
 *
 * @author lgx
 * @date 2020-04-30
 */
@RestController
@RequestMapping("/system/menu")
public class SysMenuController extends BaseController {
    @Autowired
    private ISysMenuService menuService;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private SysMenuMapper menuMapper;

    /**
     * 获取菜单列表
     */
    @PreAuthorize("@ss.hasPermi('system:menu:list')")
    @GetMapping("/list")
    public AjaxResult list(SysMenu menu) {
        LoginUser loginUser = tokenService.getLoginUser(ServletUtils.getRequest());
        String userId = loginUser.getUser().getUserId();
        List<SysMenu> menus = menuService.selectMenuList(menu, userId);
        return AjaxResult.success(menus);
    }

    /**
     * 根据菜单编号获取详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:menu:query')")
    @GetMapping(value = "/{menuId}")
    public AjaxResult getInfo(@PathVariable String menuId) {
        return AjaxResult.success(menuService.selectMenuById(menuId));
    }

    /**
     * 获取菜单下拉树列表
     */
    @GetMapping("/treeselect")
    public AjaxResult treeselect(SysMenu menu) {
        // LoginUser loginUser = tokenService.getLoginUser(ServletUtils.getRequest());
        // String userId = loginUser.getUser().getUserId();
        // List<SysMenu> menus = menuService.selectMenuList(menu, userId);
        List<SysMenu> menus = menuMapper.selectMenuList(menu);
        return AjaxResult.success(menuService.buildMenuTreeSelect(menus));
    }

    /**
     * 加载对应角色菜单列表树
     */
    @GetMapping(value = "/roleMenuTreeselect/{roleId}")
    public AjaxResult roleMenuTreeselect(@PathVariable("roleId") String roleId) {
        // LoginUser loginUser = tokenService.getLoginUser(ServletUtils.getRequest());
        // List<SysMenu> menus =
        // menuService.selectMenuList(loginUser.getUser().getUserId());
        List<SysMenu> menus = menuMapper.selectMenuList(new SysMenu());
        AjaxResult ajax = AjaxResult.success();
        ajax.put("checkedKeys", menuService.selectMenuListByRoleId(roleId));
        ajax.put("menus", menuService.buildMenuTreeSelect(menus));
        return ajax;
    }

    /**
     * 新增菜单
     */
    @PreAuthorize("@ss.hasPermi('system:menu:add')")
    @Log(title = "菜单管理", businessType = BusinessType.INSERT)
    // @PostMapping
    public AjaxResult add(@Validated @RequestBody SysMenu menu) {
        // if (UserConstants.NOT_UNIQUE.equals(menuService.checkMenuNameUnique(menu)))
        // {
        // return AjaxResult.error("新增菜单'" + menu.getMenuName() + "'失败，菜单名称已存在");
        // }
        menu.setCreateBy(SecurityUtils.getUsername());
        return toAjax(menuService.insertMenu(menu));
    }

    /**
     * 修改菜单
     */
    @PreAuthorize("@ss.hasPermi('system:menu:edit')")
    @Log(title = "菜单管理", businessType = BusinessType.UPDATE)
    @RequestMapping(method = { RequestMethod.POST, RequestMethod.PUT })
    public AjaxResult edit(@Validated @RequestBody SysMenu menu) {
        // if (UserConstants.NOT_UNIQUE.equals(menuService.checkMenuNameUnique(menu)))
        // {
        // return AjaxResult.error("修改菜单'" + menu.getMenuName() + "'失败，菜单名称已存在");
        // }
        if (StringUtils.isBlank(menu.getMenuId())) {
            return this.add(menu);
        }
        menu.setUpdateBy(SecurityUtils.getUsername());
        return toAjax(menuService.updateMenu(menu));
    }

    /**
     * 删除菜单
     */
    @PreAuthorize("@ss.hasPermi('system:menu:remove')")
    @Log(title = "菜单管理", businessType = BusinessType.DELETE)
    @RequestMapping(value = "/{menuId}", method = { RequestMethod.POST, RequestMethod.DELETE })
    public AjaxResult remove(@PathVariable("menuId") String menuId) {
        if (menuService.hasChildByMenuId(menuId)) {
            return AjaxResult.error("存在子菜单,不允许删除");
        }
        if (menuService.checkMenuExistRole(menuId)) {
            List<String> roleNames = menuService.selectRoleNamesByMenuId(menuId);
            String roleNameStr = roleNames.stream().collect(Collectors.joining("、"));
            return AjaxResult.error("菜单已分配给角色【" + roleNameStr + "】，请先到角色管理中解除关联后再删除");
        }
        return toAjax(menuService.deleteMenuById(menuId));
    }
}
