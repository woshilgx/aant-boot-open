package vip.angryant.project.oss.service.impl;

import java.awt.image.BufferedImage;
import java.io.*;
import java.net.URL;
import java.util.Date;

import com.aliyun.oss.*;
import com.aliyun.oss.model.*;
import it.sauronsoftware.jave.Encoder;
import it.sauronsoftware.jave.EncoderException;
import it.sauronsoftware.jave.InputFormatException;
import it.sauronsoftware.jave.MultimediaInfo;
import org.mp4parser.IsoFile;
import org.mp4parser.boxes.iso14496.part12.MovieHeaderBox;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import vip.angryant.common.exception.CustomException;
import vip.angryant.common.utils.IdUtils;
import vip.angryant.common.utils.PropertiesUtil;
import vip.angryant.common.utils.SecurityUtils;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.project.oss.entity.OssObject;
import vip.angryant.project.oss.mapper.OssObjectMapper;
import vip.angryant.project.oss.service.IAliOssService;
import vip.angryant.project.oss.service.IOssSettingService;
import vip.angryant.project.oss.util.AlbumUtil;
import vip.angryant.project.oss.util.AliOssClientUtil;
import vip.angryant.project.oss.util.FileUtil;
import vip.angryant.project.oss.util.PathUtil;
import vip.angryant.project.oss.vo.ZosDownloadLinkRet;

import javax.imageio.ImageIO;

/**
 * @author hqingx@qq.com
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年05月19日 10:49:00
 */
@Service
public class AliOssServiceImpl implements IAliOssService {


    @Autowired
    private IOssSettingService ossSettingService;

    @Autowired
    private OssObjectMapper ossObjectMapper;


    @Autowired
    private AliOssClientUtil aliOssClientUtil;

    @Override
    public OssObject upload(String userId, String albumId, MultipartFile file) {
        /*
         * Constructs a client instance with your account for accessing OSS
         */


        boolean tenantOpen = PropertiesUtil.get("angryantt.tenant.open",Boolean.class,false);
        String tenantCode = SecurityUtils.getDatasourceCode();

        String endpoint = ossSettingService.getAliyunEndpoint();
        String accessKeyId = ossSettingService.getAliyunAccessKeyId();
        String accessKeySecret = ossSettingService.getAliyunAccessKeySecret();

        String bucketName = ossSettingService.getAliyunBucketName();

        OSS ossClient = new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);
        String suffix = FileUtil.getSuffix(file.getOriginalFilename());
        String key = AlbumUtil.genAlbumCode()+ "." + suffix;

        try {

            /*
             * Determine whether the bucket exists
             */
            if (!ossClient.doesBucketExist(bucketName)) {
                /*
                 * Create a new OSS bucket
                 */
                ossClient.createBucket(bucketName);
                CreateBucketRequest createBucketRequest= new CreateBucketRequest(bucketName);
                createBucketRequest.setCannedACL(CannedAccessControlList.PublicRead);
                ossClient.createBucket(createBucketRequest);
            }

            ListBucketsRequest listBucketsRequest = new ListBucketsRequest();
            listBucketsRequest.setMaxKeys(500);


            String savePath = userId + "/" + albumId + "/" + PathUtil.genPath1();

            // 如果是租户模式加上租户前缀
            if (tenantOpen){
                savePath = tenantCode + "/" + savePath;
            }

            String baseUrl = ossSettingService.getAliyunBucketUrl();
            String fullUrl = baseUrl + "/" +savePath+ "/" + key;

            /*
             * Upload an object to your bucket
             */
            File f = FileUtil.multipartFileToFile(file);
            ossClient.putObject(new PutObjectRequest(bucketName, savePath + "/" + key, f));

            /*
             * Determine whether an object residents in your bucket
             */

            ossClient.setObjectAcl(bucketName, savePath + "/" + key, CannedAccessControlList.PublicRead);
            ossClient.setObjectAcl(bucketName, savePath + "/" + key, CannedAccessControlList.Default);

            ObjectAcl objectAcl = ossClient.getObjectAcl(bucketName, savePath + "/" + key);


            OSSObject object = ossClient.getObject(bucketName, savePath + "/" + key);

            String uri = object.getResponse().getUri();

            uri = StringUtils.isBlank(baseUrl)?uri:fullUrl;
            OssObject ossObject = new OssObject();
            ossObject.setFileType(suffix);
            ossObject.setId(key);


            if (FileUtil.VIDEO.equalsIgnoreCase(FileUtil.getFileType(suffix))) {
                try{

                    IsoFile isoFile = new IsoFile(f);
                    MovieHeaderBox headerBox = isoFile.getMovieBox().getMovieHeaderBox();

                    // 计算时长：duration / timescale
                    double duration = headerBox.getDuration()  / headerBox.getTimescale();

                    isoFile.close();

                    long ls = Double.valueOf(Math.ceil(duration)).longValue(); //ls是获取到的秒数
                    ossObject.setMediaLen(ls);
                }catch (Exception e){
                    e.printStackTrace();
                }

            } else if (FileUtil.IMAGE.equalsIgnoreCase(FileUtil.getFileType(suffix))) {
                BufferedImage image = ImageIO.read(f);
                if (image != null) {//如果image=null 表示上传的不是图片格式
                    ossObject.setImgHeight(image.getHeight());
                    ossObject.setImgWidth(image.getWidth());
                }
            }

            f.delete();

            ossObject.setCreateBy(userId);
            ossObject.setOpenFill(false);
            ossObject.setUserId(userId);
            ossObject.setCreateTime(new Date());
            ossObject.setUpdateTime(new Date());
            ossObject.setLogo(uri);
            ossObject.setFileUrl(uri);
            ossObject.setFileSize(file.getSize());
            ossObject.setFileName(FileUtil.getFileName(file.getOriginalFilename()));

            ossObject.setAlbumId(albumId);
            ossObject.setStoreType("ali_oss");
            ossObjectMapper.insert(ossObject);

            return ossObject;
        } catch (OSSException oe) {
            System.out.println("Caught an OSSException, which means your request made it to OSS, "
                    + "but was rejected with an error response for some reason.");
            System.out.println("Error Message: " + oe.getErrorMessage());
            System.out.println("Error Code:       " + oe.getErrorCode());
            System.out.println("Request ID:      " + oe.getRequestId());
            System.out.println("Host ID:           " + oe.getHostId());
        } catch (ClientException | IOException ce) {
            System.out.println("Caught an ClientException, which means the client encountered "
                    + "a serious internal problem while trying to communicate with OSS, "
                    + "such as not being able to access the network.");
            System.out.println("Error Message: " + ce.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            /*
             * Do not forget to shut down the client finally to release all allocated resources.
             */
            ossClient.shutdown();
        }

        return new OssObject();
    }



