package vip.angryant.project.system.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import vip.angryant.project.system.entity.SysColumnPermission;
import vip.angryant.project.system.vo.ColumnPermissionVo;

import java.util.List;

/**
 * 角色过滤字段Service接口
 *
 * @author xhq
 * @date 2021-03-29
 */
public interface ISysColumnPermissionService extends IService<SysColumnPermission> {

    List<ColumnPermissionVo> getByUserId(String userId);

    List<ColumnPermissionVo> getByRoleId(String roleId);

    int addOrUpdate(ColumnPermissionVo[] data);

    List<ColumnPermissionVo> getAllColPermission(String[] roleIds);
}
