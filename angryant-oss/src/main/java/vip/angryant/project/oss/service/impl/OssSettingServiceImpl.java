package vip.angryant.project.oss.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.framework.config.ServerConfig;
import vip.angryant.project.oss.service.IOssSettingService;
import vip.angryant.project.system.entity.SysSetting;
import vip.angryant.project.system.service.ISysSettingService;

import java.util.ArrayList;
import java.util.List;

/**
 * oss设置Service业务层处理
 *
 * @author xhq
 * @date 2020-09-11
 */
@Service
public class OssSettingServiceImpl implements IOssSettingService {

    public static final String SETTING_TYPE = "oss_setting";
    public static final List<SysSetting> DEFAULT_VALS;

    static {
        DEFAULT_VALS = new ArrayList<>();
        DEFAULT_VALS.add(new SysSetting("基础设置","位置", SETTING_TYPE, "store_type", "local", SysSetting.SELECT,"本地|local,阿里云|ali_oss,腾讯云|tx_oss,七牛云|qiniu,天翼云|ty_oss"));
        DEFAULT_VALS.add(new SysSetting("基础设置","允许格式", SETTING_TYPE, "accept", "jpg,png,gif", SysSetting.INPUT));
        DEFAULT_VALS.add(new SysSetting("基础设置","文件大小(单位MB)", SETTING_TYPE, "accept_file_size", "2", SysSetting.INPUT_NUMBER));
        DEFAULT_VALS.add(new SysSetting("基础设置","格式错误提示", SETTING_TYPE, "accept_err_msg", "该文件不允许上传", SysSetting.INPUT));
        DEFAULT_VALS.add(new SysSetting("本地图片前缀","本地图片前缀", SETTING_TYPE, "base_url", "", SysSetting.INPUT));
        DEFAULT_VALS.add(new SysSetting("七牛云设置","AK", SETTING_TYPE, "QINIU_AK", "", SysSetting.INPUT));
        DEFAULT_VALS.add(new SysSetting("七牛云设置","SK", SETTING_TYPE, "QINIU_SK", "", SysSetting.INPUT));
        DEFAULT_VALS.add(new SysSetting("七牛云设置","空间名称", SETTING_TYPE, "QINIU_bucket", "", SysSetting.INPUT));
        DEFAULT_VALS.add(new SysSetting("七牛云设置","zone", SETTING_TYPE, "QINIU_zone", "", SysSetting.SELECT,"华东|华东,华北|华北,华南|华南,北美|北美,东南亚|东南亚,华东-浙江2|华东-浙江2"));
        DEFAULT_VALS.add(new SysSetting("七牛云设置","host", SETTING_TYPE, "QINIU_host", "", SysSetting.INPUT));
        DEFAULT_VALS.add(new SysSetting("七牛云设置","访问控制", SETTING_TYPE, "QINIU_type", "", SysSetting.SELECT,"公开|公开,私有|私有"));

        DEFAULT_VALS.add(new SysSetting("阿里云OSS","region", SETTING_TYPE, "ALIYUN_region", "", SysSetting.INPUT).setDesc("oss-cn-chengdu"));
//        DEFAULT_VALS.add(new SysSetting("阿里云OSS","endpoint", SETTING_TYPE, "ALIYUN_endpoint", "", SysSetting.INPUT));
        DEFAULT_VALS.add(new SysSetting("阿里云OSS","bucket", SETTING_TYPE, "ALIYUN_bucket", "", SysSetting.INPUT).setDesc("进入网页<a href='https://oss.console.aliyun.com/bucket' target='_blank'>https://oss.console.aliyun.com/bucket</a>,然后选择bucker，然后编辑跨域设置，其中'暴露Headers添加2项，ETag、x-oss-request-id'"));
        DEFAULT_VALS.add(new SysSetting("阿里云OSS","AccessKey ID", SETTING_TYPE, "ALIYUN_AccessKey_ID", "", SysSetting.INPUT).setDesc("进入网页<a href='https://ram.console.aliyun.com/users' target='_blank'>https://ram.console.aliyun.com/users</a>,然后选择用户，创建accesskey"));
        DEFAULT_VALS.add(new SysSetting("阿里云OSS","AccessKey Secret", SETTING_TYPE, "ALIYUN_accessKeySecret", "", SysSetting.INPUT));
        DEFAULT_VALS.add(new SysSetting("阿里云OSS","roleName", SETTING_TYPE, "ali_oss_role_name", "", SysSetting.INPUT).setDesc("进入网页 <a href='https://ram.console.aliyun.com/roles' target='_blank'>https://ram.console.aliyun.com/roles</a>，然后选择一个角色复制name"));
        DEFAULT_VALS.add(new SysSetting("阿里云OSS","roleArn", SETTING_TYPE, "roleArn", "tm-vedio@1519687161278259.onaliyun.com", SysSetting.INPUT).setDesc("进入网页 <a href='https://ram.console.aliyun.com/roles' target='_blank'>https://ram.console.aliyun.com/roles</a>，然后选择一个角色复制ARN"));
        DEFAULT_VALS.add(new SysSetting("阿里云OSS","token过期时间秒数", SETTING_TYPE, "AliyunTokenDuration", "900", SysSetting.INPUT_NUMBER));
//        DEFAULT_VALS.add(new SysSetting("阿里云OSS","Bucket 域名", SETTING_TYPE, "ALIYUN_bucket_url", "", SysSetting.INPUT));
        DEFAULT_VALS.add(new SysSetting("阿里云OSS","权限策略", SETTING_TYPE, "ali_oss_celue", "", SysSetting.TEXT_AREA).setDesc("进入网页<a href='https://ram.console.aliyun.com/policies' target='_blank'>https://ram.console.aliyun.com/policies</a>,然后选择'管理对象存储服务（OSS）权限'的策略，复制到这里"));
        DEFAULT_VALS.add(new SysSetting("阿里云OSS","链接有效时常（分钟）", SETTING_TYPE, "ali_oss_url_timeout", "30", SysSetting.INPUT_NUMBER));


        DEFAULT_VALS.add(new SysSetting("天翼云ZOS","AccessKey", SETTING_TYPE, "zos_AccessKeyld", "", SysSetting.INPUT));
        DEFAULT_VALS.add(new SysSetting("天翼云ZOS","AccessKeySecret", SETTING_TYPE, "zos_AccessKeySecret", "", SysSetting.INPUT));
        DEFAULT_VALS.add(new SysSetting("天翼云ZOS","Bucket", SETTING_TYPE, "zos_Bucket", "", SysSetting.INPUT));
        DEFAULT_VALS.add(new SysSetting("天翼云ZOS","EndPoint", SETTING_TYPE, "zos_EndPoint", "", SysSetting.INPUT));
        DEFAULT_VALS.add(new SysSetting("天翼云ZOS","EndPoint(内网)", SETTING_TYPE, "zos_EndPoint_local", "", SysSetting.INPUT));
        DEFAULT_VALS.add(new SysSetting("天翼云ZOS","链接有效时常（分钟）", SETTING_TYPE, "zos_timeout", "30", SysSetting.INPUT_NUMBER));



        DEFAULT_VALS.add(new SysSetting("腾讯云COS","secretId", SETTING_TYPE, "cos_secretId", "", SysSetting.INPUT));
        DEFAULT_VALS.add(new SysSetting("腾讯云COS","secretKey", SETTING_TYPE, "cos_secretKey", "", SysSetting.INPUT));
        DEFAULT_VALS.add(new SysSetting("腾讯云COS","REGION", SETTING_TYPE, "cos_REGION", "", SysSetting.INPUT));
        DEFAULT_VALS.add(new SysSetting("腾讯云COS","BucketName", SETTING_TYPE, "cos_BucketName", "30", SysSetting.INPUT));
        DEFAULT_VALS.add(new SysSetting("腾讯云COS","链接有效时常（分钟）", SETTING_TYPE, "cos_timeout", "30", SysSetting.INPUT_NUMBER));







    }

