package vip.angryant.project.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import org.springframework.context.ApplicationContext;
import vip.angryant.common.constant.UserConstants;
import vip.angryant.common.exception.CustomException;
import vip.angryant.common.utils.IdUtils;
import vip.angryant.common.utils.PropertiesUtil;
import vip.angryant.common.utils.SecurityUtils;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.framework.aspectj.lang.annotation.DataScope;
import vip.angryant.framework.web.entity.TreeSelect;
import vip.angryant.project.system.callback.IDeptFilterCallBack;
import vip.angryant.project.system.entity.SysDept;
import vip.angryant.project.system.entity.SysUser;
import vip.angryant.project.system.entity.SysUserRole;
import vip.angryant.project.system.mapper.SysDeptMapper;
import vip.angryant.project.system.mapper.SysUserRoleMapper;
import vip.angryant.project.system.service.ISysDeptService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import vip.angryant.project.system.service.ISysUserService;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 部门管理 服务实现
 *
 * @author lgx
 * @date 2020-04-30
 */
@Service
public class SysDeptServiceImpl extends ServiceImpl<SysDeptMapper, SysDept> implements ISysDeptService {


    @Autowired
    private SysDeptMapper deptMapper;


    @Autowired(required = false)
    private IDeptFilterCallBack deptFilterCallBack;

    /**
     * 查询部门管理数据
     *
     * @param dept 部门信息
     * @return 部门信息集合
     */
    @Override
    @DataScope(deptAlias = "dept", userAlias = "u", selectTabelAlias = "d")
    public List<SysDept> selectDeptList(SysDept dept) {
        return deptMapper.selectDeptList(dept);
    }

    /**
     * 查询部门管理数据
     *
     * @param dept 部门信息
     * @return 部门信息集合
     */
    @Override
    @DataScope(deptAlias = "dept", userAlias = "u", selectTabelAlias = "d")
    public List<SysDept> selectDeptListByDataScope(SysDept dept) {
        //超级管理员查询所有部门，其他只能查看到当前部门以及部门一下数据
       String  datascopeOpen = PropertiesUtil.get("angryant.datascope.dept",String.class,"dept");
        if (SecurityUtils.getUsername().equals("admin") ||
                SecurityUtils.isAdmin(SecurityUtils.getUserId()) || dept.getSearchAll()
             || "all".equals(datascopeOpen)){
            return deptMapper.selectDeptList(dept);
        }else{

            if(deptFilterCallBack != null){
                List<String> roleIds = deptFilterCallBack.getRoleIds();
                if(!Arrays.stream(SecurityUtils.getLoginUser().getUser().getRoleIds()).filter(i->roleIds.indexOf(i) >=0).collect(Collectors.toList()).isEmpty()){
                    return deptMapper.selectDeptList(dept);
                }
            }

            String deptId = SecurityUtils.getLoginUser().getUser().getDeptId();
            SysDept sysDept = deptMapper.selectDeptById(deptId);
            List<SysDept> list = deptMapper.selectChildrenDeptById(deptId);

            List<SysDept> all = Lists.newArrayList();
            all.add(sysDept);
            all.addAll(list);

            return all;
        }

        //return deptMapper.selectDeptList(dept);
    }

    /**
     * 构建前端所需要树结构
     *
     * @param depts 部门列表
     * @return 树结构列表
     */
    @Override
    public List<SysDept> buildDeptTree(List<SysDept> depts) {
        List<SysDept> returnList = new ArrayList<SysDept>();
        List<String> tempList = new ArrayList<String>();
        for (SysDept dept : depts) {
            tempList.add(dept.getDeptId());
        }
        for (Iterator<SysDept> iterator = depts.iterator(); iterator.hasNext(); ) {
            SysDept dept = (SysDept) iterator.next();
            // 如果是顶级节点, 遍历该父节点的所有子节点
            if (!tempList.contains(dept.getParentId())) {
                recursionFn(depts, dept);
                returnList.add(dept);
            }
        }
        if (returnList.isEmpty()) {
            returnList = depts;
        }
        return returnList;
    }

