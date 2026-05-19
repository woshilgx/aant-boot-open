package vip.angryant.project.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import vip.angryant.project.system.entity.SysRoleMenu;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 角色与菜单关联表 数据层
 *
 * @author lgx
 * 
 * @date 2020-04-30
 */
@Repository
public interface SysRoleMenuMapper extends BaseMapper<SysRoleMenu> {
    /**
     * 查询菜单使用数量
     *
     * @param menuId 菜单ID
     * @return 结果
     */
    public int checkMenuExistRole(String menuId);

    /**
     * 查询菜单已分配的角色名称列表
     *
     * @param menuId 菜单ID
     * @return 角色名称列表
     */
    public List<String> selectRoleNamesByMenuId(String menuId);

    /**
     * 通过角色ID删除角色和菜单关联
     *
     * @param roleId 角色ID
     * @return 结果
     */
    public int deleteRoleMenuByRoleId(String roleId);

    /**
     * 批量新增角色菜单信息
     *
     * @param roleMenuList 角色菜单列表
     * @return 结果
     */
    public int batchRoleMenu(List<SysRoleMenu> roleMenuList);
}
