package vip.angryant.framework.security.logincode;

import lombok.Data;

@Data
public class ValidcodeLoginForm {

    private String phone;

    private String code;

    private String uuid;

    private String tenantCode;
}
