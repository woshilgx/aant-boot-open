package vip.angryant.project.oss.service;

import org.springframework.web.multipart.MultipartFile;
import vip.angryant.project.oss.entity.OssObject;

/**
 * @author hqingx@qq.com
 * @version 1.0.0
 * @Description TODO 七牛上传
 * @createTime 2021年05月18日 17:18:00
 */
public interface IQiniuService {
    OssObject upload(String userId,String albumId,MultipartFile file);
}
