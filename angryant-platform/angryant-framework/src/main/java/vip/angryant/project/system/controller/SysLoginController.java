package vip.angryant.project.system.controller;

import cn.hutool.core.util.ArrayUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vip.angryant.common.annotation.AnonymousAccess;
import vip.angryant.common.constant.Constants;
import vip.angryant.common.utils.*;
import vip.angryant.common.utils.spring.SpringUtils;
import vip.angryant.framework.interceptor.IRegistCodeSender;
import vip.angryant.framework.redis.RedisCache;
import vip.angryant.framework.security.LoginBody;
import vip.angryant.framework.security.LoginUser;
import vip.angryant.framework.security.PhoneRegist;
import vip.angryant.framework.security.RegistBody;
import vip.angryant.framework.security.service.SysLoginService;
import vip.angryant.framework.security.service.SysPermissionService;
import vip.angryant.framework.security.service.TokenService;
import vip.angryant.framework.service.push.RegistValidCodeManager;
import vip.angryant.framework.web.entity.AjaxResult;
import vip.angryant.project.system.entity.SysMenu;
import vip.angryant.project.system.entity.SysRole;
import vip.angryant.project.system.entity.SysUser;
import vip.angryant.project.system.mapper.SysUserRoleMapper;
import vip.angryant.project.system.service.*;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 登录验证
 *
 * @author lgx
 * @date 2020-04-30
 */
@RestController
public class SysLoginController {
    @Autowired
    private SysLoginService loginService;

    @Autowired
    private ISysMenuService menuService;

    @Autowired
    private SysPermissionService permissionService;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private RedisCache redisCache;

    @Autowired
    private ISysUserService userService;

    @Autowired
    private ISysRoleService sysRoleService;

    @Autowired
    private SysUserRoleMapper userRoleMapper;

    @Autowired
    private RegistValidCodeManager registValidCodeManager;

    @Autowired
    private ISysSiteSettingService sysSiteSettingService;


    @Autowired
    private AngryantRSAUtil rsaUtil;

    // 令牌有效期（默认30分钟）
    @Value("${token.expireTime}")
    private int expireTime;

    /// 获取aes256的秘钥和偏移量 随机的 放到redis 保存5秒钟，前端点击登录那一刻获取,获取之后加密然后马上发起登录，否则超过5秒随机秘钥就不见了
    @GetMapping("/getAes256SecretAndVi")
    @AnonymousAccess
    public AjaxResult getAes256SecretAndVi(String username) {
        AjaxResult ret = AjaxResult.success("");
        String secret = IdUtils.fastSimpleUUID();
        redisCache.setCacheObject(username, secret, 10, TimeUnit.SECONDS);
        ret.put("secret", secret);
        return ret;
    }

    // 获取加密的公钥 如果是空的 表示不需要加密
    @GetMapping("/getPublicKey")
    @AnonymousAccess(tenant = false)
    public AjaxResult getPublicKey() {
        Boolean openEncrytion = PropertiesUtil.get("angryant.openEncrytion", Boolean.class, false);
        // 是否开启验证码
        Boolean openValidCode = PropertiesUtil.get("angryant.openValidCode", Boolean.class, true);


        AjaxResult ret = AjaxResult.success();
        ret.put("openEncrytion", openEncrytion);         // 是否开启登录密码加密
        ret.put("openValidCode", openValidCode);         // 是否开启验证码
        if (!openEncrytion) {
            return ret;
        }

        ret.put("data", rsaUtil.getPublicKey());
        return ret;
    }


    /**
     * 登录方法
     *
     * @param loginBody 用户名
     * @return 结果
     */
    @PostMapping("/login")
    public AjaxResult login(@RequestBody LoginBody loginBody) {

        boolean tenantModel = PropertiesUtil.get("angryant.tenant.open", Boolean.class, false);
        if (tenantModel) {
            return AjaxResult.error("租户模式请用租户模式登录");
        }

        AjaxResult ajax = AjaxResult.success();

        // 密码登录
        if (StringUtils.isBlank(loginBody.getLoginType())) {
            loginBody.setLoginType(LoginTypeUtil.PASSWORD);
        }

        // 验证码登录
        if (LoginTypeUtil.VALIDCODE.equalsIgnoreCase(loginBody.getLoginType())) {
            ajax = AjaxResult.success();
            // 生成令牌
            String token = loginService.login(loginBody.getPhone(), loginBody.getValidCode());
            ajax.put(Constants.TOKEN, token);
            return ajax;
        }
        // 生成令牌
        String token = loginService.login(loginBody.getUsername(), loginBody.getPassword(), loginBody.getCode(),
                loginBody.getUuid());

        String refreshToken = tokenService.createRefreshToken(SecurityUtils.getLoginUser());


        ajax.put(Constants.TOKEN, token);
        ajax.put("expirationTime", expireTime);
        ajax.put("refreshToken", refreshToken);
        ajax.put("timeOut", (System.currentTimeMillis() / 1000) + expireTime);
        return ajax;
    }

