package vip.angryant.project.system.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import vip.angryant.common.utils.SmsTypeUtil;
import vip.angryant.framework.tenant.InitData;
import vip.angryant.project.system.entity.SysSetting;
import vip.angryant.project.system.service.ISysSettingService;
import vip.angryant.project.system.service.ISysSiteSettingService;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class SysSiteSettingServiceImpl implements ISysSiteSettingService {

    public static final String SETTING_TYPE = "syssite_setting";
    public static final List<SysSetting> DEFAULT_VALS;




    static {

        List<Map<String, Object>> crmSmsType = new ArrayList<>();
        Map<String, Object> juhe = new LinkedHashMap<>();
        juhe.put("key", SmsTypeUtil.juhe);
        juhe.put("label", "聚合云短信");
        crmSmsType.add(juhe);

        Map<String, Object> ct = new LinkedHashMap<>();
        ct.put("key", SmsTypeUtil.ct);
        ct.put("label", "天翼云短信");
        crmSmsType.add(ct);

        Map<String, Object> ali = new LinkedHashMap<>();
        ali.put("key",SmsTypeUtil.ali);
        ali.put("label", "阿里云短信");
        crmSmsType.add(ali);


        DEFAULT_VALS = new ArrayList<>();
        DEFAULT_VALS.add(new SysSetting("基础设置", "系统名称", SETTING_TYPE, "sys_name", "", SysSetting.INPUT));
        DEFAULT_VALS.add(new SysSetting("基础设置", "LOGO", SETTING_TYPE, "sys_logo", "", SysSetting.FILE));
        DEFAULT_VALS.add(new SysSetting("基础设置", "登录页banner", SETTING_TYPE, "sys_banner", "", SysSetting.FILE));
        DEFAULT_VALS.add(new SysSetting("基础设置", "api密钥", SETTING_TYPE, "sys_api_secret", "", SysSetting.INPUT));

        DEFAULT_VALS.add(new SysSetting("基础设置", "注册短信", SETTING_TYPE, "sys_regist_type", "", SysSetting.SELECT).setOptions(crmSmsType));
        DEFAULT_VALS.add(new SysSetting("基础设置", "注册短信模板", SETTING_TYPE, "sys_regist_tem", "", SysSetting.SELECT).setOptions(crmSmsType));
    }

    @Autowired
    private ISysSettingService sysSettingService;

    @InitData
    public void init() {
        this.getSetting();
    }

    @Override
    public List<SysSetting> getSetting() {
        return sysSettingService.getList(SETTING_TYPE, DEFAULT_VALS);
    }

    @Override
    public int save(List<SysSetting> list) {
        return this.sysSettingService.save(list);
    }


    @Override
    public String getSysName() {
        String str = (String)sysSettingService.getByKey(SETTING_TYPE, "sys_name");
        return str;
    }

    @Override
    public String getSysIcon() {
        String str = (String)sysSettingService.getByKey(SETTING_TYPE, "sys_logo");
        return str;
    }

    @Override
    public String getSysLoginBanner() {
        String str = (String)sysSettingService.getByKey(SETTING_TYPE, "sys_banner");
        return str;
    }

    @Override
    public String getApiSecret() {
        String str = (String)sysSettingService.getByKey(SETTING_TYPE, "sys_api_secret");
        return str;
    }

    @Override
    public String getRegistSmsType() {
        String str = (String)sysSettingService.getByKey(SETTING_TYPE, "sys_regist_type");
        return str;
    }

    @Override
    public String getRegistSmsTem() {
        String str = (String)sysSettingService.getByKey(SETTING_TYPE, "sys_regist_tem");
        return str;
    }
}
