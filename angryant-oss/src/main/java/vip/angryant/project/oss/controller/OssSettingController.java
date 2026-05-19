package vip.angryant.project.oss.controller;

import cn.hutool.json.JSONObject;
import org.aspectj.weaver.loadtime.Aj;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.annotation.AccessType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import vip.angryant.common.annotation.AnonymousAccess;
import vip.angryant.common.utils.PropertiesUtil;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.framework.web.controller.BaseController;
import vip.angryant.framework.web.entity.AjaxResult;
import vip.angryant.project.oss.service.IOssSettingService;
import vip.angryant.project.oss.util.FileUtil;
import vip.angryant.project.system.entity.SysSetting;

import java.util.List;

/**
 * oss设置Controller
 *
 * @author xhq
 * @date 2020-09-11
 */
@RestController
@RequestMapping("/oss/setting")
public class OssSettingController extends BaseController {

    @Autowired
    private IOssSettingService ossSettingService;

    /**
     * 查询微信客服配置列表
     */
    @PreAuthorize("@ss.hasPermi('oss:setting:get')")
    @GetMapping()
    public AjaxResult get() {
        //查询条件 自己设置
        List<SysSetting> list = ossSettingService.getSetting();
        AjaxResult ret = AjaxResult.success("ok");
        ret.put("data", list);
        return ret;

    }

    @PreAuthorize("@ss.hasPermi('oss:setting:edit')")
    @PostMapping("save")
    public AjaxResult save(@RequestBody List<SysSetting> datalist) {
        int count = ossSettingService.save(datalist);
        AjaxResult ret = AjaxResult.success("ok");
        ret.put("data", count);
        return ret;
    }

    @GetMapping("getAcceptFileType")
//    @AnonymousAccess(tenantCode = "master")
    public AjaxResult getAcceptFileType() {
        AjaxResult result = AjaxResult.success("ok");
        result.put("data", ossSettingService.getAccept());
        return result;
    }

    @GetMapping("getAcceptFileSize")
//    @AnonymousAccess(tenantCode = "master")
    public AjaxResult getAcceptFileSize() {
        AjaxResult result = AjaxResult.success("ok");

        String fileSize = PropertiesUtil.get("spring.servlet.multipart.max-file-size", String.class, "");
        Long fileSize2 = ossSettingService.getAcceptFileSize();

        Long fileSize1 = 0l;

        fileSize = fileSize.toLowerCase();
        if(fileSize.lastIndexOf("mb") >=0){
            fileSize = fileSize.replace("mb","");
            fileSize1 = Long.valueOf(fileSize);
        }else if(fileSize.lastIndexOf("gb") >=0){
            fileSize = fileSize.replace("gb","");
            fileSize1 = Long.valueOf(fileSize) * 1024;
        }

        if(fileSize2 == null || fileSize2 == 0)
        {
            result.put("data",fileSize1);
        }else{
            // 返回小的那一个
            Long min = Math.min(fileSize2,fileSize1);
            result.put("data",min);
        }

        return result;
    }

    public static void main(String[] args) {
        System.out.println("23mb".indexOf("mb"));
    }

    @GetMapping("getAcceptMessage")
//    @AnonymousAccess(tenantCode = "master")
    public AjaxResult getAcceptMessage() {
        AjaxResult ret = AjaxResult.success("ok");
        String msg = ossSettingService.getAcceptErrMsg();
        if (StringUtils.isBlank(msg)){
            ret.put("data","不允许上传");
            return ret;
        }

        ret.put("data",msg);
        return ret;
    }


}
