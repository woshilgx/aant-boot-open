package vip.angryant.project.oss.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vip.angryant.framework.aspectj.lang.annotation.Log;
import vip.angryant.framework.aspectj.lang.enums.BusinessType;
import vip.angryant.framework.redis.RedisCache;
import vip.angryant.framework.web.entity.AjaxResult;
import vip.angryant.project.oss.service.IAliOssService;
import vip.angryant.project.oss.vo.ZosDownloadLinkRet;

import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/oss/aliyunoss")
public class AliyunOssController {

    @Autowired
    private RedisCache redisCache;


    @Autowired
    private IAliOssService aliOssService;

    @GetMapping("getUrl")
    @Log(title = "获取天翼云oss文件链接", businessType = BusinessType.VIEW)
    public AjaxResult getUrl(String path){

        if (redisCache.hasKey(path)){
            ZosDownloadLinkRet ret = redisCache.getCacheObject(path);
            return AjaxResult.success(ret);
        }

        ZosDownloadLinkRet ret = aliOssService.generatePresignedUrl(path);
        AjaxResult result = AjaxResult.success();
        result.put("data",ret);

        // 缓存到结果 减少接口请求次数，和前端的流量（浏览器同样的链接会自动缓存到本地）
        redisCache.setCacheObject(path,ret,ret.getTimeout(), TimeUnit.MINUTES);
        return result;
    }
}
