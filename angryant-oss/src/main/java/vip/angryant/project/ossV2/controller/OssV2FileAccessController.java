package vip.angryant.project.ossV2.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.framework.redis.RedisCache;
import vip.angryant.project.ossV2.config.OssV2ConfigHelper;
import vip.angryant.project.ossV2.config.OssV2StorageServiceFactory;
import vip.angryant.project.ossV2.constants.OssV2ConfigConstants;
import vip.angryant.project.ossV2.entity.OssV2Object;
import vip.angryant.project.ossV2.service.IOssV2AccessControlService;
import vip.angryant.project.ossV2.service.IOssV2ObjectService;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/**
 * ossV2 文件访问控制器
 * 处理文件的直接访问和token验证
 *
 * @author lgx
 * @date 2025-01-30
 */
@Slf4j
@RestController
@RequestMapping("/ossV2/public")
@Api(tags = "ossV2-文件访问")
public class OssV2FileAccessController {

    @Autowired
    private OssV2StorageServiceFactory storageServiceFactory;

    @Autowired
    private IOssV2AccessControlService accessControlService;

    @Autowired
    private IOssV2ObjectService ossV2ObjectService;

    @Autowired
    private OssV2ConfigHelper configHelper;

    @Autowired
    private RedisCache redisCache;

    /**
     * 检查IP访问频率（使用Redis）
     *
     * @param ip IP地址
     * @return true-允许访问, false-访问过于频繁
     */
    private boolean checkRateLimitWithRedis(String ip) {
        // 检查是否启用限流
        Boolean enableRateLimit = configHelper.getPublicAccessEnableRateLimit();
        if (!enableRateLimit) {
            return true; // 未启用限流，直接放行
        }

        try {
            // 获取限流配置
            Long windowSeconds = configHelper.getPublicAccessRateLimitWindowSeconds();
            Integer maxRequests = configHelper.getPublicAccessRateLimitMaxRequests();

            // 构造Redis Key
            String redisKey = OssV2ConfigConstants.RedisKeys.RATE_LIMIT_KEY_PREFIX + ip;

            // 获取当前计数
            Integer currentCount = redisCache.getCacheObject(redisKey);
            if (currentCount == null) {
                currentCount = 0;
            }

            // 检查是否超限
            if (currentCount >= maxRequests) {
                log.warn("IP访问频率过高: ip={}, count={}, max={}", ip, currentCount, maxRequests);
                return false;
            }

            // 增加计数
            redisCache.setCacheObject(redisKey, currentCount + 1, windowSeconds.intValue(), TimeUnit.SECONDS);

            return true;
        } catch (Exception e) {
            log.error("Redis限流检查异常，降级放行: ip={}", ip, e);
            return true; // Redis异常时降级放行
        }
    }

    /**
     * 获取客户端真实IP地址
     *
     * @param request HTTP请求
     * @return IP地址
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (StringUtils.isEmpty(ip) || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (StringUtils.isEmpty(ip) || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (StringUtils.isEmpty(ip) || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (StringUtils.isEmpty(ip) || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (StringUtils.isEmpty(ip) || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }

        // 处理多个IP的情况（X-Forwarded-For可能包含多个IP）
        if (StringUtils.isNotEmpty(ip) && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }

        return ip;
    }

    /**
     * 检查Referer（防盗链）
     *
     * @param request HTTP请求
     * @return true-允许访问, false-Referer不合法
     */
    private boolean checkReferer(HttpServletRequest request) {
        // 检查是否启用Referer检查
        Boolean enableRefererCheck = configHelper.getPublicAccessEnableRefererCheck();
        if (!enableRefererCheck) {
            return true; // 未启用检查，直接放行
        }

        String referer = request.getHeader("Referer");

        // 如果没有Referer，允许访问（某些浏览器或隐私模式不会发送Referer）
        if (StringUtils.isEmpty(referer)) {
            return true;
        }

        try {
            java.net.URL url = new java.net.URL(referer);
            String host = url.getHost();

            // 获取配置的允许域名列表
            List<String> allowedDomains = configHelper.getPublicAccessAllowedRefererDomains();

            // 检查是否在允许列表中
            for (String domain : allowedDomains) {
                if (host.equals(domain.trim()) || host.endsWith("." + domain.trim())) {
                    return true;
                }
            }

            // 默认允许本地和内网访问
            if (host.equals("localhost") || host.equals("127.0.0.1")) {
                return true;
            }
            if (host.startsWith("192.168.") || host.startsWith("10.") || host.startsWith("172.16.")) {
                return true;
            }

            log.warn("非法Referer: referer={}, host={}", referer, host);
            return false;
        } catch (Exception e) {
            log.error("解析Referer失败: referer={}", referer, e);
            // 解析失败时，根据安全策略决定是否允许访问
            return true; // 或者 return false;
        }
    }

