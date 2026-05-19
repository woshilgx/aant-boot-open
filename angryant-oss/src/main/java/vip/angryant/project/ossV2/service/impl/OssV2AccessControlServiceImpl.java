package vip.angryant.project.ossV2.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import vip.angryant.common.utils.IdUtils;
import vip.angryant.common.utils.ServletUtils;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.framework.redis.RedisCache;
import vip.angryant.project.ossV2.config.OssV2ConfigHelper;
import vip.angryant.project.ossV2.constants.OssV2ConfigConstants;
import vip.angryant.project.ossV2.constants.OssV2Constants;
import vip.angryant.project.ossV2.entity.OssV2AccessToken;
import vip.angryant.project.ossV2.entity.OssV2AccessLog;
import vip.angryant.project.ossV2.entity.OssV2Object;
import vip.angryant.project.ossV2.enums.AccessResult;
import vip.angryant.project.ossV2.enums.AccessType;
import vip.angryant.project.ossV2.mapper.OssV2AccessTokenMapper;
import vip.angryant.project.ossV2.mapper.OssV2AccessLogMapper;
import vip.angryant.project.ossV2.mapper.OssV2ObjectMapper;
import vip.angryant.project.ossV2.service.IOssV2AccessControlService;

import javax.servlet.http.HttpServletRequest;
import java.util.Date;
import java.util.concurrent.TimeUnit;

/**
 * 访问控制服务实现
 *
 * @author lgx
 * @date 2025-01-25
 */
@Slf4j
@Service
public class OssV2AccessControlServiceImpl implements IOssV2AccessControlService {

    @Autowired
    private RedisCache redisCache;

    @Autowired
    private OssV2AccessTokenMapper accessTokenMapper;

    @Autowired
    private OssV2AccessLogMapper accessLogMapper;

    @Autowired
    private OssV2ObjectMapper objectMapper;

    @Autowired
    private OssV2ConfigHelper configHelper;

    @Override
    public String generateAccessToken(String objectId, String accessType, int expireMinutes) {
        try {
            // 1. 生成UUID作为访问令牌
            String token = IdUtils.fastUUID();

            // 2. 构建访问令牌对象
            OssV2AccessToken accessToken = new OssV2AccessToken();
            accessToken.setId(IdUtils.fastUUID());
            accessToken.setObjectId(objectId);
            accessToken.setToken(token);
            accessToken.setAccessType(accessType);
            accessToken.setUserId(ServletUtils.getRequest().getHeader("UserId")); // 可选
            accessToken.setExpireTime(new Date(System.currentTimeMillis() + expireMinutes * 60 * 1000));
            accessToken.setAccessCount(0);
            accessToken.setMaxAccessCount(configHelper.getTokenMaxAccessCount());
            accessToken.setCreateTime(new Date());

            // 3. 保存到数据库
            accessTokenMapper.insert(accessToken);

            // 4. 缓存到Redis（快速验证）
            String cacheKey = OssV2Constants.ACCESS_TOKEN_PREFIX + token;
            redisCache.setCacheObject(cacheKey, objectId, expireMinutes, TimeUnit.MINUTES);

            log.info("生成访问令牌成功: objectId={}, token={}", objectId, token);
            return token;

        } catch (Exception e) {
            log.error("生成访问令牌失败: objectId={}", objectId, e);
            throw new RuntimeException("生成访问令牌失败", e);
        }
    }

    @Override
    public boolean checkAccessPermission(String objectId, String token, String currentUserId) {
        try {
            // 1. 如果token为空，直接拒绝
            if (StringUtils.isEmpty(token)) {
                logAccess(objectId, AccessType.DIRECT.getCode(), AccessResult.DENIED.getCode(), currentUserId);
                return false;
            }

            // 2. 先查Redis（快速验证）
            String cacheKey = OssV2Constants.ACCESS_TOKEN_PREFIX + token;
            if (redisCache.hasKey(cacheKey)) {
                String cachedObjectId = redisCache.getCacheObject(cacheKey);
                if (objectId.equals(cachedObjectId)) {
                    logAccess(objectId, AccessType.TOKEN.getCode(), AccessResult.SUCCESS.getCode(), currentUserId);
                    return true;
                }
            }

            // 3. Redis中没有，查询数据库
            QueryWrapper<OssV2AccessToken> wrapper = new QueryWrapper<>();
            wrapper.eq("token", token)
                   .eq("object_id", objectId)
                   .gt("expire_time", new Date())
                   .apply("access_count < max_access_count");

            OssV2AccessToken accessToken = accessTokenMapper.selectOne(wrapper);
            if (accessToken != null) {
                // 验证通过，更新Redis缓存
                redisCache.setCacheObject(cacheKey, objectId, configHelper.getTokenExpireMinutes(), TimeUnit.MINUTES);
                logAccess(objectId, AccessType.TOKEN.getCode(), AccessResult.SUCCESS.getCode(), currentUserId);
                return true;
            }

            // 4. 验证失败
            logAccess(objectId, AccessType.TOKEN.getCode(), AccessResult.DENIED.getCode(), currentUserId);
            return false;

        } catch (Exception e) {
            log.error("验证访问权限失败: objectId={}", objectId, e);
            return false;
        }
    }

