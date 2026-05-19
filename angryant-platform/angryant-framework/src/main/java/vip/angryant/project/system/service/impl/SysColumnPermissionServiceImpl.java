package vip.angryant.project.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import vip.angryant.common.exception.TokenException;
import vip.angryant.common.utils.IdUtils;
import vip.angryant.framework.security.service.TokenService;
import vip.angryant.project.system.entity.SysColumnPermission;
import vip.angryant.project.system.entity.SysUserRole;
import vip.angryant.project.system.mapper.SysColumnPermissionMapper;
import vip.angryant.project.system.mapper.SysUserRoleMapper;
import vip.angryant.project.system.service.ISysColumnPermissionService;
import vip.angryant.project.system.vo.ColumnPermissionVo;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 角色过滤字段Service业务层处理
 *
 * @author xhq
 * @date 2021-03-29
 */
@Service
public class SysColumnPermissionServiceImpl extends ServiceImpl<SysColumnPermissionMapper, SysColumnPermission> implements ISysColumnPermissionService {


    @Autowired
    private TokenService tokenService;


    @Autowired
    private SysUserRoleMapper userRoleMapper;

    @Override
    public List<ColumnPermissionVo> getByUserId(String userId) {
        return baseMapper.getByUserId(userId);
    }

    @Override
    public List<ColumnPermissionVo> getByRoleId(String roleId) {
        return baseMapper.getByRoleId(roleId);
    }

    @Override
    public int addOrUpdate(ColumnPermissionVo[] data) {
        for (ColumnPermissionVo vo : data) {
            int ret = this.baseMapper.updateReadAndEdit(vo.getRoleId(), vo.getTableName(), vo.getColumnName(), vo.getReadable(), vo.getEdit(), vo.getHide());
            if (ret == 0) {
                SysColumnPermission columnPermission = new SysColumnPermission();
                columnPermission.setColumnName(vo.getColumnName());
                columnPermission.setTableName(vo.getTableName());
                columnPermission.setEdit(vo.getEdit());
                columnPermission.setReadable(vo.getReadable());
                columnPermission.setRoleId(vo.getRoleId());
                columnPermission.setId(IdUtils.fastSimpleUUID());
                columnPermission.setRoleId(vo.getRoleId());
                columnPermission.setHide(vo.getHide());
                this.baseMapper.insert(columnPermission);
            }
        }
        List<String> roleList = Arrays.stream(data).map(i->i.getRoleId()).collect(Collectors.toList());
        LambdaQueryWrapper<SysUserRole> ew = new LambdaQueryWrapper<>();
        ew.select(SysUserRole::getUserId);
        ew.in(SysUserRole::getRoleId,roleList);
        List<SysUserRole> userRoles = userRoleMapper.selectList(ew);
        for (SysUserRole userRole : userRoles) {
            if(!"1".equalsIgnoreCase(userRole.getUserId())){
                tokenService.offline(userRole.getUserId());
            }
        }

        return data.length;
    }

    @Override
    public List<ColumnPermissionVo> getAllColPermission(String[] roleIds) {

        QueryWrapper ew = new QueryWrapper();
        ew.in("role_id", roleIds);

        return baseMapper.getByRoleIds(ew);
    }
}