    /**
     * 公开文件直接访问（增加防护措施）
     * GET /ossV2/public/{bucketName}/**
     */
    @ApiOperation("公开文件访问")
    @GetMapping("/{bucketName}/**")
    public ResponseEntity<Resource> accessPublicFile(
            @PathVariable String bucketName,
            HttpServletRequest request) {
        String clientIp = getClientIp(request);
        String objectKey = null;
        String objectId = null;
        String accessResult = OssV2ConfigConstants.AccessResult.SUCCESS;
        String token = request.getParameter("token");  // 获取token参数
        String userAgent = request.getHeader("User-Agent");  // 获取 User-Agent

        try {
            // ========== Token验证（私有文件） ==========
            if (StringUtils.isNotEmpty(token)) {
                // 有token：验证token并允许访问私有文件
                try {
                    // 通过token获取objectId
                    String targetObjectId = accessControlService.verifyAccessToken(token, "PREVIEW");
                    if (StringUtils.isEmpty(targetObjectId)) {
                        log.warn("Token验证失败: token={}", token);
                        return ResponseEntity.status(401).build();  // 401 Unauthorized
                    }

                    // 查询文件信息获取objectKey
                    OssV2Object ossObject = ossV2ObjectService.getById(targetObjectId);
                    if (ossObject == null) {
                        log.warn("文件不存在: objectId={}", targetObjectId);
                        return ResponseEntity.notFound().build();
                    }

                    objectId = ossObject.getId();
                    objectKey = ossObject.getObjectKey();

                    // 从存储服务获取文件
                    byte[] fileBytes = storageServiceFactory.getActiveStorageService().getObjectBytes(bucketName, objectKey);
                    if (fileBytes == null) {
                        return ResponseEntity.notFound().build();
                    }

                    // 获取文件扩展名以确定Content-Type
                    String contentType = getContentType(objectKey);

                    // 私有文件访问不记录公开访问日志
                    return ResponseEntity.ok()
                            .contentType(MediaType.parseMediaType(contentType))
                            .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + getFileName(objectKey) + "\"")
                            .body(new org.springframework.core.io.ByteArrayResource(fileBytes));

                } catch (Exception e) {
                    log.error("Token验证失败: token={}", token, e);
                    return ResponseEntity.status(401).build();  // 401 Unauthorized
                }
            }

            // ========== ✅ 公开文件访问安全防护检查 ==========

            // 1. IP限流检查
            if (!checkRateLimitWithRedis(clientIp)) {
                log.warn("IP访问频率过高，拒绝访问: ip={}", clientIp);
                accessResult = OssV2ConfigConstants.AccessResult.DENIED;
                return ResponseEntity.status(429).build(); // 429 Too Many Requests
            }

            // 2. Referer防盗链检查
            if (!checkReferer(request)) {
                log.warn("Referer检查失败，拒绝访问: referer={}", request.getHeader("Referer"));
                accessResult = OssV2ConfigConstants.AccessResult.DENIED;
                return ResponseEntity.status(403).build(); // 403 Forbidden
            }

            // ========== 原有公开文件访问逻辑 ==========

            // 获取objectKey（去除bucketName后的路径）
            String requestURI = request.getRequestURI();
            objectKey = extractObjectKey(requestURI, bucketName);

            if (objectKey == null || objectKey.isEmpty()) {
                accessResult = OssV2ConfigConstants.AccessResult.DENIED;
                return ResponseEntity.notFound().build();
            }

            // 查询objectId（用于日志记录）
            try {
                QueryWrapper<OssV2Object> queryWrapper = new QueryWrapper<>();
                queryWrapper.eq("bucket_name", bucketName)
                        .eq("object_key", objectKey);
                OssV2Object ossObject = ossV2ObjectService.getOne(queryWrapper);
                if (ossObject != null) {
                    objectId = ossObject.getId();
                    // 验证是否为公开文件
                    if (!"PUBLIC".equals(ossObject.getAccessLevel())) {
                        log.warn("尝试访问私有文件但未提供token: bucketName={}, objectKey={}", bucketName, objectKey);
                        accessResult = OssV2ConfigConstants.AccessResult.DENIED;
                        return ResponseEntity.status(401).build();  // 401 Unauthorized
                    }
                }
            } catch (Exception e) {
                log.warn("查询objectId失败: bucketName={}, objectKey={}", bucketName, objectKey, e);
            }

            // 从存储服务获取文件
            byte[] fileBytes = storageServiceFactory.getActiveStorageService().getObjectBytes(bucketName, objectKey);
            if (fileBytes == null) {
                accessResult = OssV2ConfigConstants.AccessResult.DENIED;
                return ResponseEntity.notFound().build();
            }

            // 获取文件扩展名以确定Content-Type
            String contentType = getContentType(objectKey);

            // 记录访问日志（异步）
            logPublicAccessAsync(objectId, bucketName, objectKey, clientIp, accessResult, userAgent);

            // 返回文件（不带缓存控制头）
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + getFileName(objectKey) + "\"")
                    .body(new org.springframework.core.io.ByteArrayResource(fileBytes));

        } catch (Exception e) {
            log.error("访问文件失败", e);
            accessResult = OssV2ConfigConstants.AccessResult.DENIED;
            return ResponseEntity.status(500).build();
        } finally {
            // 如果是公开文件访问被拒绝的情况，记录日志
            if (StringUtils.isEmpty(token) && OssV2ConfigConstants.AccessResult.DENIED.equals(accessResult)) {
                logPublicAccessAsync(objectId, bucketName, objectKey, clientIp, accessResult, userAgent);
            }
        }
    }

    /**
     * 异步记录公开访问日志（带采样）
     *
     * @param objectId 对象ID
     * @param bucketName 存储桶名称
     * @param objectKey 对象Key
     * @param ipAddress IP地址
     * @param accessResult 访问结果
     * @param userAgent 用户代理（浏览器信息）
     */
    private void logPublicAccessAsync(String objectId, String bucketName, String objectKey,
                                      String ipAddress, String accessResult, String userAgent) {
        // 检查是否启用访问日志
        Boolean enableAccessLog = configHelper.getPublicAccessEnableAccessLog();
        if (!enableAccessLog) {
            return; // 未启用日志，不记录
        }

        // 采样判断
        Double sampleRate = configHelper.getPublicAccessAccessLogSampleRate();
        if (Math.random() > sampleRate) {
            return; // 不在采样范围内，跳过记录
        }

        // 判断是否异步记录
        Boolean asyncLog = configHelper.getPublicAccessAsyncLog();

        if (asyncLog) {
            // 异步记录
            CompletableFuture.runAsync(() -> {
                try {
                    accessControlService.logPublicAccess(objectId, bucketName, objectKey, ipAddress, accessResult, userAgent);
                } catch (Exception e) {
                    log.error("异步记录访问日志失败: objectId={}, bucketName={}, objectKey={}",
                            objectId, bucketName, objectKey, e);
                }
            });
        } else {
            // 同步记录
            try {
                accessControlService.logPublicAccess(objectId, bucketName, objectKey, ipAddress, accessResult, userAgent);
            } catch (Exception e) {
                log.error("记录访问日志失败: objectId={}, bucketName={}, objectKey={}",
                        objectId, bucketName, objectKey, e);
            }
        }
    }

    /**
     * 从请求URI中提取objectKey
     *
     * @param requestURI 请求URI
     * @param bucketName 存储桶名称
     * @return objectKey
     */
    private String extractObjectKey(String requestURI, String bucketName) {
        String prefix = "/ossV2/public/" + bucketName + "/";
        if (requestURI.startsWith(prefix)) {
            return requestURI.substring(prefix.length());
        }
        return null;
    }

    /**
     * 根据文件扩展名获取Content-Type
     *
     * @param filename 文件名
     * @return Content-Type
     */
    private String getContentType(String filename) {
        String extension = filename.substring(filename.lastIndexOf(".") + 1).toLowerCase();
        switch (extension) {
            case "jpg":
            case "jpeg":
                return "image/jpeg";
            case "png":
                return "image/png";
            case "gif":
                return "image/gif";
            case "bmp":
                return "image/bmp";
            case "webp":
                return "image/webp";
            case "svg":
                return "image/svg+xml";
            case "pdf":
                return "application/pdf";
            case "txt":
                return "text/plain";
            case "html":
                return "text/html";
            case "css":
                return "text/css";
            case "js":
                return "application/javascript";
            case "json":
                return "application/json";
            case "xml":
                return "application/xml";
            case "mp4":
                return "video/mp4";
            case "mp3":
                return "audio/mpeg";
            case "zip":
                return "application/zip";
            case "rar":
                return "application/x-rar-compressed";
            default:
                return "application/octet-stream";
        }
    }

    /**
     * 从文件路径中提取文件名
     *
     * @param filePath 文件路径
     * @return 文件名
     */
    private String getFileName(String filePath) {
        if (filePath == null || filePath.isEmpty()) {
            return "file";
        }
        int lastSlash = filePath.lastIndexOf("/");
        if (lastSlash >= 0) {
            return filePath.substring(lastSlash + 1);
        }
        return filePath;
    }
}
