package vip.angryant.framework.service.push.dto;

import lombok.Data;

import java.util.Date;

/**
 * @author xhq
 * @version 1.0.0
 * @ClassName AliyunSmsDto.java
 * @Description TODO 阿里云短信验证码
 * @createTime 2021年04月29日 16:46:00
 */
@Data
public class AliyunSmsDto {

    /**手机号码*/
    private String phone;
    /**验证码*/
    private String code;
    /**过期时间*/
    private Date timeout;
}
