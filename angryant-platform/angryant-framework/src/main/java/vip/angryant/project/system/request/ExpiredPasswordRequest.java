package vip.angryant.project.system.request;

import javax.validation.constraints.NotBlank;

/**
 * 密码过期时修改密码请求参数
 *
 * @author lgx
 * @version 1.0.0
 * @Description 当密码过期时，通过验证码验证后修改密码
 * @createTime 2024-03-13
 */
public class ExpiredPasswordRequest {

    /**
     * 用户名
     */
    @NotBlank(message = "用户名不能为空")
    private String username;

    /**
     * 旧密码
     */
    @NotBlank(message = "旧密码不能为空")
    private String oldPassword;

    /**
     * 新密码
     */
    @NotBlank(message = "新密码不能为空")
    private String newPassword;

    /**
     * 验证码
     */
    @NotBlank(message = "验证码不能为空")
    private String code;

    /**
     * 验证码标识
     */
    @NotBlank(message = "验证码标识不能为空")
    private String uuid;

    /**
     * 场景标识（固定值：PASSWORD_EXPIRED）
     * 用于防止接口滥用，确保请求来自密码过期场景
     */
    private String scenario = "PASSWORD_EXPIRED";

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getOldPassword() {
        return oldPassword;
    }

    public void setOldPassword(String oldPassword) {
        this.oldPassword = oldPassword;
    }

    public String getNewPassword() {
        return newPassword;
    }

    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getUuid() {
        return uuid;
    }

    public void setUuid(String uuid) {
        this.uuid = uuid;
    }

    public String getScenario() {
        return scenario;
    }

    public void setScenario(String scenario) {
        this.scenario = scenario;
    }
}
