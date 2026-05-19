package vip.angryant.project.system.controller;

import cn.hutool.core.codec.Base64;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import vip.angryant.common.annotation.AnonymousAccess;
import vip.angryant.common.constant.Constants;
import vip.angryant.common.exception.file.InvalidExtensionException;
import vip.angryant.common.utils.SecurityUtils;
import vip.angryant.common.utils.ServletUtils;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.common.utils.file.FileUploadUtils;
import vip.angryant.common.utils.file.MimeTypeUtils;
import vip.angryant.common.utils.ip.IpUtils;
import vip.angryant.framework.aspectj.lang.annotation.Log;
import vip.angryant.framework.aspectj.lang.enums.BusinessType;
import vip.angryant.framework.config.AngryAntConfig;
import vip.angryant.framework.redis.RedisCache;
import vip.angryant.framework.security.LoginUser;
import vip.angryant.framework.security.service.TokenService;
import vip.angryant.framework.web.controller.BaseController;
import vip.angryant.framework.web.entity.AjaxResult;
import vip.angryant.project.system.entity.SysUser;
import vip.angryant.project.system.request.ExpiredPasswordRequest;
import vip.angryant.project.system.request.ResetpassRequest;
import vip.angryant.project.system.service.ISysUserService;

import javax.validation.Valid;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.concurrent.TimeUnit;

/**
 * 个人信息 业务处理
 *
 * @author lgx
 * @date 2020-04-30
 */
@RestController
@RequestMapping("/system/user/profile")
public class SysProfileController extends BaseController {
    @Autowired
    private ISysUserService userService;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    private RedisCache redisCache;


    /**
     * 个人信息
     */
    @GetMapping
    public AjaxResult profile() {
        LoginUser loginUser = tokenService.getLoginUser(ServletUtils.getRequest());
        SysUser user = loginUser.getUser();
        AjaxResult ajax = AjaxResult.success(user);
        ajax.put("roleGroup", userService.selectUserRoleGroup(loginUser.getUsername()));
        ajax.put("postGroup", userService.selectUserPostGroup(loginUser.getUsername()));
        return ajax;
    }

    /**
     * 修改用户
     */
    @Log(title = "个人信息", businessType = BusinessType.UPDATE)
    @RequestMapping(method = {RequestMethod.POST, RequestMethod.PUT})
    public AjaxResult updateProfile(@RequestBody SysUser user) {
        if (userService.updateUserProfile(user) > 0) {
            LoginUser loginUser = tokenService.getLoginUser(ServletUtils.getRequest());
            // 更新缓存用户信息
            loginUser.getUser().setNickName(user.getNickName());
            loginUser.getUser().setPhonenumber(user.getPhonenumber());
            loginUser.getUser().setEmail(user.getEmail());
            loginUser.getUser().setSex(user.getSex());
            tokenService.setLoginUser(loginUser);
            return AjaxResult.success();
        }
        return AjaxResult.error("修改个人信息异常，请联系管理员");
    }



//    @Log(title = "个人信息", businessType = BusinessType.UPDATE)
//    @RequestMapping(value = "/updatePwd", method = {RequestMethod.GET})
//    public AjaxResult updatePwd1(String oldPassword, String newPassword) {
//
//        LoginUser loginUser = tokenService.getLoginUser(ServletUtils.getRequest());
//        String userName = loginUser.getUsername();
//        String password = loginUser.getPassword();
//        if (!SecurityUtils.matchesPassword(oldPassword, password)) {
//            return AjaxResult.error("修改密码失败，旧密码错误");
//        }
//        if (SecurityUtils.matchesPassword(newPassword, password)) {
//            return AjaxResult.error("新密码不能与旧密码相同");
//        }
//        if (userService.resetUserPwd(userName, SecurityUtils.encryptPassword(newPassword)) > 0) {
//            // 更新缓存用户密码
//            loginUser.getUser().setPassword(SecurityUtils.encryptPassword(newPassword));
//            tokenService.setLoginUser(loginUser);
//
//            return AjaxResult.success();
//        }
//        return AjaxResult.error("修改密码异常，请联系管理员");
//    }


    @Log(title = "个人信息", businessType = BusinessType.UPDATE)
    @RequestMapping(value = "/updatePwd", method = {RequestMethod.POST})
    public AjaxResult updatePwd(@RequestBody @Valid ResetpassRequest data) throws UnsupportedEncodingException {
        String oldPassword = data.getOldPassword();
        String newPassword = data.getNewPassword();

        if(data.getBase64() != null && data.getBase64()){
            oldPassword = Base64.decodeStr(oldPassword);
            newPassword = Base64.decodeStr(newPassword);
        }

        LoginUser loginUser = tokenService.getLoginUser(ServletUtils.getRequest());
        String userName = loginUser.getUsername();
        userService.resetUserPwd(userName,oldPassword,newPassword);
        return AjaxResult.success("修改密码成功");
    }

