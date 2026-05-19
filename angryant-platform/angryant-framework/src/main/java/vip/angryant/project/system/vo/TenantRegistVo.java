package vip.angryant.project.system.vo;

import lombok.Data;

/**
 * 租户注册实体类
 */
@Data
public class TenantRegistVo {

    // 租户名称
    private String tenantName;

    // 密码
    private String password;
    // 验证码
    private String code;

    // 手机号码
    private String phone;

}
