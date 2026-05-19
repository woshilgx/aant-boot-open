package vip.angryant.framework.security.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import vip.angryant.common.enums.UserStatus;
import vip.angryant.common.exception.BaseException;
import vip.angryant.common.utils.PropertiesUtil;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.framework.exception.SysUserLockedException;
import vip.angryant.framework.security.LoginUser;
import vip.angryant.project.system.entity.SysDept;
import vip.angryant.project.system.entity.SysUser;
import vip.angryant.project.system.entity.SysUserRole;
import vip.angryant.project.system.mapper.SysUserRoleMapper;
import vip.angryant.project.system.service.ISysDeptService;
import vip.angryant.project.system.service.ISysUserService;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户验证处理
 *
 * @author lgx
 * @date 2020-04-30
 */
@Service
public class UserDetailsServiceImpl implements UserDetailsService {
    private static final Logger log = LoggerFactory.getLogger(UserDetailsServiceImpl.class);

    @Autowired
    private ISysUserService userService;
    @Autowired
    private SysPermissionService permissionService;
    @Autowired
    private ISysDeptService deptService;

    @Autowired
    private SysUserRoleMapper userRoleMapper;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        SysUser user = userService.selectUserByUserName(username);

        if (StringUtils.isNull(user)) {
            log.info("登录用户：{} 不存在.", username);
            throw new UsernameNotFoundException("登录用户：" + username + " 不存在");
        } else if (UserStatus.DELETED.getCode().equals(user.getStatus())) {
            log.info("登录用户：{} 已被删除.", username);
            throw new BaseException("对不起，您的账号：" + username + " 已被删除");
        } else if (UserStatus.DISABLE.getCode().equals(user.getStatus())) {
            log.info("登录用户：{} 已被停用.", username);
            throw new BaseException("对不起，您的账号：" + username + " 已停用");
        }

        // 配置的超过登录失败次数的时长（分钟）
        int lockDuration = PropertiesUtil.get("angryant.userLockDuration", Integer.class, 0);
        // 登录失败最大次数
        int userLoginFailCount = PropertiesUtil.get("angryant.userLoginFailCount", Integer.class, 0);
        if (lockDuration > 0 && userLoginFailCount > 0) {
            // 还没有到解锁时间
            if (user.getUnlockTime() != null) {
                long last = user.getUnlockTime().getTime() - System.currentTimeMillis();
                if (last > 0) {

                    // 过期时间戳
                    // 表示没有过了锁定时间 不能登录的
                    long min = last / 60000;
                    throw new SysUserLockedException(
                            "对不起，登录次数超过" + userLoginFailCount + "次，账号：" + username + " 已锁定，请" + min + "分钟后再试", user);
                }
            }
        }

        String codeLogin = user.getCodeLogin();
        if (StringUtils.isNotBlank(codeLogin) && "1".equalsIgnoreCase(codeLogin)) {
            throw new BaseException("该用户只允许短信验证码登录");
        }

        QueryWrapper ew = new QueryWrapper();
        ew.eq("user_id", user.getUserId());
        List<SysUserRole> list = userRoleMapper.selectList(ew);
        List<String> roleIds = list.stream().map(i -> i.getRoleId()).collect(Collectors.toList());
        user.setRoleIds(roleIds.toArray(new String[roleIds.size()]));

        // 设置用户的部门信息 add by xhq
        SysDept dept = deptService.getById(user.getDeptId());
        user.setDept(dept);

        // 是否启用双因子认证
        boolean dualAuth = PropertiesUtil.get("angryant.dualAuth", Boolean.class, false);

        LoginUser loginUser = new LoginUser(user, permissionService.getMenuPermission(user));
        loginUser.setNeedSmsValid(dualAuth);
        return loginUser;
    }

}
