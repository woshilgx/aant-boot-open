package vip.angryant.framework.security;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 用户登录对象
 *
 * @author lgx
 * @date 2020-04-30
 */
@Data
public class RegistBody {
    /**
     * 用户密码
     */
    @NotBlank(message = "密码不能为空")
    private String password;
    /**
     * 手机号码
     */
    @NotBlank(groups = {PhoneRegist.class}, message = "手机号码不能为空")
    private String phone;

    /**
     * 验证码
     */
    @NotBlank(message = "验证码不能为空")
    private String validCode;

    /**
     * 角色列表 逗号隔开
     */
    @NotBlank(message = "角色不能为空")
    private String roles;

}