    @Override
    public String validateAccessToken(String token) {
        if (StringUtils.isEmpty(token)) {
            return null;
        }

        try {
            // 先查Redis
            String cacheKey = OssV2Constants.ACCESS_TOKEN_PREFIX + token;
            if (redisCache.hasKey(cacheKey)) {
                // Redis中有，验证通过，返回userId（从数据库查询）
                return getUserIdByToken(token);
            }

            // Redis中没有，查数据库
            QueryWrapper<OssV2AccessToken> wrapper = new QueryWrapper<>();
            wrapper.eq("token", token)
                   .gt("expire_time", new Date())
                   .lt("access_count", "max_access_count");

            OssV2AccessToken accessToken = accessTokenMapper.selectOne(wrapper);
            if (accessToken != null) {
                return accessToken.getUserId();
            }

            return null;

        } catch (Exception e) {
            log.error("验证访问令牌失败: token={}", token, e);
            return null;
        }
    }

    @Override
    public String verifyAccessToken(String token, String accessType) {
        if (StringUtils.isEmpty(token)) {
            return null;
        }

        try {
            // 先查Redis
            String cacheKey = OssV2Constants.ACCESS_TOKEN_PREFIX + token;
            String cachedObjectId = redisCache.getCacheObject(cacheKey);
            if (cachedObjectId != null) {
                // Redis 缓存命中，直接返回（缓存已包含类型关联信息）
                // 增加访问计数
                incrementAccessCount(token);
                return cachedObjectId;
            }

            // Redis中没有，查数据库
            QueryWrapper<OssV2AccessToken> wrapper = new QueryWrapper<>();
            wrapper.eq("token", token)
                   .gt("expire_time", new Date())
                   .lt("access_count", "max_access_count");

            OssV2AccessToken accessToken = accessTokenMapper.selectOne(wrapper);
            if (accessToken != null) {
                // 验证访问类型
                if (accessType != null && !accessType.equals(accessToken.getAccessType())) {
                    log.warn("Token访问类型不匹配: token={}, expected={}, actual={}",
                            token, accessType, accessToken.getAccessType());
                    return null;
                }
                // 增加访问计数
                incrementAccessCount(token);

                // 回写 Redis 缓存（保持与 generateAccessToken 一致）
                redisCache.setCacheObject(cacheKey, accessToken.getObjectId(),
                        configHelper.getTokenExpireMinutes(), TimeUnit.MINUTES);

                return accessToken.getObjectId();
            }

            return null;

        } catch (Exception e) {
            log.error("验证访问令牌失败: token={}", token, e);
            return null;
        }
    }

    @Override
    public void logAccess(String objectId, String accessType, String result, String userId) {
        try {
            HttpServletRequest request = ServletUtils.getRequest();
            if (request == null) {
                return;
            }

            OssV2AccessLog accessLog = new OssV2AccessLog();
            accessLog.setObjectId(objectId);

            // 优先使用传入的 userId，如果为空则从请求头获取（兼容性处理）
            if (StringUtils.isEmpty(userId)) {
                userId = ServletUtils.getRequest().getHeader("UserId");
            }
            accessLog.setUserId(userId);

            accessLog.setAccessType(accessType);
            accessLog.setIpAddress(request.getRemoteAddr());
            accessLog.setUserAgent(request.getHeader("User-Agent"));
            accessLog.setAccessResult(result);

            accessLogMapper.insert(accessLog);

        } catch (Exception e) {
            log.error("记录访问日志失败: objectId={}", objectId, e);
        }
    }

