package vip.angryant.project.oss.controller;

import com.alibaba.fastjson.JSONObject;
import com.aliyun.oss.ClientException;
import com.aliyuncs.DefaultAcsClient;
import com.aliyuncs.auth.sts.AssumeRoleRequest;
import com.aliyuncs.auth.sts.AssumeRoleResponse;
import com.aliyuncs.exceptions.ServerException;
import com.aliyuncs.http.MethodType;
import com.aliyuncs.http.ProtocolType;
import com.aliyuncs.profile.DefaultProfile;
import com.aliyuncs.profile.IClientProfile;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vip.angryant.framework.web.entity.AjaxResult;
import vip.angryant.project.oss.service.IOssSettingService;

import java.lang.reflect.Array;
import java.util.Arrays;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/oss/aliossApptoken")
public class OssaliApptokenController {

    // 目前只有"cn-hangzhou"这个region可用, 不要使用填写其他region的值
    public static final String REGION_CN_HANGZHOU = "cn-hangzhou";
    public static final String STS_API_VERSION = "2015-04-01";

    @Autowired
    private IOssSettingService ossSettingService;


    /**
     * 阿里云 后台设置ram和策略等操作
     * https://blog.csdn.net/qq_37140721/article/details/129255719
     * @return
     */
    @GetMapping("getToken")
    public AjaxResult getToken() {

        String accessKeyId =  ossSettingService.getAliyunAccessKeyId();
        String accessKeySecret =  ossSettingService.getAliyunAccessKeySecret();
        String buckName =  ossSettingService.getAliyunBucketName();
        String roleArn =  ossSettingService.getAliossRoleArn();
        String policy =  ossSettingService.getAliossCelue();
        String roleName =  ossSettingService.getAliossRoleName();
        String region =  ossSettingService.getAliossRegion();
        String enpoint =  ossSettingService.getAliyunEndpoint();
        Long tokenDuration =  ossSettingService.getAliyunTokenDuration();

        String strs[] = region.split("-");
        String regionId = strs[1] + "-" + strs[2];


        AssumeRoleResponse response = this.assumeRole(accessKeyId,accessKeySecret,roleArn,regionId,roleName,policy,ProtocolType.HTTPS,tokenDuration);
        String key = response.getCredentials().getAccessKeyId();
        String secret = response.getCredentials().getAccessKeySecret();
        String token = response.getCredentials().getSecurityToken();
        String expiration = response.getCredentials().getExpiration();

        JSONObject data  = new JSONObject();
        data.put("key",key);
        data.put("secret",secret);
        data.put("token",token);
        data.put("expiration",expiration);
        data.put("buckName",buckName);
        data.put("region",region);
        return AjaxResult.success(data);
    }

    protected AssumeRoleResponse assumeRole(String accessKeyId, String accessKeySecret, String roleArn,String regionId,
                                            String roleSessionName, String policy, ProtocolType protocolType, long durationSeconds) throws ClientException {
        try {
            // 创建一个 Aliyun Acs Client, 用于发起 OpenAPI 请求
//            DefaultProfile.addEndpoint(regionId, "Sts", endpoint);
            IClientProfile profile = DefaultProfile.getProfile(regionId, accessKeyId, accessKeySecret);

            DefaultAcsClient client = new DefaultAcsClient(profile);

            // 创建一个 AssumeRoleRequest 并设置请求参数
            final AssumeRoleRequest request = new AssumeRoleRequest();
            request.setVersion(STS_API_VERSION);
            request.setMethod(MethodType.POST);
            request.setProtocol(protocolType);

            request.setRoleArn(roleArn);
            request.setRoleSessionName(roleSessionName);
            request.setPolicy(policy);
            request.setDurationSeconds(durationSeconds);

            // 发起请求，并得到response
            final AssumeRoleResponse response = client.getAcsResponse(request);

            return response;
        } catch (ClientException e) {
            throw e;
        } catch (ServerException e) {
            throw new RuntimeException(e);
        } catch (com.aliyuncs.exceptions.ClientException e) {
            throw new RuntimeException(e);
        }
    }
}
