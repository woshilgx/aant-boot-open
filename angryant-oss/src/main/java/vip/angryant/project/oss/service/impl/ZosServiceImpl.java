package vip.angryant.project.oss.service.impl;

import com.amazonaws.ClientConfiguration;
import com.amazonaws.HttpMethod;
import com.amazonaws.Protocol;
import com.amazonaws.auth.AWSCredentials;
import com.amazonaws.auth.AWSStaticCredentialsProvider;
import com.amazonaws.auth.BasicAWSCredentials;
import com.amazonaws.client.builder.AwsClientBuilder;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.s3.model.GeneratePresignedUrlRequest;
import com.amazonaws.services.s3.model.PresignedUrlUploadRequest;
import com.amazonaws.services.s3.model.PutObjectRequest;
import com.amazonaws.services.s3.model.PutObjectResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import vip.angryant.common.exception.CustomException;
import vip.angryant.common.utils.PropertiesUtil;
import vip.angryant.common.utils.SecurityUtils;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.framework.datasource.DynamicDataSourceContextHolder;
import vip.angryant.project.oss.entity.OssObject;
import vip.angryant.project.oss.mapper.OssObjectMapper;
import vip.angryant.project.oss.service.IOssSettingService;
import vip.angryant.project.oss.service.IZosService;
import vip.angryant.project.oss.util.AlbumUtil;
import vip.angryant.project.oss.util.FileUtil;
import vip.angryant.project.oss.util.PathUtil;
import vip.angryant.project.oss.vo.ZosDownloadLinkRet;

import java.io.File;
import java.net.URL;
import java.util.Date;

@Service
public class ZosServiceImpl implements IZosService {

    @Autowired
    private IOssSettingService ossSettingService;

    @Autowired
    private OssObjectMapper ossObjectMapper;

    @Override
    public ZosDownloadLinkRet generateObjectDownloadLink(String key) {
        AmazonS3 s3Client = null;
        try {

            String accessKey = ossSettingService.getZosKey();
            String secret = ossSettingService.getZosSecret();
            String endPoint = ossSettingService.getZosEndPoint();
            String Bucket = ossSettingService.getZosBucket();
            Integer timeout = ossSettingService.getZosTimeOut();
            AWSCredentials credentials = new BasicAWSCredentials(accessKey,
                    secret);
            ClientConfiguration awsClientConfig = new ClientConfiguration();
            awsClientConfig.setSignerOverride("AWSS3V4SignerType");
            awsClientConfig.setProtocol(Protocol.HTTP);
            s3Client = AmazonS3ClientBuilder.standard()
                    .withCredentials(new
                            AWSStaticCredentialsProvider(credentials))
                    .withClientConfiguration(awsClientConfig)
                    .withEndpointConfiguration(new
                            AwsClientBuilder.EndpointConfiguration(endPoint, ""))
                    .disableChunkedEncoding()
                    .enablePathStyleAccess()
                    .build();
            System.out.print("=====connect success=====\n");
            Date expiration = new Date();
            long expTimeMills = expiration.getTime();
            expTimeMills += 1000 * 60 * timeout;
            expiration.setTime(expTimeMills);
            //生成预签名链接
            System.out.println("Generating pre-signed URL.");
            GeneratePresignedUrlRequest generatePresignedUrlRequest =
                    new GeneratePresignedUrlRequest(Bucket, key)
                            .withMethod(HttpMethod.GET)
                            .withExpiration(expiration);
            URL url =
                    s3Client.generatePresignedUrl(generatePresignedUrlRequest);
            System.out.println("The pre-signed URL is ：" + url.toString());

            return new ZosDownloadLinkRet().setUrl(url.toString()).setTimeout(timeout);

        } catch (Exception e) {
            System.out.print("=====request fail=====\n");
            System.out.print(e.getMessage());
            throw new CustomException(e.getMessage());
        }

    }

