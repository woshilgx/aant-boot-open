package vip.angryant.project.system.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import vip.angryant.framework.web.entity.AjaxResult;
import vip.angryant.project.system.entity.SysClientSetting;
import vip.angryant.project.system.service.ISysClientSettingService;

/**
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年08月31日 22:30:00
 */

@RestController
@RequestMapping("/system/client/setting")
public class SysClientSettingController {

    @Autowired
    private ISysClientSettingService sysClientSettingService;

    @GetMapping("/get")
    public AjaxResult list(String key) {
        return AjaxResult.success(sysClientSettingService.getById(key));
    }

    @PostMapping("/save")
    public AjaxResult save(@RequestBody SysClientSetting sysClientSetting) {
        boolean ret = sysClientSettingService.updateById(sysClientSetting);
        if (ret == false) {
            sysClientSettingService.save(sysClientSetting);
        }

        return AjaxResult.success("ok");
    }
}