    @Autowired
    private ISysSettingService sysSettingService;

    @Override
    public List<SysSetting> getSetting() {
        return sysSettingService.getList(SETTING_TYPE, DEFAULT_VALS);
    }

    @Override
    public int save(List<SysSetting> list) {
        return this.sysSettingService.save(list);
    }

    @Override
    public String getBaseUrl() {
        String baseUrl = (String) sysSettingService.getByKey(SETTING_TYPE,"base_url");
        if(StringUtils.isBlank(baseUrl)){
            return ServerConfig.getUrl();
        }
        return (String) sysSettingService.getByKey(SETTING_TYPE,"base_url");
    }

    @Override
    public String getQiniuZone() {
        return (String) sysSettingService.getByKey(SETTING_TYPE,"QINIU_zone");
    }

    @Override
    public String getQiniuAk() {
        return (String) sysSettingService.getByKey(SETTING_TYPE,"QINIU_AK");
    }

    @Override
    public String getQiniuSk() {
        return (String) sysSettingService.getByKey(SETTING_TYPE,"QINIU_SK");
    }

    @Override
    public String getQiniuBucket() {
        return (String) sysSettingService.getByKey(SETTING_TYPE,"QINIU_bucket");
    }

    @Override
    public String getQiniuHost() {
        return (String) sysSettingService.getByKey(SETTING_TYPE,"QINIU_host");
    }

