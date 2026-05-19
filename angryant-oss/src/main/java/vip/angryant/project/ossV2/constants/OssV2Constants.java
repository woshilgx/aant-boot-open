package vip.angryant.project.ossV2.constants;

/**
 * ossV2 模块常量
 *
 * @author lgx
 * @date 2025-01-25
 */
public class OssV2Constants {

    /**
     * 访问令牌Redis Key前缀
     */
    public static final String ACCESS_TOKEN_PREFIX = "oss:access_token:";

    /**
     * 访问频率限制Redis Key前缀（IP级别）
     */
    public static final String ACCESS_RATE_IP_PREFIX = "oss:rate:ip:";

    /**
     * 访问频率限制Redis Key前缀（文件级别）
     */
    public static final String ACCESS_RATE_FILE_PREFIX = "oss:rate:file:";

    /**
     * 根目录标识
     */
    public static final String ROOT_FOLDER_ID = "0";

}
