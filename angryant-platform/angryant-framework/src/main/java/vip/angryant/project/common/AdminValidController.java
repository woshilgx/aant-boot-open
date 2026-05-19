package vip.angryant.project.common;


import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vip.angryant.common.utils.PropertiesUtil;
import vip.angryant.framework.web.entity.AjaxResult;

@RestController
@RequestMapping("/common/adminValidCode")
public class AdminValidController {

    @GetMapping("getConfig")
    public AjaxResult getConfig(){
        Boolean config =  PropertiesUtil.get("angryant.valid-supper",Boolean.class,false);
        AjaxResult ret = AjaxResult.success();
        ret.put("data",config);
        return ret;
    }

}
