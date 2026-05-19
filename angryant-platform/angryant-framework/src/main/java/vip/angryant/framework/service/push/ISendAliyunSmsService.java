package vip.angryant.framework.service.push;

import vip.angryant.framework.service.push.dto.AliyunSmsDto;

/**
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年04月29日 16:41:00
 */
public interface ISendAliyunSmsService extends IRegistorSmsService{

    /**
     * 获取手机号码最新的验证吗
     * @author xhq
     * @date 2021-04-29 16:58
     * @param phoneNum
     * @return vip.angryant.framework.service.push.dto.AliyunSmsDto
     **/
    AliyunSmsDto getAliyunSmsCode(String phoneNum);
}