    public static void main(String[] args) throws EncoderException {

        try {
//            IsoFile isoFile = new IsoFile("/Users/xiehuanqing/Documents/临时/1468_1756365055.mp4");
            IsoFile isoFile = new IsoFile("/Users/xiehuanqing/Documents/临时/音频mp3.mp3");
            MovieHeaderBox headerBox = isoFile.getMovieBox().getMovieHeaderBox();

            // 计算时长：duration / timescale
            double duration = (double) headerBox.getDuration()  / headerBox.getTimescale();

            isoFile.close();
        } catch (IOException e) {
            throw new RuntimeException("解析MP4文件失败: " + e.getMessage(),  e);
        }

        Encoder encoder = new Encoder();
        MultimediaInfo m = encoder.getInfo(new File("/Users/xiehuanqing/Documents/临时/1468_1756365055.mp4"));

        long ls = m.getDuration() / 1000; //ls是获取到的秒数
    }

    @Override
    public String upload(MultipartFile file) {
        String bucketName = ossSettingService.getAliyunBucketName();

        OSS ossClient = aliOssClientUtil.getClient();
        String suffix = FileUtil.getSuffix(file.getOriginalFilename());
        String key = AlbumUtil.genAlbumCode()+ "." + suffix;

        try {

            /*
             * Determine whether the bucket exists
             */
            if (!ossClient.doesBucketExist(bucketName)) {
                /*
                 * Create a new OSS bucket
                 */
                ossClient.createBucket(bucketName);
                CreateBucketRequest createBucketRequest = new CreateBucketRequest(bucketName);
                createBucketRequest.setCannedACL(CannedAccessControlList.PublicRead);
                ossClient.createBucket(createBucketRequest);
            }

            ListBucketsRequest listBucketsRequest = new ListBucketsRequest();
            listBucketsRequest.setMaxKeys(500);


            /*
             * Upload an object to your bucket
             */
            File f = FileUtil.multipartFileToFile(file);
            ossClient.putObject(new PutObjectRequest(bucketName,  key, f));
            f.delete();
            /*
             * Determine whether an object residents in your bucket
             */

            ossClient.setObjectAcl(bucketName, key, CannedAccessControlList.PublicRead);
            ossClient.setObjectAcl(bucketName, key, CannedAccessControlList.Default);

            OSSObject object = ossClient.getObject(bucketName, key);

            String uri = object.getResponse().getUri();

            return uri;

        } catch (EncoderException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }

    @Override
    public ZosDownloadLinkRet generatePresignedUrl(String path) {
        String bucketName = ossSettingService.getAliyunBucketName();
        Integer timeout = ossSettingService.getAliossUrlTimeout();

        OSS ossClient = aliOssClientUtil.getClient();
        URL signedUrl = null;
        try {
            // 指定生成的签名URL过期时间，单位为毫秒。本示例以设置过期时间为1小时为例。
            Date expiration = new Date(new Date().getTime() + timeout * 60 * 1000L);

            // 生成签名URL。
            GeneratePresignedUrlRequest request = new GeneratePresignedUrlRequest(bucketName, path, HttpMethod.GET);
            // 设置过期时间。
            request.setExpiration(expiration);

            // 通过HTTP GET请求生成签名URL。
            signedUrl = ossClient.generatePresignedUrl(request);
            return new ZosDownloadLinkRet().setUrl(signedUrl.toString()).setTimeout(timeout);
            // 打印签名URL。
        } catch (OSSException oe) {
            throw new CustomException(oe.getMessage());
        } catch (ClientException ce) {
            throw new CustomException(ce.getMessage());
        }
    }

}
