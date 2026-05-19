package vip.angryant.framework.security;

import com.fasterxml.jackson.annotation.JsonIgnore;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import vip.angryant.project.system.entity.SysUser;

import java.util.Collection;
import java.util.Date;
import java.util.Set;

/**
 * 登录用户身份权限
 *
 * @author lgx
 * @date 2020-04-30
 */
public class LoginUser implements UserDetails {
    private static final long serialVersionUID = 1L;

    /**
     * 用户唯一标识
     */
    private String token;

    /**
     * 登陆时间
     */
    private Long loginTime;

    /**
     * 过期时间
     */
    private Long expireTime;

    /**
     * 登录IP地址
     */
    private String ipaddr;

    /**
     * 登录地点
     */
    private String loginLocation;

    /**
     * 浏览器类型
     */
    private String browser;

    /**
     * 操作系统
     */
    private String os;


    /**
     * 数据源编码
     */
    private String datasourceCode;

    private Date tenantTimeOut;

    /**
     * 权限列表
     */
    private Set<String> permissions;

    // 是否是小程序用户
    private boolean isCustomer = false;

    // 小程序登陆的customer_info.id
    private String customerId;

    // 小程序端用户类型
    private String customerType = "";


    private Object customerInfo = null;

    // 是否需要短信验证
    private Boolean needSmsValid = false;

    /** 是否开放应用用户 */
    private boolean isOpenApp = false;

    /** 开放应用appId */
    private String openAppId;




    /**
     * 用户信息
     */
    private SysUser user;


    public void setCustomerInfo(String customerType,Object data) {
        this.customerType = customerType;
        customerInfo = data;
    }

    public  Object getCustomerInfo() {
        return  customerInfo;
    }

    public <T> T getCustomerInfo(Class<T> clazz) {
        if (clazz.isInstance(customerInfo))  {
            return clazz.cast(customerInfo);
        } else {
            return null;
        }
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public LoginUser() {
    }

    public LoginUser(SysUser user, Set<String> permissions) {
        this.user = user;
        this.permissions = permissions;
    }

    public Boolean getNeedSmsValid() {
        return needSmsValid;
    }

    public void setNeedSmsValid(Boolean needSmsValid) {
        this.needSmsValid = needSmsValid;
    }

    @JsonIgnore
    @Override
    public String getPassword() {
        return user.getPassword();
    }

    @Override
    public String getUsername() {
        return user.getUserName();
    }

    /**
     * 账户是否未过期,过期无法验证
     */
    @JsonIgnore
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    /**
     * 指定用户是否解锁,锁定的用户无法进行身份验证
     *
     * @return
     */
    @JsonIgnore
    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    /**
     * 指示是否已过期的用户的凭据(密码),过期的凭据防止认证
     *
     * @return
     */
    @JsonIgnore
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    /**
     * 是否可用 ,禁用的用户不能身份验证
     *
     * @return
     */
    @JsonIgnore
    @Override
    public boolean isEnabled() {
        return true;
    }

    public Long getLoginTime() {
        return loginTime;
    }

    public void setLoginTime(Long loginTime) {
        this.loginTime = loginTime;
    }

    public String getIpaddr() {
        return ipaddr;
    }

    public void setIpaddr(String ipaddr) {
        this.ipaddr = ipaddr;
    }

    public String getLoginLocation() {
        return loginLocation;
    }

    public void setLoginLocation(String loginLocation) {
        this.loginLocation = loginLocation;
    }

    public String getBrowser() {
        return browser;
    }

    public void setBrowser(String browser) {
        this.browser = browser;
    }

    public String getOs() {
        return os;
    }

    public void setOs(String os) {
        this.os = os;
    }

    public Long getExpireTime() {
        return expireTime;
    }

    public void setExpireTime(Long expireTime) {
        this.expireTime = expireTime;
    }

    public Set<String> getPermissions() {
        return permissions;
    }

    public void setPermissions(Set<String> permissions) {
        this.permissions = permissions;
    }

    public SysUser getUser() {
        return user;
    }

    public void setUser(SysUser user) {
        this.user = user;
    }

    public boolean isCustomer() {
        return isCustomer;
    }

    public void setCustomer(boolean customer) {
        isCustomer = customer;
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getCustomerType() {
        return customerType;
    }

    public void setCustomerType(String customerType) {
        this.customerType = customerType;
    }

    public void setCustomerInfo(Object customerInfo) {
        this.customerInfo = customerInfo;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public String getDatasourceCode() {
        return datasourceCode;
    }

    public void setDatasourceCode(String datasourceCode) {
        this.datasourceCode = datasourceCode;
    }

    public Date getTenantTimeOut() {
        return tenantTimeOut;
    }

    public void setTenantTimeOut(Date tenantTimeOut) {
        this.tenantTimeOut = tenantTimeOut;
    }


    public boolean isOpenApp() {
        return isOpenApp;
    }

    public void setOpenApp(boolean openApp) {
        isOpenApp = openApp;
    }

    public String getOpenAppId() {
        return openAppId;
    }

    public void setOpenAppId(String openAppId) {
        this.openAppId = openAppId;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return null;
    }

}
