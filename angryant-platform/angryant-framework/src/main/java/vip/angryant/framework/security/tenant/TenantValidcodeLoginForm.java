package vip.angryant.framework.security.tenant;

import lombok.Data;

@Data
public class TenantValidcodeLoginForm {

    private String tenantCode;

    private String phone;

    private String code;

    private String uuid;
}
