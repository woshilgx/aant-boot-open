package vip.angryant.framework.exception;

import lombok.Getter;

/**
 * mybatis 插件如果有唯一索引重复抛出异常
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年11月10日 00:35:00
 */
@Getter
public class AngryantUniqueException extends RuntimeException {

    private String unique;
    private Object key;
    public AngryantUniqueException(String message,String unique,Object key) {
        super(message);
        this.unique = unique;
        this.key = key;
    }
}
