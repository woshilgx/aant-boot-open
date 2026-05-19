package vip.angryant.project.oss.service;

import com.amazonaws.services.s3.model.PutObjectResult;
import vip.angryant.project.oss.entity.OssObject;
import vip.angryant.project.oss.vo.ZosDownloadLinkRet;

import java.io.File;

public interface IZosService {
    ZosDownloadLinkRet generateObjectDownloadLink(String key);

    OssObject putObject(File file, String albumId, String userId,String folderName);
}