    @Override
    public String getStoreType() {
        return (String) sysSettingService.getByKey(SETTING_TYPE,"store_type");
    }

    @Override
    public String getAliyunAccessKeySecret() {
        return (String) sysSettingService.getByKey(SETTING_TYPE,"ALIYUN_accessKeySecret");
    }

    @Override
    public String getAliyunAccessKeyId() {
        return (String) sysSettingService.getByKey(SETTING_TYPE,"ALIYUN_AccessKey_ID");
    }

    @Override
    public String getAliyunEndpoint() {
        return this.getAliossRegion()+ ".aliyuncs.com";
    }

    @Override
    public String getAliyunBucketName() {
        return (String) sysSettingService.getByKey(SETTING_TYPE,"ALIYUN_bucket");
    }

    public static void main(String[] args) {
        String str = "123.12223";
        System.out.println(str.substring(0,str.indexOf(".")));
    }

    @Override
    public String getAliyunBucketUrl() {
        return "https://" + getAliyunBucketName() + "." + getAliyunEndpoint() ;
    }

    @Override
    public String getAccept() {
        String str = (String) sysSettingService.getByKey(SETTING_TYPE,"accept");

        if(StringUtils.isBlank(str)){
            return "png,jpg,gif,jpeg";
        }
        return  str;
    }

    @Override
    public String getAcceptErrMsg() {
        return (String) sysSettingService.getByKey(SETTING_TYPE,"accept_err_msg");
    }

    @Override
    public Long getAcceptFileSize() {
        String str = (String) sysSettingService.getByKey(SETTING_TYPE,"accept_file_size");
        if (StringUtils.isBlank(str)){
            return 2l;
        }
        return Long.valueOf(str);
    }

    @Override
    public String getAliossRoleArn() {
        String str = (String) sysSettingService.getByKey(SETTING_TYPE,"roleArn");
        return str;
    }

    @Override
    public Long getAliyunTokenDuration() {
        String str = (String) sysSettingService.getByKey(SETTING_TYPE,"AliyunTokenDuration");
        if (StringUtils.isBlank(str)){
            str = "0";
        }
        return Long.valueOf(str);
    }

    @Override
    public String getAliossCelue() {
        String str = (String) sysSettingService.getByKey(SETTING_TYPE,"ali_oss_celue");
        return str;
    }

    @Override
    public String getAliossRegion() {
        String str = (String) sysSettingService.getByKey(SETTING_TYPE,"ALIYUN_region");
        return str;
    }

    @Override
    public String getZosKey() {
        String str = (String) sysSettingService.getByKey(SETTING_TYPE,"zos_AccessKeyld");
        return str;
    }

    @Override
    public String getZosSecret() {
        String str = (String) sysSettingService.getByKey(SETTING_TYPE,"zos_AccessKeySecret");
        return str;
    }

    @Override
    public String getZosEndPoint() {

        String str = (String) sysSettingService.getByKey(SETTING_TYPE,"zos_EndPoint");
        return str;
    }

    @Override
    public String getZosEndPointLocal() {
        String str = (String) sysSettingService.getByKey(SETTING_TYPE,"zos_EndPoint_local");
        return str;
    }

    @Override
    public String getZosBucket() {
        String str = (String) sysSettingService.getByKey(SETTING_TYPE,"zos_Bucket");
        return str;
    }



    @Override
    public Integer getZosTimeOut() {
        String str = (String) sysSettingService.getByKey(SETTING_TYPE,"zos_timeout");

        if (StringUtils.isBlank(str)){
            return 30;
        }
        return Integer.valueOf(str);

    }

    @Override
    public Integer getAliossUrlTimeout() {
        String str = (String) sysSettingService.getByKey(SETTING_TYPE,"ali_oss_url_timeout");

        if (StringUtils.isBlank(str)){
            return 30;
        }
        return Integer.valueOf(str);
    }

    @Override
    public String getCosSecretId() {
        String str = (String) sysSettingService.getByKey(SETTING_TYPE,"cos_secretId");
        return str;
    }

    @Override
    public String getCosSecretKey() {
        String str = (String) sysSettingService.getByKey(SETTING_TYPE,"cos_secretKey");
        return str;
    }

    @Override
    public String getCosBucketName() {
        String str = (String) sysSettingService.getByKey(SETTING_TYPE,"cos_BucketName");
        return str;
    }

    @Override
    public String getCosRegion() {
        String str = (String) sysSettingService.getByKey(SETTING_TYPE,"cos_REGION");
        return str;
    }

    @Override
    public String getAliossRoleName() {
        String str = (String) sysSettingService.getByKey(SETTING_TYPE,"ali_oss_role_name");
        return str;
    }
}
