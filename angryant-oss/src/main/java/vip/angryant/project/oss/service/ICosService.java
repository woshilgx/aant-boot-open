package vip.angryant.project.oss.service;

import org.springframework.web.multipart.MultipartFile;
import vip.angryant.project.oss.entity.OssObject;
import vip.angryant.project.oss.vo.ZosDownloadLinkRet;

import java.net.URL;

public interface ICosService {

    ZosDownloadLinkRet generateObjectDownloadLink(String key);

    OssObject upload(String userId, String albumId, MultipartFile file);
}
