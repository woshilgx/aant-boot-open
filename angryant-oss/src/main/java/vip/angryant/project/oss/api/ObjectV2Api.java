package vip.angryant.project.oss.api;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import vip.angryant.common.utils.SecurityUtils;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.framework.web.controller.BaseController;
import vip.angryant.framework.web.entity.AjaxResult;
import vip.angryant.framework.web.page.TableDataInfo;
import vip.angryant.framework.web.page.TableSupport;

import vip.angryant.project.oss.entity.OssObject;
import vip.angryant.project.oss.mapper.OssObjectMapper;
import vip.angryant.project.oss.service.IOssAlbumService;
import vip.angryant.project.oss.service.IOssDefaultOssObjectService;
import vip.angryant.project.oss.service.IOssObjectService;
import vip.angryant.project.oss.service.IOssSettingService;
import vip.angryant.project.oss.util.ObjType;
import vip.angryant.project.oss.vo.ObjectVo;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/oss/ObjectV2Api")
public class ObjectV2Api extends BaseController {


    @Autowired
    private OssObjectMapper ossObjectMapper;

    @Autowired
    private IOssDefaultOssObjectService ossDefaultOssObjectService;

    @Autowired
    private IOssSettingService ossSettingService;

    @GetMapping("/page")
    public TableDataInfo list( @RequestParam Map<String,String>param) {

        String type = param.get("type");
        String tag = param.get("tag");

        //查询条件 自己设置
        QueryWrapper<OssObject> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("o.user_id", SecurityUtils.getLoginUser().getCustomerId());
        if (StringUtils.isNotBlank(type)) {
            String[] ts = ObjType.OBJ_TYPE.get(type);
            if (ts != null) {
                queryWrapper.in("file_type", ts);
            }
        }

        if (StringUtils.isNotBlank(tag)) {
            queryWrapper.eq("t.tag_name", tag);
        }

        Page<OssObject> page = new Page<>();
        TableSupport.initRequestPage(OssObject.class, page);
        IPage<ObjectVo> pages = ossObjectMapper.page(page, queryWrapper);
        return getDataTable(pages);
    }

    /**
     * 上传到超级管理员默认相册
     */
    @RequestMapping("/upload/default-album")
    public AjaxResult uploadToDefaultAlbum(@RequestHeader(value = "storeType",required = false) String storeType,@RequestParam("file") MultipartFile file) throws Exception {
        try {
            String fileName = file.getOriginalFilename();
            String strs[] = fileName.split("\\.");
            String fileType = strs[strs.length - 1];

            String accept = ossSettingService.getAccept();
            if (StringUtils.isNotBlank(accept)) {
                accept = accept.toLowerCase();
                List<String> as = Arrays.asList(accept.split(","));
                if (as.indexOf(fileType.toLowerCase()) < 0) {
                    String msg = ossSettingService.getAcceptErrMsg();
                    return AjaxResult.error(msg);
                }
            }

            OssObject oo = ossDefaultOssObjectService.uploadFileToDefaultAlbmn(file,SecurityUtils.getLoginUser().getCustomerId(),storeType);
            AjaxResult ajax = AjaxResult.success();
            ajax.put("data", oo);
            return ajax;
        } catch (Exception e) {
            e.printStackTrace();
            return AjaxResult.error(e.getMessage());
        }
    }
}
