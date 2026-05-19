package vip.angryant.framework.interceptor;

public interface ISmsLoginCodeSender {
     boolean sendSmsValidCode(String mobile,String msg);
}
