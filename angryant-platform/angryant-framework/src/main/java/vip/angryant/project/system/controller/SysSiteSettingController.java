package vip.angryant.project.system.controller;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import vip.angryant.common.annotation.AnonymousAccess;
import vip.angryant.common.utils.PropertiesUtil;
import vip.angryant.framework.datasource.DynamicDataSourceContextHolder;
import vip.angryant.framework.web.entity.AjaxResult;
import vip.angryant.project.system.entity.SysSetting;
import vip.angryant.project.system.service.ISysSiteSettingService;

import java.util.List;

@RestController
@RequestMapping("/sysSite/setting")
@Slf4j
public class SysSiteSettingController {

    @Autowired
    private ISysSiteSettingService settingService;

    @GetMapping
    public AjaxResult getSetting(){
        return AjaxResult.success(settingService.getSetting());
    }

    @PostMapping("save")
    public AjaxResult save(@RequestBody List<SysSetting> datalist){
        int count = settingService.save(datalist);
        AjaxResult ret = AjaxResult.success("ok");
        ret.put("data", count);
        return ret;
    }


    @GetMapping("sysSetting")
    @AnonymousAccess(tenantCode = "master")
    public AjaxResult sysSetting(){

        // 是否是租户模式
        Boolean tenantModel = PropertiesUtil.get("angryant.tenant.open", Boolean.class,false);

        String sysName = settingService.getSysName();

        log.debug("获取当前网站名称：{}",sysName);

        JSONObject data = new JSONObject();
        data.put("sysName",sysName);
        data.put("sysIcon",settingService.getSysIcon());
        data.put("sysLoginBanner",settingService.getSysLoginBanner());
        data.put("tenantModel",tenantModel);
        log.info("获取配置：数据源={}", DynamicDataSourceContextHolder.getDataSourceType());
        return AjaxResult.success(data);
    }
}
