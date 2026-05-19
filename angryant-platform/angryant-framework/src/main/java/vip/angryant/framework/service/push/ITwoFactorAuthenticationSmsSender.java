package vip.angryant.framework.service.push;

public interface ITwoFactorAuthenticationSmsSender {

    boolean sendSms(String code);
}
