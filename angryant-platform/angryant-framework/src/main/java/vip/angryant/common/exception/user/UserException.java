package vip.angryant.common.exception.user;

import vip.angryant.common.exception.BaseException;

/**
 * 用户信息异常类
 * 
 * @author lgx
 * @date 2020-04-30
 */
public class UserException extends BaseException
{
    private static final long serialVersionUID = 1L;

    public UserException(String code, Object[] args)
    {
        super("user", code, args, null);
    }
}
