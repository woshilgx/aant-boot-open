package vip.angryant.project.oss.service.impl;

import com.alibaba.fastjson.JSON;
import com.qiniu.http.Response;
import com.qiniu.storage.Configuration;
import com.qiniu.storage.UploadManager;
import com.qiniu.storage.model.DefaultPutRet;
import com.qiniu.util.Auth;
import com.qiniu.util.StringMap;
import it.sauronsoftware.jave.Encoder;
import it.sauronsoftware.jave.MultimediaInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import vip.angryant.common.utils.IdUtils;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.project.oss.entity.OssAlbum;
import vip.angryant.project.oss.entity.OssObject;
import vip.angryant.project.oss.mapper.OssObjectMapper;
import vip.angryant.project.oss.service.IOssAlbumService;
import vip.angryant.project.oss.service.IOssSettingService;
import vip.angryant.project.oss.service.IQiniuService;
import vip.angryant.project.oss.util.AlbumUtil;
import vip.angryant.project.oss.util.FileUtil;
import vip.angryant.project.oss.util.QiNiuUtil;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Date;

/**
 * @author hqingx@qq.com
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年05月18日 17:19:00
 */
@Service
public class QiniuServiceImpl implements IQiniuService {

    @Autowired
    private IOssSettingService ossSettingService;

    @Autowired
    private IOssAlbumService albumService;

    @Autowired
    private OssObjectMapper ossObjectMapper;

    /**
     * 七牛上传文件
     *
     * @param userId  用户id
     * @param albumId 相册id
     * @param file    文件
     * @return vip.angryant.project.oss.entity.OssObject
     * @author hqingx@qq.com
     * @date 2021-05-18 21:34
     **/
    @Override
    public OssObject upload(String userId, String albumId, MultipartFile file) {
        // 构造一个带指定Zone对象的配置类
        Configuration cfg = new Configuration(QiNiuUtil.getRegion(ossSettingService.getQiniuZone()));

        UploadManager uploadManager = new UploadManager(cfg);
        Auth auth = Auth.create(ossSettingService.getQiniuAk(), ossSettingService.getQiniuSk());

        StringMap map = new StringMap();
        map.put("fsizeLimit",1024L * 500);
        String upToken = auth.uploadToken(ossSettingService.getQiniuBucket());
        try {
            String suffix = FileUtil.getSuffix(file.getOriginalFilename());

            String key = AlbumUtil.genAlbumCode()+ "." + suffix;

            Response response = uploadManager.put(file.getBytes(), key, upToken);
            //解析上传成功的结果

            DefaultPutRet putRet = JSON.parseObject(response.bodyString(), DefaultPutRet.class);
            if (StringUtils.isBlank(albumId)) {
                OssAlbum album = albumService.getDefaultAlbum(userId);
                albumId = album.getId();
            }


            String url = ossSettingService.getQiniuHost() + "/" + putRet.key;
            String fileName = file.getOriginalFilename();
            String strs[] = fileName.split("\\.");
            //存入数据库
            OssObject ossObject = new OssObject();
            ossObject.setFileType(suffix);
            ossObject.setId(key);


            if (FileUtil.VIDEO.equalsIgnoreCase(FileUtil.getFileType(suffix))) {
                Encoder encoder = new Encoder();
                File mediaFile = FileUtil.multipartFileToFile(file);
                MultimediaInfo m = encoder.getInfo(mediaFile);
                long ls = m.getDuration() / 1000; //ls是获取到的秒数
                ossObject.setMediaLen(ls);
                mediaFile.delete();
            } else if (FileUtil.IMAGE.equalsIgnoreCase(FileUtil.getFileType(suffix))) {
                File mediaFile = FileUtil.multipartFileToFile(file);
                BufferedImage image = ImageIO.read(mediaFile);
                if (image != null) {//如果image=null 表示上传的不是图片格式
                    ossObject.setImgHeight(image.getHeight());
                    ossObject.setImgWidth(image.getWidth());
                }
                mediaFile.delete();
            }

            ossObject.setCreateBy(userId);
            ossObject.setOpenFill(false);
            ossObject.setUserId(userId);
            ossObject.setCreateTime(new Date());
            ossObject.setUpdateTime(new Date());
            ossObject.setLogo(url);
            ossObject.setFileUrl(url);
            ossObject.setFileSize(file.getSize());
            ossObject.setFileName(FileUtil.getFileName(file.getOriginalFilename()));

            ossObject.setAlbumId(albumId);
            ossObject.setStoreType("qiniu");
            ossObjectMapper.insert(ossObject);
            return ossObject;
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("上传失败：" + e.getMessage());
        }

    }
}
