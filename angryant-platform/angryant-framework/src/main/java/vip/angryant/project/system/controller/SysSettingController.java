package vip.angryant.project.system.controller;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import vip.angryant.common.annotation.AnonymousAccess;
import vip.angryant.common.utils.PropertiesUtil;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.framework.web.entity.AjaxResult;
import vip.angryant.project.system.entity.SysSetting;
import vip.angryant.project.system.service.ISysSettingService;

@RestController
@RequestMapping("/system/setting")
public class SysSettingController {

    @Autowired
    private ISysSettingService sysSettingService;

    @GetMapping("getByTypeAndKey")
    public AjaxResult getByTypeAndKey(String type,String key){
        LambdaQueryWrapper<SysSetting> ew = new LambdaQueryWrapper<>();
        ew.eq(SysSetting::getSettingType,type);
        ew.eq(SysSetting::getSettingKey,key);
        return AjaxResult.success(sysSettingService.getOne(ew));
    }

    @PostMapping("saveSetting")
    public AjaxResult saveSetting(@RequestBody SysSetting setting){
        if(StringUtils.isNotBlank(setting.getId())){
            sysSettingService.updateById(setting);
        }else{
            sysSettingService.save(setting);

        }
        AjaxResult ret = AjaxResult.success();
        ret.put("data",setting.getId());
        return ret;
    }


    @AnonymousAccess(tenant = false)
    @GetMapping("tenantOpen")
    public AjaxResult getTenantOpen(){
        AjaxResult ret = AjaxResult.success();
        ret.put("data", PropertiesUtil.get("angryant.tenant.open",Boolean.class,false));
        return ret;
    }

}
