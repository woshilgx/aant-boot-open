package vip.angryant.project.oss.service;

import org.springframework.web.multipart.MultipartFile;
import vip.angryant.project.oss.entity.OssObject;
import vip.angryant.project.oss.vo.ZosDownloadLinkRet;

/**
 * @author hqingx@qq.com
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年05月19日 10:48:00
 */
public interface IAliOssService {
    OssObject upload(String userId, String albumId, MultipartFile file);
    String upload(MultipartFile file);

    ZosDownloadLinkRet generatePresignedUrl(String path);
}
