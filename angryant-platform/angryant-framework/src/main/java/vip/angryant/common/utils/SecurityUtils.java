package vip.angryant.common.utils;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.util.CollectionUtils;
import vip.angryant.common.constant.HttpStatus;
import vip.angryant.common.exception.CustomException;
import vip.angryant.common.utils.spring.SpringUtils;
import vip.angryant.framework.security.LoginUser;
import vip.angryant.framework.security.service.TokenService;
import vip.angryant.project.system.entity.SysRole;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

/**
 * 安全服务工具类
 *
 * @author lgx
 * @date 2020-04-30
 */
public class SecurityUtils {



    public static String getDatasourceCode() {
        if(!isLogin()){
            return "";
        }

        if(StringUtils.isBlank(getLoginUser().getDatasourceCode())){
            return "";
        }
        return getLoginUser().getDatasourceCode();
    }



    /**
     * 获取用户账户
     **/
    public static String getUsername() {
        try {
            return getLoginUser().getUsername();
        } catch (Exception e) {
            throw new CustomException("获取用户账户异常", HttpStatus.UNAUTHORIZED);
        }
    }

    /**
     * 获取用户账户id
     **/
    public static String getUserId() {
        try {
            LoginUser loginUser = SecurityUtils.getLoginUser();
            return loginUser.getUser().getUserId();
        } catch (Exception e) {
            return "";
//            throw new CustomException("获取用户账户异常", HttpStatus.UNAUTHORIZED);
        }
    }

    /**
     * 获取用户
     **/
    public static LoginUser getLoginUser() {
        try {
            Authentication authentication = getAuthentication();
            Object target = authentication.getPrincipal();
            return (LoginUser) target;
        } catch (Exception e) {
            return null;

//            throw new CustomException("获取用户信息异常", HttpStatus.UNAUTHORIZED);
        }
    }

    /**
     * 获取Authentication
     */
    public static Authentication getAuthentication() {
        return SecurityContextHolder.getContext().getAuthentication();
    }

    /**
     * 判断是否登录
     *
     * @return boolean
     */
    public static boolean isLogin() {
        Authentication authentication = getAuthentication();
        if (authentication == null) {
            return false;
        }
        Object target = authentication.getPrincipal();

        if (target == null) {
            return false;
        }
        return target instanceof LoginUser;
    }

    /**
     * 生成BCryptPasswordEncoder密码
     *
     * @param password 密码
     * @return 加密字符串
     */
    public static String encryptPassword(String password) {
        BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        return passwordEncoder.encode(password);
    }

    /**
     * 是否有角色
     *
     * @return
     */
    public static boolean hasRoles(String... roles) {

        if (roles == null) {
            return false;
        }

        if (roles.length == 0) {
            return false;
        }

        List<String> roleList = Arrays.asList(roles);


        LoginUser loginUser = getLoginUser();
        if (StringUtils.isNull(loginUser) || CollectionUtils.isEmpty(loginUser.getUser().getRoles())) {
            return false;
        }
        for (SysRole sysRole : loginUser.getUser().getRoles()) {
            String roleKey = sysRole.getRoleKey();
            if (roleList.indexOf(roleKey) >= 0) {
                return true;
            }
        }

        return false;
    }

    /**
     * 判断密码是否相同
     *
     * @param rawPassword     真实密码
     * @param encodedPassword 加密后字符
     * @return 结果
     */
    public static boolean matchesPassword(String rawPassword, String encodedPassword) {
        BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }

    /**
     * 是否为管理员
     *
     * @param userId 用户ID
     * @return 结果
     */
    public static boolean isAdmin(String userId) {
        return userId != null && "1".equals(userId);
    }

    /**
     * 是否有权限
     *
     * @param permission
     * @return boolean
     * @author xhq
     * @date 2021-07-05 11:17
     **/
    public static boolean hasPermission(String permission) {
        if (StringUtils.isBlank(permission)) {
            return false;
        }

        if (!isLogin()) {
            return false;
        }

        Set<String> permissions = getLoginUser().getPermissions();

        if (permissions == null) {
            return false;
        }
        return permissions.contains(permission);

    }

    public static void updateLoginUser(LoginUser loginUser) {
        TokenService tokenService = SpringUtils.getBean(TokenService.class);
        tokenService.refreshToken(loginUser);
    }

    public static void main(String[] args) {
        System.out.println(PasswordUtil.encryptPassword("M&S5~22x^PJuxK~5mWXL"));



        System.out.println(PasswordUtil.encryptPassword("admin123"));
    }
}
