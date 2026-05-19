package vip.angryant.framework.web.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vip.angryant.common.utils.SecurityUtils;
import vip.angryant.framework.web.entity.AjaxResult;
import vip.angryant.project.system.service.ISysColumnPermissionService;
import vip.angryant.project.system.vo.ColumnPermissionVo;

import java.util.ArrayList;
import java.util.List;

/**
 * @author xhq
 * @version 1.0.0
 * @ClassName ColumnPermissionController.java
 * @Description TODO 字段权限结构
 * @createTime 2021年04月28日 22:50:00
 */
@RestController
@RequestMapping("common/column/permission")
public class ColumnPermissionController {

    @Autowired
    private ISysColumnPermissionService columnPermissionService;

    /**
     * 获取无修改权限的字段名称
     *
     * @return vip.angryant.framework.web.entity.AjaxResult
     * @author xhq
     * @date 2021-05-07 14:37
     **/
    @GetMapping("config")
    public AjaxResult getStructure() {
        if(SecurityUtils.getLoginUser().getUser().getRoleIds() == null || SecurityUtils.getLoginUser().getUser().getRoleIds().length==0){
            return AjaxResult.success(new ArrayList<>());
        }
        List<ColumnPermissionVo> confList = columnPermissionService.getAllColPermission(SecurityUtils.getLoginUser().getUser().getRoleIds());
        return AjaxResult.success(confList);

    }
}
