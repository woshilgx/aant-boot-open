package vip.angryant.project.ossV2.service;

import javax.servlet.http.HttpServletRequest;

/**
 * 访问控制服务接口
 *
 * @author lgx
 * @date 2025-01-25
 */
public interface IOssV2AccessControlService {

    /**
     * 生成访问令牌
     * - 使用UUID生成token
     * - 保存到数据库
     * - 缓存到Redis（复用RedisCache）
     *
     * @param objectId 文件ID
     * @param accessType 访问类型：DOWNLOAD/PREVIEW
     * @param expireMinutes 过期时间（分钟）
     * @return 访问令牌
     */
    String generateAccessToken(String objectId, String accessType, int expireMinutes);

    /**
     * 验证访问权限
     * - 先查Redis（快速验证）
     * - 再查数据库（兜底）
     * - 记录访问日志（包含当前登录用户ID）
     *
     * @param objectId 文件ID
     * @param token 访问令牌
     * @param currentUserId 当前登录用户ID（用于日志记录）
     * @return 是否有权限
     */
    boolean checkAccessPermission(String objectId, String token, String currentUserId);

    /**
     * 验证访问令牌并返回用户ID
     *
     * @param token 访问令牌
     * @return 用户ID，如果token无效返回null
     */
    String validateAccessToken(String token);

    /**
     * 验证访问令牌并返回文件ID
     * - 用于公开文件访问端点验证私有文件访问权限
     * - 验证token是否有效且未过期
     * - 检查访问类型是否匹配
     * - 增加访问计数
     *
     * @param token 访问令牌
     * @param accessType 访问类型：PREVIEW/DOWNLOAD
     * @return 文件ID（objectId），如果token无效返回null
     */
    String verifyAccessToken(String token, String accessType);

    /**
     * 记录访问日志
     *
     * @param objectId 文件ID
     * @param accessType 访问类型：DIRECT/TOKEN
     * @param result 访问结果：SUCCESS/DENIED
     * @param userId 访问用户ID（优先使用此参数，为空时从请求头获取）
     */
    void logAccess(String objectId, String accessType, String result, String userId);

    /**
     * 记录公开文件访问日志
     * - 用于公开文件直接访问的日志记录
     * - 访问类型固定为 DIRECT
     * - userId 为 null（公开访问无需登录）
     *
     * @param objectId 文件ID（可能为null，如果查询失败）
     * @param bucketName 存储桶名称
     * @param objectKey 对象Key
     * @param ipAddress 访问IP地址
     * @param accessResult 访问结果：SUCCESS/DENIED
     * @param userAgent 用户代理（浏览器信息）
     */
    void logPublicAccess(String objectId, String bucketName, String objectKey,
                        String ipAddress, String accessResult, String userAgent);

    /**
     * 检查访问频率（防止爬虫）
     *
     * @param objectId 文件ID
     * @param ipAddress 访问IP
     * @return 是否允许访问
     */
    boolean checkRateLimit(String objectId, String ipAddress);

    /**
     * 增加访问次数
     *
     * @param token 访问令牌
     */
    void incrementAccessCount(String token);

    /**
     * 删除访问令牌（访问后立即失效）
     *
     * @param token 访问令牌
     */
    void deleteAccessToken(String token);
}