    @PostMapping("/regist")
    public AjaxResult regist(@RequestBody @Validated(PhoneRegist.class) RegistBody registBody) {
        boolean registEnable = PropertiesUtil.get("angryant.regist.enable", Boolean.class, false);
        if (!registEnable) {
            return AjaxResult.error("不允许注册");
        }

        String roleConfig = PropertiesUtil.get("angryant.regist.roles", String.class, "");
        if (StringUtils.isBlank(roleConfig)) {
            return AjaxResult.error("注册角色配置有误，请联系管理员");
        }

        // 是否开启短信验证
        boolean isSmsValid = PropertiesUtil.get("angryant.regist.valid-code-enable", Boolean.class, false);
        if (isSmsValid) {

            String validCode = registValidCodeManager.getRegistCode(registBody.getPhone());
            if (StringUtils.isBlank(validCode)) {
                return AjaxResult.error("验证码错误");
            }

            if (!validCode.equalsIgnoreCase(registBody.getValidCode())) {
                return AjaxResult.error("验证码错误");
            }
        }


        String passValidReg = PropertiesUtil.get("angryant.password.validReg", String.class, RegexUtil.PASSWORD);
        boolean ret = Pattern.matches(passValidReg, registBody.getPassword());
        if (!ret) {
            return AjaxResult.error("密码过于简单，请重新输入");
        }

        String role = registBody.getRoles();
        String[] roles = role.split(",");

        String[] roleConfigs = roleConfig.split(",");

        List<String> registRoles = new ArrayList<>();
        for (String c : roleConfigs) {
            for (String r : roles) {
                if (r.equalsIgnoreCase(c)) {
                    registRoles.add(r);
                }
            }
        }

        QueryWrapper ew = new QueryWrapper();
        ew.in("role_key", registRoles);
        List<SysRole> roleList = sysRoleService.list(ew);
        if (roleList.isEmpty()) {
            return AjaxResult.error("注册的角色配置错误");
        }

        List<String> roleIds = roleList.stream().map(i -> i.getRoleId()).collect(Collectors.toList());

        int passwordExpirationTime = PropertiesUtil.get("angryant.passwordExpirationTime", Integer.class, 0);
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DATE, passwordExpirationTime);

