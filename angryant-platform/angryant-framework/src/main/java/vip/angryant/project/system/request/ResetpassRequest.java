package vip.angryant.project.system.request;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2022年05月15日 19:05:00
 */
@Data
public class ResetpassRequest {

    @NotBlank(message = "请输入旧密码")
    private String oldPassword;

    @NotBlank(message = "请输入新密码")
    private String newPassword;

    // 密码是否url编码，因为密码中带有&字符串的时候会被xss拦截器拦截，把"&"变成"&amp;"，导致修改密码失败。 add by xhq 20250924
    private Boolean base64 = false;
}
