package vip.angryant.project.oss.util;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import vip.angryant.project.oss.service.IOssSettingService;

@Component
public class AliOssClientUtil {

    @Autowired
    private IOssSettingService ossSettingService;

    private OSS ossClient;

    public OSS getClient(){
        if(ossClient == null){
            String endpoint = ossSettingService.getAliyunEndpoint();
            String accessKeyId = ossSettingService.getAliyunAccessKeyId();
            String accessKeySecret = ossSettingService.getAliyunAccessKeySecret();

            this.ossClient = new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);
        }

        return this.ossClient;

    }
}
