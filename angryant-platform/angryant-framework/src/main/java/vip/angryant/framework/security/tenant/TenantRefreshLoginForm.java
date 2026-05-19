package vip.angryant.framework.security.tenant;

import lombok.Data;

@Data
public class TenantRefreshLoginForm {

    private String refreshToken;
}
