package vip.angryant.project.oss.service.impl;

import com.qcloud.cos.COSClient;
import com.qcloud.cos.ClientConfig;
import com.qcloud.cos.auth.BasicCOSCredentials;
import com.qcloud.cos.auth.BasicSessionCredentials;
import com.qcloud.cos.auth.COSCredentials;
import com.qcloud.cos.http.HttpMethodName;
import com.qcloud.cos.model.ObjectMetadata;
import com.qcloud.cos.model.PutObjectRequest;
import com.qcloud.cos.model.PutObjectResult;
import com.qcloud.cos.region.Region;
import it.sauronsoftware.jave.Encoder;
import it.sauronsoftware.jave.MultimediaInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import vip.angryant.project.oss.entity.OssObject;
import vip.angryant.project.oss.mapper.OssObjectMapper;
import vip.angryant.project.oss.service.ICosService;
import vip.angryant.project.oss.service.IOssSettingService;
import vip.angryant.project.oss.util.AlbumUtil;
import vip.angryant.project.oss.util.FileUtil;
import vip.angryant.project.oss.vo.ZosDownloadLinkRet;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.net.URL;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Service
public class CosServiceImpl implements ICosService {


    @Autowired
    private IOssSettingService ossSettingService;


    @Autowired
    private OssObjectMapper ossObjectMapper;


    @Override
    public ZosDownloadLinkRet generateObjectDownloadLink(String key) {
        // 调用 COS 接口之前必须保证本进程存在一个 COSClient 实例，如果没有则创建
        // 详细代码参见本页：创建 COSClient
        COSClient cosClient = createCOSClient();

        // 存储桶的命名格式为 BucketName-APPID，此处填写的存储桶名称必须为此格式
        String bucketName = ossSettingService.getCosBucketName();
        // 对象键(Key)是对象在存储桶中的唯一标识。详情请参见 [对象键](https://cloud.tencent.com/document/product/436/13324)

        // 设置签名过期时间(可选), 若未进行设置则默认使用 ClientConfig 中的签名过期时间(1小时)
        // 这里设置签名在半个小时后过期
        Date expirationDate = new Date(System.currentTimeMillis() + 30 * 60 * 1000);

        // 填写本次请求的参数，需与实际请求相同，能够防止用户篡改此签名的 HTTP 请求的参数
        Map<String, String> params = new HashMap<String, String>();

        // 填写本次请求的头部，需与实际请求相同，能够防止用户篡改此签名的 HTTP 请求的头部
        Map<String, String> headers = new HashMap<String, String>();

        // 请求的 HTTP 方法，上传请求用 PUT，下载请求用 GET，删除请求用 DELETE
        HttpMethodName method = HttpMethodName.GET;

        URL url = cosClient.generatePresignedUrl(bucketName, key, expirationDate, method, headers, params);
        System.out.println(url.toString());

        // 确认本进程不再使用 cosClient 实例之后，关闭即可
        cosClient.shutdown();
        ZosDownloadLinkRet ret = new ZosDownloadLinkRet();
        ret.setTimeout(30);
        ret.setUrl(url.toString());
        return ret;
    }

    @Override
    public OssObject upload(String userId, String albumId, MultipartFile file) {

        try {
            // 调用 COS 接口之前必须保证本进程存在一个 COSClient 实例，如果没有则创建
            // 详细代码参见本页：创建 COSClient
            COSClient cosClient = createCOSClient();

            // 存储桶的命名格式为 BucketName-APPID，此处填写的存储桶名称必须为此格式
            String bucketName = ossSettingService.getCosBucketName();
            String tmRegion = ossSettingService.getCosRegion();
            // 对象键(Key)是对象在存储桶中的唯一标识。详情请参见 [对象键](https://cloud.tencent.com/document/product/436/13324)
            String suffix = FileUtil.getSuffix(file.getOriginalFilename());
            String key = AlbumUtil.genAlbumCode()+ "." + suffix;

            // 5. 创建上传请求
            PutObjectRequest putObjectRequest = new PutObjectRequest(bucketName, key, file.getInputStream(), null);

            // 6. 可选：设置元数据
            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setContentType("application/octet-stream"); // 设置内容类型
            putObjectRequest.setMetadata(metadata);

            PutObjectResult result = cosClient.putObject(putObjectRequest);

            String url = "https://" + bucketName + ".cos." + tmRegion +".myqcloud.com/" + key;
            // 确认本进程不再使用 cosClient 实例之后，关闭即可
            cosClient.shutdown();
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
            ossObject.setStoreType("tx_oss");
            ossObjectMapper.insert(ossObject);
            return ossObject;
        }catch (Exception e){
            e.printStackTrace();
        }
        return null;
    }

    // 创建 COSClient 实例，这个实例用来后续调用请求
    COSClient createCOSClient() {
        // 这里需要已经获取到临时密钥的结果。
        // 临时密钥的生成参见 https://cloud.tencent.com/document/product/436/14048#cos-sts-sdk
        String tmpSecretId = ossSettingService.getCosSecretId();
        String tmpSecretKey = ossSettingService.getCosSecretKey();
        String tmRegion = ossSettingService.getCosRegion();

        COSCredentials cred = new BasicCOSCredentials(tmpSecretId, tmpSecretKey);

        // ClientConfig 中包含了后续请求 COS 的客户端设置：
        ClientConfig clientConfig = new ClientConfig();

        // 设置 bucket 的地域
        // COS_REGION 请参见 https://cloud.tencent.com/document/product/436/6224
        clientConfig.setRegion(new Region(tmRegion));

        // 以下的设置，是可选的：

        // 设置 socket 读取超时，默认 30s
        // clientConfig.setSocketTimeout(30*1000);
        // 设置建立连接超时，默认 30s
        // clientConfig.setConnectionTimeout(30*1000);

        // 如果需要的话，设置 http 代理，ip 以及 port
        // clientConfig.setHttpProxyIp("httpProxyIp");
        // clientConfig.setHttpProxyPort(80);

        // 生成 cos 客户端。
        return new COSClient(cred, clientConfig);
    }
}
