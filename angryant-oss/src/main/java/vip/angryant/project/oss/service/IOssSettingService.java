package vip.angryant.project.oss.service;

import vip.angryant.project.system.entity.SysSetting;

import java.util.List;

/**
 * oss设置Service接口
 *
 * @author xhq
 * @date 2020-09-11
 */
public interface IOssSettingService {

    List<SysSetting> getSetting();

    int save(List<SysSetting> list);

    String getBaseUrl();

    String getQiniuZone();

    String getQiniuAk();

    String getQiniuSk();

    String getQiniuBucket();

    String getQiniuHost();

    String getStoreType();

    String getAliyunAccessKeySecret();

    String getAliyunAccessKeyId();

    String getAliyunEndpoint();

    String getAliyunBucketName();

    String getAliyunBucketUrl();

    String getAccept();

    String getAcceptErrMsg();

    Long getAcceptFileSize();

    String getAliossRoleArn();

    Long getAliyunTokenDuration();

    String getAliossCelue();

    String getAliossRegion();

    String getZosKey();

    String getZosSecret();

    String getZosEndPoint();
    String getZosEndPointLocal();

    String getZosBucket();

    Integer getZosTimeOut();

    Integer getAliossUrlTimeout();

    String getCosSecretId();

    String getCosSecretKey();

    String getCosBucketName();

    String getCosRegion();

    String getAliossRoleName();
}
