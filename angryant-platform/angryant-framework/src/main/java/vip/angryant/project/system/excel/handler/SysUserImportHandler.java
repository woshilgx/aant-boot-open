package vip.angryant.project.system.excel.handler;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import vip.angryant.common.exception.CustomException;
import vip.angryant.common.utils.IdUtils;
import vip.angryant.common.utils.PasswordUtil;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.framework.excel.IImportHandler;
import vip.angryant.framework.excel.ImportContext;
import vip.angryant.project.system.entity.SysDept;
import vip.angryant.project.system.entity.SysRole;
import vip.angryant.project.system.entity.SysUser;
import vip.angryant.project.system.entity.SysUserRole;
import vip.angryant.project.system.excel.SysUserImportVo;
import vip.angryant.project.system.mapper.SysUserMapper;
import vip.angryant.project.system.mapper.SysUserRoleMapper;
import vip.angryant.project.system.service.ISysDeptService;
import vip.angryant.project.system.service.ISysRoleService;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class SysUserImportHandler implements IImportHandler<SysUserMapper, SysUserImportVo> {

    @Autowired
    private ISysRoleService sysRoleService;


    @Autowired
    private SysUserRoleMapper userRoleMapper;


    @Autowired
    private ISysDeptService deptService;


    @Override
    @Transactional
    public Object importData(SysUserImportVo data, ImportContext<SysUserImportVo> context, SysUserMapper areaMapper) throws Throwable {


        if (StringUtils.isBlank(data.getUserName())){
            throw new CustomException("姓名为空");
        }

        if (StringUtils.isBlank(data.getPhone())){
            throw new CustomException("手机号码为空");
        }

        if (StringUtils.isBlank(data.getZhanghao())){
            throw new CustomException("账号为空");
        }

        if (StringUtils.isBlank(data.getDeptName())){
            throw new CustomException("部门为空");
        }

        List<SysDept> deptList = context.getParam("deptList");
        List<SysRole> roleList = context.getParam("roleList");
        SysUser user = new SysUser();
        user.setUserName(data.getUserName());
        user.setUserId(IdUtils.nanoId());

        user.setPassword(PasswordUtil.encryptPassword(data.getPass()));
        user.setNickName(data.getUserName());
        user.setUserName(data.getZhanghao());
        user.setPhonenumber(data.getPhone());
        if(StringUtils.isNotBlank(data.getDeptName())){
            SysDept dept = deptList.stream().filter(i->i.getDeptName().equalsIgnoreCase(data.getDeptName())).findFirst().orElse(null);
            if (dept == null){
                throw new CustomException("部门不存在：" + data.getDeptName());
            }
            user.setDeptId(dept.getDeptId());
        }

        if(StringUtils.isNotBlank(data.getRoleName())){
            String roles[] = data.getRoleName().split(",｜，");
            List<SysRole> target = roleList.stream().filter(i-> Arrays.asList(roles).indexOf(i.getRoleName()) >= 0).collect(Collectors.toList());
            if (target.isEmpty()){
                throw new CustomException("角色不存在：" + data.getRoleName());
            }
            for (SysRole role :
                    target) {
                SysUserRole userRole = new SysUserRole();
                userRole.setUserId(user.getUserId());
                userRole.setRoleId(role.getRoleId());
                userRoleMapper.insert(userRole);
            }
        }


        user.setRemark("后台导入");

        areaMapper.insert(user);


        return null;
    }

    @Override
    public Object preHandler(ImportContext<SysUserImportVo> context) throws Throwable {
        List<SysDept> deptList = deptService.list();

        List<SysRole> roleList = sysRoleService.list();
        context.addParam("deptList",deptList);
        context.addParam("roleList",roleList);

        return IImportHandler.super.preHandler(context);
    }


}
