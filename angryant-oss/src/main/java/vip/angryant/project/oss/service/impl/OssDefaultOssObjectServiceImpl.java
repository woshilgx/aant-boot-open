package vip.angryant.project.oss.service.impl;

import com.alipay.api.domain.CustomerEntity;
import it.sauronsoftware.jave.EncoderException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import vip.angryant.common.exception.BaseException;
import vip.angryant.common.exception.CustomException;
import vip.angryant.common.utils.PropertiesUtil;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.framework.datasource.DynamicDataSource;
import vip.angryant.framework.datasource.DynamicDataSourceContextHolder;
import vip.angryant.framework.service.IAvatarUploadService;
import vip.angryant.project.oss.entity.OssAlbum;
import vip.angryant.project.oss.entity.OssObject;
import vip.angryant.project.oss.service.*;
import vip.angryant.project.oss.util.PathUtil;
import vip.angryant.project.oss.util.StoreTypeUtil;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;

/**
 * @author hqingx@qq.com
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年05月29日 12:57:00
 */
@Service
public class OssDefaultOssObjectServiceImpl implements IOssDefaultOssObjectService, IAvatarUploadService {


    @Autowired
    private IOssObjectService ossObjectService;

    @Autowired
    private IOssAlbumService albumService;


    @Autowired
    private IQiniuService qiniuService;

    @Autowired
    private IAliOssService aliOssService;

    @Autowired
    private ICosService cosService;

    @Autowired
    private IOssSettingService ossSettingService;

    @Autowired
    private IZosService zosService;

    @Override
    public OssObject uploadFile(MultipartFile file, String albumId, String userId) throws IOException, EncoderException {
        String storeType = ossSettingService.getStoreType();
        return this.uploadFile(file,albumId,userId,storeType);
    }

    @Override
    public OssObject uploadFile(File file, String albumId, String userId) throws IOException, EncoderException {

        return this.uploadFile(file,albumId,userId,"");
    }

    @Override
    public OssObject uploadFile(File file, String albumId, String userId,String folderName) throws IOException, EncoderException {

        String storeType = ossSettingService.getStoreType();

        OssObject oo = null;
        if (StoreTypeUtil.LOCAL.equalsIgnoreCase(storeType)) {
            if (StringUtils.isBlank(albumId)) {
                oo = this.uploadFileToDefaultAlbmn(file, userId);
            } else {
                oo = ossObjectService.uploadToAlbum(userId, albumId, file);
            }
        }else if (StoreTypeUtil.TY_OSS.equalsIgnoreCase(storeType)) {
            oo = zosService.putObject(file, albumId, userId,folderName);
        }  else {
            throw new RuntimeException("请设置oss参数");
        }

        return oo;
    }

    @Override
    public OssObject uploadFile(MultipartFile file, String albumId, String userId,String storeType) throws IOException, EncoderException {

        storeType = StringUtils.isBlank(storeType)?ossSettingService.getStoreType():storeType;

        OssObject oo = null;
        if (StoreTypeUtil.LOCAL.equalsIgnoreCase(storeType)) {
            if (StringUtils.isBlank(albumId)) {
                oo = this.uploadFileToDefaultAlbmn(file, userId);
            } else {
                oo = ossObjectService.uploadToAlbum(userId, albumId, file);
            }
        } else if (StoreTypeUtil.QINIU.equalsIgnoreCase(storeType)) {
            oo = qiniuService.upload(userId, albumId, file);
        } else if (StoreTypeUtil.ALI_OSS.equalsIgnoreCase(storeType)) {
            oo = aliOssService.upload(userId, albumId, file);
        } else {
            throw new RuntimeException("请设置oss参数");
        }

        return oo;
    }

    @Override
    public OssObject uploadFile(InputStream inputStream, String albumId, String userId ,String fileName) throws IOException, EncoderException {
        OssObject oo = ossObjectService.uploadToAlbum(userId, albumId, inputStream,fileName);
        return oo;
    }

    @Override
    public OssObject uploadFileToDefaultAlbmn(MultipartFile file, String userId) throws IOException, EncoderException {
        OssAlbum album = albumService.getDefaultAlbum(userId);

        return this.uploadFile(file, album.getId(), userId);
    }

    @Override
    public OssObject uploadFileToDefaultAlbmn(File file, String userId) throws IOException, EncoderException {
        OssAlbum album = albumService.getDefaultAlbum(userId);

        return this.uploadFile(file, album.getId(), userId);
    }

    @Override
    public OssObject uploadFileToDefaultAlbmn(MultipartFile file, String userId, String storeType) throws IOException, EncoderException {
        OssAlbum album = albumService.getDefaultAlbum(userId);

        return this.uploadFile(file, album.getId(), userId,storeType);
    }


    /**
     * 上传到安全目录 不能被访问的
     *
     * @param file
     * @return vip.angryant.project.oss.entity.OssObject
     * @author hqingx@qq.com
     * @date 2022-05-24 14:53
     **/
    @Override
    public String uploadFileToSecret(MultipartFile file) throws IOException, EncoderException {
        String fileName = file.getOriginalFilename();
        String strs[] = fileName.split("\\.");
        String fileType = strs[strs.length - 1];
        // 上传文件路径
        String basePath = PropertiesUtil.get("angryant.secretPath",String.class,"");
        if (StringUtils.isBlank(basePath)){
            throw new BaseException("请配置安全文件夹目录路径，angryan.secretPath");
        }


        String filePath = PathUtil.genUuidNameWitchYmd(fileType);
        String str = basePath.substring(basePath.length() - 1);

        if (!("/".equalsIgnoreCase(str) || "\\".equalsIgnoreCase(str))) {
            basePath = basePath + File.separator;
        }


        String fileFullPath = basePath + DynamicDataSourceContextHolder.getDataSourceType() + File.separator + filePath;
        File desc = new File(fileFullPath);

        if (!desc.getParentFile().exists()) {
            desc.getParentFile().mkdirs();
        }
        if (!desc.exists()) {
            desc.createNewFile();
        }
        file.transferTo(desc);

        return filePath;
    }

    @Override
    public OssObject uploadFileToDefaultAlbmn(InputStream inputStream, String userId,String fileName) throws IOException, EncoderException {
        OssAlbum album = albumService.getDefaultAlbum(userId);

        return this.uploadFile(inputStream, album.getId(), userId,fileName);
    }

    // 上传头像
    @Override
    public String updateAvatar(MultipartFile multipartFile, String userId) {
        try {
            OssObject ossObject = this.uploadFileToDefaultAlbmn(multipartFile, userId);
            return ossObject.getFileUrl();
        }catch (Exception e){
            throw new CustomException(e.getMessage());
        }
    }
}
