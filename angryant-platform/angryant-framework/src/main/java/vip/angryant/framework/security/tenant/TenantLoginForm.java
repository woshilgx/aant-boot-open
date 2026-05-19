package vip.angryant.framework.security.tenant;

import lombok.Data;

@Data
public class TenantLoginForm {

    private String tenantCode;

    private String username;

    private String password;

    private String code;

    private String uuid;
}