    /**
     * 头像上传
     */
    @Log(title = "用户头像", businessType = BusinessType.UPDATE)
    @PostMapping("/avatar")
    public AjaxResult avatar(@RequestParam("avatarfile") MultipartFile file) throws IOException, InvalidExtensionException {
        if (!file.isEmpty()) {
            LoginUser loginUser = tokenService.getLoginUser(ServletUtils.getRequest());
//            IAvatarUploadService avatarUploadService = null;
//            String avatar = null;
//            try{
//                avatarUploadService = applicationContext.getBean(IAvatarUploadService.class);
//                avatar = avatarUploadService.updateAvatar(file,loginUser.getUser().getUserId());
//            }catch (Exception e){
//
//            }
//            if(avatarUploadService == null){
//                avatar = FileUploadUtils.upload(AngryAntConfig.getAvatarPath(), file);
//            }

            String avatar = null;
            avatar = FileUploadUtils.upload(AngryAntConfig.getAvatarPath(), file, MimeTypeUtils.IMAGE_EXTENSION);

            if (userService.updateUserAvatar(loginUser.getUsername(), avatar)) {
                AjaxResult ajax = AjaxResult.success();
                ajax.put("imgUrl", avatar);
                // 更新缓存用户头像
                loginUser.getUser().setAvatar(avatar);
                tokenService.setLoginUser(loginUser);
                return ajax;
            }
        }
        return AjaxResult.error("上传图片异常，请联系管理员");
    }

    /**
     * 密码过期时修改密码（需要验证码）
     * 独立接口：/password/expired
     * 场景：用户密码过期，无法正常登录，通过验证码+旧密码验证后修改密码
     *
     * @param data 修改密码参数
     * @return 结果
     */
    @AnonymousAccess
    @Log(title = "密码过期修改密码", businessType = BusinessType.UPDATE)
    @PostMapping("/password/expired")
    public AjaxResult updatePasswordWhenExpired(@RequestBody @Valid ExpiredPasswordRequest data) {
        // ========== 0. 验证场景标识（防止接口滥用） ==========
        if (!"PASSWORD_EXPIRED".equals(data.getScenario())) {
            return AjaxResult.error("非法请求");
        }

        // ========== 1. 验证验证码 ==========
        String verifyKey = Constants.CAPTCHA_CODE_KEY + data.getUuid();
        String captcha = redisCache.getValidCode(verifyKey);
        redisCache.deleteValidCode(verifyKey);

        if (StringUtils.isEmpty(captcha)) {
            return AjaxResult.error("验证码已过期");
        }

        if (!captcha.equalsIgnoreCase(data.getCode())) {
            return AjaxResult.error("验证码错误");
        }

        // ========== 2. 检查频率限制（防暴力破解） ==========
        String ip = IpUtils.getIpAddr(ServletUtils.getRequest());
        String failedKey = "pwd_expired:failed:" + data.getUsername();

        // 检查失败次数
        Integer failedCount = redisCache.getCacheObject(failedKey);
        if (failedCount != null && failedCount >= 5) {
            return AjaxResult.error("修改密码失败次数过多，请30分钟后再试");
        }

        // ========== 3. 验证用户名和旧密码 ==========
        SysUser user = userService.selectUserByUserName(data.getUsername());
        if (user == null) {
            return AjaxResult.error("用户不存在");
        }

        if (!SecurityUtils.matchesPassword(data.getOldPassword(), user.getPassword())) {
            // 记录失败次数
            redisCache.increment(failedKey);
            redisCache.expire(failedKey, 30, TimeUnit.MINUTES);

            // 记录IP
            String ipKey = failedKey + ":ip";
            redisCache.setCacheObject(ipKey, ip, 30, TimeUnit.MINUTES);

            int currentCount = (failedCount == null) ? 1 : failedCount + 1;
            int remainingCount = 5 - currentCount;

            if (remainingCount > 0) {
                return AjaxResult.error("旧密码错误，剩余尝试次数：" + remainingCount);
            } else {
                return AjaxResult.error("修改密码失败次数过多，请30分钟后再试");
            }
        }

        // ========== 4. 验证新密码不能与旧密码相同 ==========
        if (SecurityUtils.matchesPassword(data.getNewPassword(), user.getPassword())) {
            return AjaxResult.error("新密码不能与旧密码相同");
        }

        // ========== 5. 验证用户状态 ==========
        try {
            userService.checkUserAllowed(user);
        } catch (Exception e) {
            return AjaxResult.error(e.getMessage());
        }

        // ========== 6. 修改密码（调用内部方法，不依赖 SecurityUtils） ==========
        userService.resetUserPwdInternal(data.getUsername(), data.getNewPassword());

        // ========== 7. 清除失败记录 ==========
        redisCache.deleteObject(failedKey);

        return AjaxResult.success("密码修改成功，请重新登录");
    }
}
