package vip.angryant.project.system.service;

import vip.angryant.project.system.entity.SysSetting;

import java.util.List;

public interface ISysSiteSettingService {
    List<SysSetting> getSetting();

    int save(List<SysSetting> list) ;
    String getSysName();

    String getSysIcon();

    String getSysLoginBanner();

    String getApiSecret();

    String getRegistSmsType();

    String getRegistSmsTem();
}