    @Override
    public OssObject putObject(File file, String albumId, String userId,String folderName) {
        AmazonS3 s3Client = null;

        boolean tenantOpen = PropertiesUtil.get("angryantt.tenant.open",Boolean.class,false);
        String tenantCode = DynamicDataSourceContextHolder.getDataSourceType();


        String savePath = PathUtil.genPath1();
        if(StringUtils.isNotBlank(albumId)){
            savePath = albumId + "/" + savePath;
        }

        if(StringUtils.isNotBlank(userId)){
            savePath = userId + "/" + savePath;
        }

        // 如果是租户模式加上租户前缀
        if (tenantOpen){
            savePath = tenantCode + "/" + savePath;
        }

        if(StringUtils.isNotBlank(folderName)){
            savePath = folderName + "/" + savePath;
        }

        String suffix = FileUtil.getSuffix(file.getName());
        String key = AlbumUtil.genAlbumCode()+ "." + suffix;
        key = savePath+ "/" + key;
        try {

            String accessKey = ossSettingService.getZosKey();
            String secret = ossSettingService.getZosSecret();
            String endPoint = ossSettingService.getZosEndPointLocal();
            String Bucket = ossSettingService.getZosBucket();
            Integer timeout = ossSettingService.getZosTimeOut();
            AWSCredentials credentials = new BasicAWSCredentials(accessKey,
                    secret);
            ClientConfiguration awsClientConfig = new ClientConfiguration();
            awsClientConfig.setSignerOverride("AWSS3V4SignerType");
            awsClientConfig.setProtocol(Protocol.HTTP);
            s3Client = AmazonS3ClientBuilder.standard()
                    .withCredentials(new
                            AWSStaticCredentialsProvider(credentials))
                    .withClientConfiguration(awsClientConfig)
                    .withEndpointConfiguration(new
                            AwsClientBuilder.EndpointConfiguration(endPoint, ""))
                    .disableChunkedEncoding()
                    .enablePathStyleAccess()
                    .build();
            Date expiration = new Date();
            long expTimeMills = expiration.getTime();
            expTimeMills += 1000 * 60 * timeout;
            expiration.setTime(expTimeMills);
            //生成预签名链接



            PutObjectResult result =
                    s3Client.putObject(Bucket,key,file);

            OssObject ossObject = new OssObject();
            ossObject.setFileType(suffix);
            ossObject.setId(key);
            ossObject.setCreateBy(userId);
            ossObject.setOpenFill(false);
            ossObject.setUserId(userId);
            ossObject.setCreateTime(new Date());
            ossObject.setUpdateTime(new Date());
            ossObject.setLogo(key);
            ossObject.setFileUrl(key);
            ossObject.setFileSize(file.length());
            ossObject.setFileName(FileUtil.getFileName(file.getName()));

            ossObject.setAlbumId(albumId);
            ossObject.setStoreType("ty_oss");
            ossObjectMapper.insert(ossObject);

            return ossObject;

        } catch (Exception e) {
            System.out.print("=====request fail=====\n");
            System.out.print(e.getMessage());
            throw new CustomException(e.getMessage());
        }
    }

    public static void main(String[] args) {
        AmazonS3 s3Client = null;
        try {

            String accessKey = "5BTGSOR3X3Y8FQI4CCN6";
            String secret = "hRCuA2JfvjzKlDaGHMd9rEP53QuB0AdKihnWVr9O";
            String endPoint = "https://jiangsu-10.zos.ctyun.cn";
            String Bucket = "mmba";
            AWSCredentials credentials = new BasicAWSCredentials(accessKey,
                    secret);
            ClientConfiguration awsClientConfig = new ClientConfiguration();
            awsClientConfig.setSignerOverride("AWSS3V4SignerType");
            awsClientConfig.setProtocol(Protocol.HTTP);
            s3Client = AmazonS3ClientBuilder.standard()
                    .withCredentials(new
                            AWSStaticCredentialsProvider(credentials))
                    .withClientConfiguration(awsClientConfig)
                    .withEndpointConfiguration(new
                            AwsClientBuilder.EndpointConfiguration(endPoint, ""))
                    .disableChunkedEncoding()
                    .enablePathStyleAccess()
                    .build();
            System.out.print("=====connect success=====\n");
            Date expiration = new Date();
            long expTimeMills = expiration.getTime();
            expTimeMills += 1000 * 60 * 60;
            expiration.setTime(expTimeMills);
            //生成预签名链接
            System.out.println("Generating pre-signed URL.");
            GeneratePresignedUrlRequest generatePresignedUrlRequest =
//                    new GeneratePresignedUrlRequest(Bucket, "bt_db_backup/database/mysql/angryant_crm/angryant_crm_2024-04-23_11-16-48_mysql_data.sql.gz")
                    new GeneratePresignedUrlRequest(Bucket, "mmba/caixinyuan_13913178408_20240417-170847.mp3")
//                    new GeneratePresignedUrlRequest(Bucket, "angryant_crm_2024-04-23_11-16-48_mysqldata.sql.gz")
//                    new GeneratePresignedUrlRequest(Bucket, "angryant_crm_2024-04-23_11-16-48_mysql_data.sql.gz")
                            .withMethod(HttpMethod.GET)
                            .withExpiration(expiration);
            URL url =
                    s3Client.generatePresignedUrl(generatePresignedUrlRequest);
            System.out.println("The pre-signed URL is ：" + url.toString());

        } catch (Exception e) {
            System.out.print("=====request fail=====\n");
            System.out.print(e.getMessage());
            throw new CustomException(e.getMessage());
        }
    }
}
