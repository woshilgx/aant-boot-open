package vip.angryant.common.utils;

/**
 * 处理并记录日志文件
 * 
 * @author lgx
 * @date 2020-04-30
 */
public class LogUtils
{
    public static String getBlock(Object msg)
    {
        if (msg == null)
        {
            msg = "";
        }
        return "[" + msg.toString() + "]";
    }
}
