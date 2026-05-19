package vip.angryant.framework.security;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Component;
import vip.angryant.common.exception.BaseException;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.common.utils.ValidCodeLoginUtil;
import vip.angryant.framework.redis.RedisCache;
import vip.angryant.framework.security.service.SysPermissionService;
import vip.angryant.project.system.entity.SysUser;
import vip.angryant.project.system.entity.SysUserRole;
import vip.angryant.project.system.mapper.SysUserRoleMapper;
import vip.angryant.project.system.service.ISysUserService;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 验证吗登录 身份验证处理器
 *
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年04月30日 00:19:00
 */
@Component
public class ValidCodeAuthenticationProvider implements AuthenticationProvider {

    @Autowired
    private ISysUserService userService;

    @Autowired
    private SysPermissionService permissionService;

    @Autowired
    private RedisCache redisCache;

    @Autowired
    private SysUserRoleMapper userRoleMapper;

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        String phone = (String) authentication.getPrincipal(); //拿到username
        String validCode = (String) authentication.getCredentials(); //拿到password

        String validCodeTrue = ValidCodeLoginUtil.getValidCode(redisCache, phone);
        if (StringUtils.isBlank(validCode)) {
            throw new BaseException("验证码不能为空");
        }

        if (StringUtils.isBlank(validCodeTrue)) {
            throw new BaseException("验证码已过期");
        }

        if (!validCodeTrue.equalsIgnoreCase(validCode)) {
            throw new BaseException("验证码错误");
        }

        SysUser user = userService.getByPhone(phone);
        LoginUser loginUser = new LoginUser(user, permissionService.getMenuPermission(user));

        ValidCodeAuthenticationToken token = new ValidCodeAuthenticationToken(loginUser, validCode);

        QueryWrapper ew = new QueryWrapper();
        ew.eq("user_id", user.getUserId());
        List<SysUserRole> list = userRoleMapper.selectList(ew);
        List<String> roleIds = list.stream().map(i -> i.getRoleId()).collect(Collectors.toList());
        user.setRoleIds(roleIds.toArray(new String[roleIds.size()]));
        token.setDetails(loginUser);
        return token;
    }

    @Override
    public boolean supports(Class<?> aClass) {
        return ValidCodeAuthenticationToken.class.isAssignableFrom(aClass);
    }
}
