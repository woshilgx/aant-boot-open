package vip.angryant.project.system.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import vip.angryant.common.utils.ColumnFilterConfig;
import vip.angryant.framework.interceptor.annotation.AdminValid;
import vip.angryant.framework.web.controller.BaseController;
import vip.angryant.framework.web.entity.AjaxResult;
import vip.angryant.project.system.service.IColumnPermissionService;
import vip.angryant.project.system.service.ISysColumnPermissionService;
import vip.angryant.project.system.vo.ColumnPermissionVo;

import java.util.List;

/**
 * 角色过滤字段Controller
 *
 * @author xhq
 * @date 2021-03-29
 */
@RestController
@RequestMapping("/system/SysColumnPermission")
public class SysColumnPermissionController extends BaseController {
    @Autowired
    private ISysColumnPermissionService sysColumnPermissionService;

    @Autowired
    private IColumnPermissionService columnFilterService;

    /**保存角色数据字段权限配置*/
    @PostMapping("save")
    @AdminValid(busCode = "editCol",msgTem = "{}正在修改字段权限，操作验证码：{}")
    public AjaxResult save(@RequestBody ColumnPermissionVo[] data){
        int ret = sysColumnPermissionService.addOrUpdate(data);
        AjaxResult result = AjaxResult.success();
        result.put("data",ret);

        return result;
    }

    /**
     * 获取数据库权限 字段配置
     * @return
     */
    @GetMapping("config/list")
    public AjaxResult getAllFilter() {
        List<ColumnFilterConfig> ret = columnFilterService.getAll();
        return AjaxResult.success(ret);
    }

    /**
     * 获取角色的所有字段权限
     * @param roleId
     * @return
     */
    @GetMapping("list/all")
    public AjaxResult list(@RequestParam("roleId") String roleId) {
        List<ColumnPermissionVo> list = this.sysColumnPermissionService.getByRoleId(roleId);
        return AjaxResult.success(list);
    }

}
