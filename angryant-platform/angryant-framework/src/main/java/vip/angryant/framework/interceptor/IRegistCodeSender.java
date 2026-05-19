package vip.angryant.framework.interceptor;

public interface IRegistCodeSender {

    boolean sendSmsValidCode(String mobile,String code,String smsType,String registSmsTem);
}
