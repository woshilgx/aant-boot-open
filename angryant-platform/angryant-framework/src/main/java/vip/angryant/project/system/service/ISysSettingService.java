package vip.angryant.project.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import vip.angryant.project.system.entity.SysSetting;

import java.util.List;

/**
 * 系统设置Service接口
 *
 * @author xhq
 * @date 2020-10-02
 */
public interface ISysSettingService extends IService<SysSetting> {

    int save(List<SysSetting> list);


    List<SysSetting> getList(String settiongType,List<SysSetting> defaultSetting);

    Object getByKey(String settiongType,String key);

    SysSetting findByKey(String key, List<SysSetting> list);


}
