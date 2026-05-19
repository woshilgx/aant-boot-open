package vip.angryant.project.common;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.web.bind.annotation.*;
import vip.angryant.common.annotation.AnonymousAccess;
import vip.angryant.common.constant.Constants;
import vip.angryant.common.utils.*;
import vip.angryant.common.utils.sign.Base64;
import vip.angryant.framework.datasource.DynamicDataSourceContextHolder;
import vip.angryant.framework.interceptor.ISmsLoginCodeSender;
import vip.angryant.framework.interceptor.ISmsSender;
import vip.angryant.framework.redis.RedisCache;
import vip.angryant.framework.web.entity.AjaxResult;
import vip.angryant.project.system.entity.SysTenant;
import vip.angryant.project.system.entity.SysUser;
import vip.angryant.project.system.service.ISysTenantService;
import vip.angryant.project.system.service.ISysUserService;

import javax.servlet.http.HttpServletResponse;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 验证码操作处理
 *
 * @author lgx
 * @date 2020-04-30
 */
@RestController
public class CaptchaController {
    @Autowired
    private RedisCache redisCache;

    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    private ISysTenantService sysTenantService;

    @Autowired
    private ISysUserService userService;

    /**
     * 生成验证码
     */
    @GetMapping("/captchaImage")
    public AjaxResult getCode(HttpServletResponse response) throws IOException {
        // 生成随机字串
        String verifyCode = VerifyCodeUtils.generateVerifyCode(4);
        // 唯一标识
        String uuid = IdUtils.simpleUUID();
        String verifyKey = Constants.CAPTCHA_CODE_KEY + uuid;
        ValueOperations<String, String> operation = redisCache.redisTemplate.opsForValue();
        operation.set(verifyKey, verifyCode, Constants.CAPTCHA_EXPIRATION, TimeUnit.MINUTES);
        // 生成图片
        int w = 111, h = 36;
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        VerifyCodeUtils.outputImage(w, h, stream, verifyCode);
        try {
            AjaxResult ajax = AjaxResult.success();
            ajax.put("uuid", uuid);
            ajax.put("img", Base64.encode(stream.toByteArray()));
            return ajax;
        } catch (Exception e) {
            e.printStackTrace();
            return AjaxResult.error(e.getMessage());
        } finally {
            stream.close();
        }
    }


    @PostMapping("/smscode")
    @AnonymousAccess(tenant = false)
    public AjaxResult smscode(@RequestBody Map<String,String> params) throws IOException {
        String phone = params.get("phone");
        String captchaUuid= params.get("captchaUuid");
        String captchaCode= params.get("captchaCode");

        String captchaKey = Constants.CAPTCHA_CODE_KEY + captchaUuid ;
        String phoneKey = Constants.CAPTCHA_CODE_KEY + phone ;
        String str = redisCache.getValidCode(phoneKey);

        if(StringUtils.isNotBlank(str)){
            return AjaxResult.error("验证码在有效期，请稍后重试");
        }

        String captchaCodeCache = redisCache.getValidCode(captchaKey);
        // 这行代码位置谨慎移动
        redisCache.deleteValidCode(captchaKey);
        if(StringUtils.isBlank(captchaCodeCache)){
            return AjaxResult.error("验证码错误");
        }

        if(StringUtils.isBlank(captchaCode)){
            return AjaxResult.error("请输入验证码");
        }

        if(!captchaCode.equalsIgnoreCase(captchaCodeCache)){
            return AjaxResult.error("验证码错误");
        }



        boolean flag = PropertiesUtil.get("angryant.tenant.open",Boolean.class,false);
        if(flag){
            String tenantCode = params.get("tenant");

            if(StringUtils.isBlank(tenantCode)){
                return AjaxResult.error("租户错误");
            }


            SysTenant sysTenant = sysTenantService.getByCode(tenantCode);

            try {
                DynamicDataSourceContextHolder.setDataSourceType(sysTenant.getTenantCode());
                SysUser user = userService.getUserByPhone(phone);
                if (user == null){
                    return AjaxResult.error("用户不存在");
                }
                JSONObject data = sendCode(phone);
                redisCache.setValidCode(phoneKey,"1");
                return AjaxResult.success(data);
            }finally {
                DynamicDataSourceContextHolder.clearDataSourceType();
            }
        }else{
            SysUser user = userService.getUserByPhone(phone);
            if (user == null){
                return AjaxResult.error("用户不存在");
            }
            JSONObject data = sendCode(phone);
            redisCache.setValidCode(phoneKey,"1");
            return AjaxResult.success(data);
        }
    }

    private JSONObject sendCode(String phone){
        JSONObject data = new JSONObject();

        // 可以发短信
        ISmsLoginCodeSender smsSender = applicationContext.getBean(ISmsLoginCodeSender.class);
        String code = RegistCodeUtil.genRegistCode(6);
        String uuid = IdUtils.fastUUID();
        redisCache.setValidCode(Constants.CAPTCHA_CODE_KEY_LOGIN + uuid, code);
        smsSender.sendSmsValidCode(phone, code);

        data.put("uuid",uuid);
        return data;
    }
}
