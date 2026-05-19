package vip.angryant.framework.service.push;

/**
 * 用户注册短信发送接口
 *
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年04月29日 16:41:00
 */
public interface IRegistorSmsService {
    /**
     * 发送短信验证码
     *
     * @param phoneNum
     * @return void
     * @author xhq
     * @date 2021-04-29 16:44
     **/
    String sendRegistValidateVode(String phoneNum,String code);

}