    /**
     * 构建前端所需要下拉树结构
     *
     * @param depts 部门列表
     * @return 下拉树结构列表
     */
    @Override
    public List<TreeSelect> buildDeptTreeSelect(List<SysDept> depts) {
        List<SysDept> deptTrees = buildDeptTree(depts);
        return deptTrees.stream().map(TreeSelect::new).collect(Collectors.toList());
    }

    /**
     * 根据角色ID查询部门树信息
     *
     * @param roleId 角色ID
     * @return 选中部门列表
     */
    @Override
    public List<Integer> selectDeptListByRoleId(String roleId) {
        return deptMapper.selectDeptListByRoleId(roleId);
    }

    /**
     * 根据部门ID查询信息
     *
     * @param deptId 部门ID
     * @return 部门信息
     */
    @Override
    public SysDept selectDeptById(String deptId) {
        return deptMapper.selectDeptById(deptId);
    }

    /**
     * 是否存在子节点
     *
     * @param deptId 部门ID
     * @return 结果
     */
    @Override
    public boolean hasChildByDeptId(String deptId) {
        int result = deptMapper.hasChildByDeptId(deptId);
        return result > 0 ? true : false;
    }

    /**
     * 查询部门是否存在用户
     *
     * @param deptId 部门ID
     * @return 结果 true 存在 false 不存在
     */
    @Override
    public boolean checkDeptExistUser(String deptId) {
        int result = deptMapper.checkDeptExistUser(deptId);
        return result > 0 ? true : false;
    }

    /**
     * 校验部门名称是否唯一
     *
     * @param dept 部门信息
     * @return 结果
     */
    @Override
    public String checkDeptNameUnique(SysDept dept) {
        String deptId = StringUtils.isNull(dept.getDeptId()) ? "" : dept.getDeptId();
        SysDept info = deptMapper.checkDeptNameUnique(dept.getDeptName(), dept.getParentId());
        if (StringUtils.isNotNull(info) && !info.getDeptId().equals(deptId)) {
            return UserConstants.NOT_UNIQUE;
        }
        return UserConstants.UNIQUE;
    }

    /**
     * 新增保存部门信息
     *
     * @param dept 部门信息
     * @return 结果
     */
    @Override
    public int insertDept(SysDept dept) {
        SysDept info = deptMapper.selectDeptById(dept.getParentId());
        // 如果父节点不为正常状态,则不允许新增子节点
        if (!UserConstants.DEPT_NORMAL.equals(info.getStatus())) {
            throw new CustomException("部门停用，不允许新增");
        }
        dept.setDeptId(Long.toString(System.nanoTime()));
        dept.setAncestors(info.getAncestors() + "," + dept.getParentId());
        return deptMapper.insertDept(dept);
    }

    /**
     * 修改保存部门信息
     *
     * @param dept 部门信息
     * @return 结果
     */
    @Override
    public int updateDept(SysDept dept) {
        SysDept newParentDept = deptMapper.selectDeptById(dept.getParentId());
        SysDept oldDept = deptMapper.selectDeptById(dept.getDeptId());
        String parentId = dept.getParentId();
        if (StringUtils.isBlank(parentId) || "0".equalsIgnoreCase(parentId)) {
            // 处理一级部门
            dept.setAncestors("0");
            dept.setDeep(0);
        } else if (StringUtils.isNotNull(newParentDept) && StringUtils.isNotNull(oldDept)) {

            String ancestors = newParentDept.getAncestors();
            List<String> parents = new ArrayList(Arrays.asList(ancestors.split(",")));

            if(parents.indexOf(dept.getDeptId()) >= 0){
                throw new CustomException("不能移动到自己的下级部门");
            }

            parents.add(newParentDept.getDeptId());
            parents.remove(dept.getDeptId());
            parents = parents.stream().distinct().collect(Collectors.toList());

            String newAncestors = parents.stream().collect(Collectors.joining(","));
            String oldAncestors = oldDept.getAncestors();
            dept.setDeep(newParentDept.getDeep() + 1);
            dept.setAncestors(newAncestors);
            updateDeptChildren(dept.getDeptId(), newAncestors, oldAncestors, dept.getDeep() + 1);
        }
        int result = deptMapper.updateDept(dept);
        if (UserConstants.DEPT_NORMAL.equals(dept.getStatus())) {
            // 如果该部门是启用状态，则启用该部门的所有上级部门
            updateParentDeptStatus(dept);
        }
        return result;
    }

