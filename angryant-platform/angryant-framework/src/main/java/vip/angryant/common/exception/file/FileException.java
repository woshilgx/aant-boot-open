package vip.angryant.common.exception.file;

import vip.angryant.common.exception.BaseException;

/**
 * 文件信息异常类
 * 
 * @author lgx
 * @date 2020-04-30
 */
public class FileException extends BaseException
{
    private static final long serialVersionUID = 1L;

    public FileException(String code, Object[] args)
    {
        super("file", code, args, null);
    }

}