        SysUser user = new SysUser();
        user.setUserName(registBody.getPhone());
        user.setUserId(IdUtils.fastSimpleUUID());
        user.setNickName(registBody.getPhone());
        user.setRoleIds(ArrayUtil.toArray(roleIds, String.class));
        user.setPhonenumber(registBody.getPhone());
        user.setPassword(SecurityUtils.encryptPassword(registBody.getPassword()));
        user.setPasswordTimeout(c.getTime());
        userService.insertUser(user);
        return AjaxResult.success("ok");
    }


    @GetMapping({"valid/code/send", "sendValidCode"})
    public AjaxResult sendLoginValidCode(@RequestParam("phoneNum") String phoneNum) {
        try {
            String strategy = PropertiesUtil.get("angryant.regist.valid-code-strategy", String.class, "aliyun");
            registValidCodeManager.sendValidCode(phoneNum, strategy);
            return AjaxResult.success("ok");
        } catch (BeansException e) {
            return AjaxResult.error("系统错误：缺少push模块");
        }
    }


    // 发送注册短信
    @PostMapping("sendRegistValideCode")
    @AnonymousAccess(tenant = false)
    public AjaxResult sendRegistValideCode(@RequestBody JSONObject data) {

        String phone = data.getString("phone");
        String captchaUuid = data.getString("captchaUuid");
        String captchaCode = data.getString("captchaCode");

        String captchaKey = Constants.CAPTCHA_CODE_KEY + captchaUuid ;

        if(StringUtils.isBlank(captchaCode)){
            return AjaxResult.error("请输入验证码");
        }

        String captchaCodeCache = redisCache.getValidCode(captchaKey);
        // 这行代码位置谨慎移动
        redisCache.deleteValidCode(captchaKey);
        if(StringUtils.isBlank(captchaCodeCache)){
            return AjaxResult.error("验证码错误");
        }

        if(!captchaCode.equalsIgnoreCase(captchaCodeCache)){
            return AjaxResult.error("验证码错误");
        }

        IRegistCodeSender registCodeSender = SpringUtils.getBean(IRegistCodeSender.class);
        if (registCodeSender == null) {
            return AjaxResult.error("缺少push模块");
        }

        String key = Constants.REGISTER + phone;
        // 一分钟只能发一次
        String sendTimeout = Constants.REGISTER + "sendTimeout" + phone;

        if (redisCache.hasKey(sendTimeout)){
            return AjaxResult.success("发送短信过于频繁，请稍后再试");
        }

        String code = RegistCodeUtil.genRegistCode(6);

        String smsType = sysSiteSettingService.getRegistSmsType();
        String registSmsTem = sysSiteSettingService.getRegistSmsTem();
        boolean ret = registCodeSender.sendSmsValidCode(phone, code, smsType, registSmsTem);
        if (ret){
            redisCache.setValidCode(key,code);
            redisCache.setCacheObject(sendTimeout,1,60,TimeUnit.SECONDS);
        }
        return AjaxResult.success("ok");
    }


    /**
     * 获取用户信息
     *
     * @return 用户信息
     */
    @GetMapping("getInfo")
    public AjaxResult getInfo() {
        LoginUser loginUser = tokenService.getLoginUser(ServletUtils.getRequest());
        SysUser user = loginUser.getUser();
        user.setPassword(null);
        user.setPasswordTimeout(null);

        // ========== 检查密码是否过期（方案 C：返回 passwordExpired 标记） ==========
        int passwordExpirationTime = PropertiesUtil.get("angryant.passwordExpirationTime", Integer.class, 0);
        boolean passwordExpired = false;

        if (passwordExpirationTime > 0) {
            // 优先使用数据库中的 password_timeout 字段（支持不同用户不同有效期）
            // 如果数据库为空，使用配置文件计算（向后兼容）
            Date passwordTimeout = user.getPasswordTimeout();
            if (passwordTimeout == null) {
                Calendar c = Calendar.getInstance();
                c.add(Calendar.DATE, passwordExpirationTime);
                passwordTimeout = c.getTime();
            }

            // 判断密码是否过期
            passwordExpired = new Date().after(passwordTimeout);

//            if (passwordExpired) {
//                log.info("登录用户：{} 密码已经过期", user.getUserName());
//            }
        }

        // 角色集合
        Set<String> roles = permissionService.getRolePermission(user);
        // 权限集合
        Set<String> permissions = permissionService.getMenuPermission(user);
        AjaxResult ajax = AjaxResult.success();
        ajax.put("user", user);
        ajax.put("roles", roles);
        ajax.put("permissions", permissions);
        // ========== 新增：返回密码过期标记 ==========
        ajax.put("passwordExpired", passwordExpired);
        return ajax;
    }

    /**
     * 获取路由信息
     *
     * @return 路由信息
     */
    @GetMapping("getRouters")
    public AjaxResult getRouters() {
        LoginUser loginUser = tokenService.getLoginUser(ServletUtils.getRequest());
        // 用户信息
        SysUser user = loginUser.getUser();
        List<SysMenu> menus = menuService.selectMenuTreeByUserId(user.getUserId());
        return AjaxResult.success(menuService.buildMenus(menus));
    }

    /**
     * 获取路由信息(兼容Vben admin)
     *
     * @return 路由信息
     */
    @GetMapping("getRoutersByVben")
    public AjaxResult getRoutersByVben() {
       LoginUser loginUser = tokenService.getLoginUser(ServletUtils.getRequest());
        // 用户信息
        SysUser user = loginUser.getUser();
        List<SysMenu> menus = menuService.selectMenuTreeByUserId(user.getUserId());
        return AjaxResult.success(menuService.buildMenusByVben(menus));
    }
}