    /**
     * 修改该部门的父级部门状态
     *
     * @param dept 当前部门
     */
    private void updateParentDeptStatus(SysDept dept) {
        String updateBy = dept.getUpdateBy();
        dept = deptMapper.selectDeptById(dept.getDeptId());
        dept.setUpdateBy(updateBy);
        deptMapper.updateDeptStatus(dept);
    }

    /**
     * 修改子元素关系
     *
     * @param deptId       被修改的部门ID
     * @param newAncestors 新的父ID集合
     * @param oldAncestors 旧的父ID集合
     */
    public void updateDeptChildren(String deptId, String newAncestors, String oldAncestors, int deep) {
        List<SysDept> children = deptMapper.selectChildrenDeptById(deptId);
        for (SysDept child : children) {
            child.setAncestors(child.getAncestors().replace(oldAncestors, newAncestors));
            child.setDeep(deep);
        }
        if (children.size() > 0) {
            deptMapper.updateDeptChildren(children);
        }
    }

    public static void main(String[] args) {

    }

    /**
     * 删除部门管理信息
     *
     * @param deptId 部门ID
     * @return 结果
     */
    @Override
    public int deleteDeptById(String deptId) {
        return deptMapper.deleteDeptById(deptId);
    }

    @Override
    public List<SysDept> getByDeep(int deep) {
        return baseMapper.getByDeep(deep);
    }

    @Override
    public List<SysDept> getChildren(String deptId, boolean includeSelf) {
        LambdaQueryWrapper<SysDept> ew = new LambdaQueryWrapper<>();
        ew.apply("find_in_set({0},ancestors)",deptId);
        if (includeSelf){
            ew.or().eq(SysDept::getDeptId,deptId);
        }
        return this.baseMapper.selectList(ew);
    }

    @Override
    public List<SysDept> getChildren(List<String> deptIds, boolean includeSelf) {
        if(deptIds == null || deptIds.isEmpty()){
            return new ArrayList<>();
        }

        LambdaQueryWrapper<SysDept> ew = new LambdaQueryWrapper<>();
        for (String deptId :deptIds) {
            ew.or().apply("find_in_set({0},ancestors)",deptId);
        }

        if(includeSelf){
            ew.or().in(SysDept::getDeptId,deptIds);
        }


        return list(ew);
    }

    /**
     * 根据部门ID列表查询部门列表（用于显示接收对象）
     * 使用 MyBatis-Plus 的 listByIds 方法批量查询
     *
     * @param deptIds 部门ID列表
     * @return 部门列表
     */
    @Override
    public List<SysDept> selectDeptByIds(List<String> deptIds) {
        if (deptIds == null || deptIds.isEmpty()) {
            return new ArrayList<>();
        }

        // 使用 MyBatis-Plus 的 listByIds 方法批量查询
        return this.listByIds(deptIds);
    }

    /**
     * 递归列表
     */
    private void recursionFn(List<SysDept> list, SysDept t) {
        // 得到子节点列表
        List<SysDept> childList = getChildList(list, t);
        t.setChildren(childList);
        for (SysDept tChild : childList) {
            if (hasChild(list, tChild)) {
                // 判断是否有子节点
                Iterator<SysDept> it = childList.iterator();
                while (it.hasNext()) {
                    SysDept n = (SysDept) it.next();
                    recursionFn(list, n);
                }
            }
        }
    }

    /**
     * 得到子节点列表
     */
    private List<SysDept> getChildList(List<SysDept> list, SysDept t) {
        List<SysDept> tlist = new ArrayList<SysDept>();
        Iterator<SysDept> it = list.iterator();
        while (it.hasNext()) {
            SysDept n = (SysDept) it.next();
            if (StringUtils.isNotNull(n.getParentId()) && StringUtils.equals(n.getParentId(), t.getDeptId())) {
                tlist.add(n);
            }
        }
        return tlist;
    }

    /**
     * 判断是否有子节点
     */
    private boolean hasChild(List<SysDept> list, SysDept t) {
        return getChildList(list, t).size() > 0 ? true : false;
    }
}