    @Override
    public void logPublicAccess(String objectId, String bucketName, String objectKey,
                                String ipAddress, String accessResult, String userAgent) {
        try {
            OssV2AccessLog accessLog = new OssV2AccessLog();
            accessLog.setObjectId(objectId); // 可能为null（如果查询失败）
            accessLog.setUserId(null); // 公开访问，userId为null
            accessLog.setAccessType(OssV2ConfigConstants.AccessType.DIRECT);
            accessLog.setIpAddress(ipAddress);
            accessLog.setUserAgent(userAgent); // 使用传入的 User-Agent
            accessLog.setAccessResult(accessResult);
            accessLog.setCreateTime(new Date());

            accessLogMapper.insert(accessLog);

            log.debug("记录公开访问日志: objectId={}, bucketName={}, objectKey={}, ip={}, userAgent={}, result={}",
                    objectId, bucketName, objectKey, ipAddress, userAgent, accessResult);

        } catch (Exception e) {
            log.error("记录公开访问日志失败: objectId={}, bucketName={}, objectKey={}",
                    objectId, bucketName, objectKey, e);
        }
    }

    @Override
    public boolean checkRateLimit(String objectId, String ipAddress) {
        try {
            // 1. IP级别限制：每分钟最多访问配置的次数
            String ipKey = OssV2Constants.ACCESS_RATE_IP_PREFIX + ipAddress;
            Long ipCount = redisCache.getCacheObject(ipKey);
            if (ipCount == null) {
                redisCache.setCacheObject(ipKey, 1L, 1, TimeUnit.MINUTES);
            } else if (ipCount >= configHelper.getPublicAccessRateLimitMaxRequests()) {
                log.warn("访问频率过高（IP级别）: ip={}", ipAddress);
                return false; // 超过限制
            } else {
                redisCache.setCacheObject(ipKey, ipCount + 1, 1, TimeUnit.MINUTES);
            }

            // 2. 文件级别限制：每分钟最多访问配置的次数
            String fileKey = OssV2Constants.ACCESS_RATE_FILE_PREFIX + objectId;
            Long fileCount = redisCache.getCacheObject(fileKey);
            if (fileCount == null) {
                redisCache.setCacheObject(fileKey, 1L, 1, TimeUnit.MINUTES);
            } else if (fileCount >= configHelper.getPublicAccessRateLimitMaxRequests()) {
                log.warn("访问频率过高（文件级别）: objectId={}", objectId);
                return false; // 超过限制
            } else {
                redisCache.setCacheObject(fileKey, fileCount + 1, 1, TimeUnit.MINUTES);
            }

            return true;

        } catch (Exception e) {
            log.error("检查访问频率失败", e);
            return true; // 出错时允许访问
        }
    }

    @Override
    public void incrementAccessCount(String token) {
        try {
            QueryWrapper<OssV2AccessToken> wrapper = new QueryWrapper<>();
            wrapper.eq("token", token);

            OssV2AccessToken accessToken = accessTokenMapper.selectOne(wrapper);
            if (accessToken != null) {
                accessToken.setAccessCount(accessToken.getAccessCount() + 1);

                // 如果达到最大访问次数，删除token（用完即焚）
                if (accessToken.getAccessCount() >= accessToken.getMaxAccessCount()) {
                    accessTokenMapper.deleteById(accessToken.getId());
                    // 同时删除Redis缓存
                    String cacheKey = OssV2Constants.ACCESS_TOKEN_PREFIX + token;
                    redisCache.deleteObject(cacheKey);
                    log.info("访问令牌已达到最大访问次数，自动删除: token={}", token);
                } else {
                    accessTokenMapper.updateById(accessToken);
                }
            }

        } catch (Exception e) {
            log.error("增加访问次数失败: token={}", token, e);
        }
    }

    @Override
    public void deleteAccessToken(String token) {
        try {
            // 删除数据库记录
            QueryWrapper<OssV2AccessToken> wrapper = new QueryWrapper<>();
            wrapper.eq("token", token);
            accessTokenMapper.delete(wrapper);

            // 删除Redis缓存
            String cacheKey = OssV2Constants.ACCESS_TOKEN_PREFIX + token;
            redisCache.deleteObject(cacheKey);

            log.info("访问令牌已删除: token={}", token);

        } catch (Exception e) {
            log.error("删除访问令牌失败: token={}", token, e);
        }
    }

    /**
     * 根据token获取userId
     */
    private String getUserIdByToken(String token) {
        try {
            QueryWrapper<OssV2AccessToken> wrapper = new QueryWrapper<>();
            wrapper.eq("token", token);
            OssV2AccessToken accessToken = accessTokenMapper.selectOne(wrapper);
            return accessToken != null ? accessToken.getUserId() : null;
        } catch (Exception e) {
            log.error("获取userId失败: token={}", token, e);
            return null;
        }
    }
}
