package vip.angryant.common.exception.file;

/**
 * 文件名大小限制异常类
 * 
 * @author lgx
 * @date 2020-04-30
 */
public class FileSizeLimitExceededException extends FileException
{
    private static final long serialVersionUID = 1L;

    public FileSizeLimitExceededException(long defaultMaxSize)
    {
        super("upload.exceed.maxSize", new Object[] { defaultMaxSize });
    }
}
