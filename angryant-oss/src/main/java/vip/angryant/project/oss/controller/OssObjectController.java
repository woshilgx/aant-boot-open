package vip.angryant.project.oss.controller;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.Base64Utils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import vip.angryant.common.utils.Base64ToMultipartFile;
import vip.angryant.common.utils.SecurityUtils;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.framework.aspectj.lang.annotation.Log;
import vip.angryant.framework.aspectj.lang.enums.BusinessType;
import vip.angryant.framework.config.ServerConfig;
import vip.angryant.framework.mybatisplus.util.QueryUtil;
import vip.angryant.framework.redis.RedisCache;
import vip.angryant.framework.web.controller.BaseController;
import vip.angryant.framework.web.entity.AjaxResult;
import vip.angryant.framework.web.page.TableDataInfo;
import vip.angryant.framework.web.page.TableSupport;
import vip.angryant.project.oss.entity.OssAlbum;
import vip.angryant.project.oss.entity.OssObject;
import vip.angryant.project.oss.query.OssObjectQuery;
import vip.angryant.project.oss.service.*;
import vip.angryant.project.oss.util.FileUtil;
import vip.angryant.project.oss.util.StoreTypeUtil;
import vip.angryant.project.oss.vo.ZosDownloadLinkRet;

import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URL;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 存储的对象Controller
 *
 * @author xhq
 * @date 2020-09-08
 */
@RestController
@RequestMapping("/oss/object")
public class OssObjectController extends BaseController {
    @Autowired
    private IOssObjectService ossObjectService;

    @Autowired
    private IOssAlbumService albumService;


    @Autowired
    private IQiniuService qiniuService;


    @Autowired
    private IOssDefaultOssObjectService ossDefaultOssObjectService;

    @Autowired
    private IOssSettingService ossSettingService;

    @Autowired
    private ICosService cosService;

    @Autowired
    private IZosService zosService;

    @Autowired
    private RedisCache redisCache;

    public static void main(String[] args) {
        System.out.println(JSON.toJSONString(new OssObjectController().getBase64("https://www.wenbang.top/oss/file//a6a924b18a92407e95fdb06b8ce69e2c/2022/2/e57lbo24wlc.jpg")));

    }

    @PostMapping("saveData")
    public AjaxResult saveData(@RequestBody OssObject ossObject){
        ossObject.setUserId(SecurityUtils.getUserId());
        this.ossObjectService.save(ossObject);
        return AjaxResult.success();
    }

    /**
     * 查询存储的对象列表
     */
    @GetMapping("/list")
    public TableDataInfo list(OssObjectQuery ossObject) {
        if (StringUtils.isBlank(ossObject.getUserId()) || (StringUtils.isNotBlank(ossObject.getUserId()) && !("1".equalsIgnoreCase(ossObject.getUserId())))) {
            ossObject.setUserId(SecurityUtils.getUserId());
        }
        //查询条件 自己设置
        return searchObj(ossObject);
    }

    @PostMapping("/list")
    public TableDataInfo listPost(@RequestBody OssObjectQuery ossObject) {
        //查询条件 自己设置
        return searchObj(ossObject);
    }

    private TableDataInfo searchObj(@RequestBody OssObjectQuery ossObject) {
        QueryWrapper<OssObject> queryWrapper = QueryUtil.buildWrapper(ossObject);
        queryWrapper.lambda().orderByDesc(OssObject::getCreateTime);
        Page<OssObject> page = TableSupport.initRequestPage(ossObject);
        IPage<OssObject> pages = ossObjectService.page(page, queryWrapper);
        return getDataTable(pages);
    }

    /**
     * 获取存储的对象详细信息
     */
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id) {
        return AjaxResult.success(ossObjectService.getById(id));
    }

    /**
     * 修改存储的对象
     */
    @Log(title = "存储的对象", businessType = BusinessType.UPDATE)
    @RequestMapping(method = {RequestMethod.POST, RequestMethod.PUT},value = {"","edit"})
    public AjaxResult edit(@RequestBody OssObject ossObject) {
        ossObject.setUserId(SecurityUtils.getLoginUser().getUser().getUserId());
        return toAjax(ossObjectService.updateById(ossObject));
    }

    /**
     * 删除存储的对象
     */
    @Log(title = "存储的对象", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids) {
        return toAjax(ossObjectService.removeByIds(Arrays.asList(ids)));
    }

    /**
     * 上传到指定相册
     *
     * @param file
     * @param albumId 相册id
     * @return vip.angryant.framework.web.entity.AjaxResult
     * @author hqingx@qq.com
     * @date 2021-05-18 23:04
     **/
    @PostMapping("/upload/{albumId}")
    public AjaxResult uploadFile(@RequestParam("file") MultipartFile file, @PathVariable("albumId") String albumId) throws Exception {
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
            String userId = SecurityUtils.getLoginUser().getUser().getUserId();
            OssObject oo = ossDefaultOssObjectService.uploadFile(file, albumId, userId);
            AjaxResult ajax = AjaxResult.success();
            ajax.put("data", oo);
            return ajax;
        } catch (Exception e) {
            e.printStackTrace();
            return AjaxResult.error(e.getMessage());
        }
    }

    /**
     * 上传到默认相册
     *
     * @param file
     * @return vip.angryant.framework.web.entity.AjaxResult
     * @author hqingx@qq.com
     * @date 2021-05-18 23:04
     **/
    @PostMapping("/upload/default-album")
    public AjaxResult uploadToDefaultAlbum(@RequestParam("file") MultipartFile file) throws Exception {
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

            String userId = SecurityUtils.getLoginUser().getUser().getUserId();
            OssObject oo = ossDefaultOssObjectService.uploadFileToDefaultAlbmn(file, userId);
            AjaxResult ajax = AjaxResult.success();
            ajax.put("data", oo);
            return ajax;
        } catch (Exception e) {
            e.printStackTrace();
            return AjaxResult.error(e.getMessage());
        }
    }

    /**
     * 上传一些系统国内部使用文件 不能被url访问的
     *
     * @param file
     * @return vip.angryant.framework.web.entity.AjaxResult
     * @author hqingx@qq.com
     * @date 2022-05-24 15:09
     **/
    @PostMapping("/uploadToSecret")
    public AjaxResult uploadToSecret(@RequestParam("file") MultipartFile file) throws Exception {
        try {
            AjaxResult ajax = AjaxResult.success();
            String path = ossDefaultOssObjectService.uploadFileToSecret(file);
            ajax.put("data", path);
            return ajax;
        } catch (Exception e) {
            e.printStackTrace();
            return AjaxResult.error(e.getMessage());
        }
    }

    /**
     * 通用上传附件
     * <br/>author: lgx
     * <br/>date: 2021-04-03
     *
     * @param storeType local 本地,ali_oss 阿里云存储,tx_oss 腾讯存储,qiniu 七牛
     * @param file      文件流
     * @param remark    文件备注
     * @param albumId   相册id add by xhq
     * @return vip.angryant.framework.web.entity.AjaxResult
     * 返回 OssObject 有对象，可以拿Id也可以拿url地址，由业务自己解决
     */
    @ApiOperation("上传文件")
    @Log(title = "上传文件", businessType = BusinessType.INSERT)
    @PostMapping("doUploadFile")
    public AjaxResult doUploadFile(@RequestParam(defaultValue = "local") String storeType, @RequestParam(defaultValue = "") String remark, @RequestParam(value = "albumId", required = false) String albumId, @RequestParam("file") MultipartFile file) {
        String userId = SecurityUtils.getLoginUser().getUser().getUserId();
        if (StringUtils.equals(remark, "undefined")) {
            remark = null;
        }
        //走本地存储
        OssObject ossObject = null;
        if (StringUtils.equals(storeType, "local")) {
            try {
                if (StringUtils.isBlank(albumId)) {
                    OssAlbum album = albumService.getDefaultAlbum(userId);
                    albumId = album.getId();
                }
                ossObject = ossObjectService.doUploadFile(userId, albumId, file, remark);
            } catch (Exception e) {
                e.printStackTrace();
                return AjaxResult.error(e.getMessage());
            }

        } else if (StringUtils.equals(storeType, "ali_oss")) {
            //走阿里云存储
        } else if (StringUtils.equals(storeType, "tx_oss")) {
            //走腾讯存储
        } else if (StringUtils.equals(storeType, "qiniu")) {

            //存储七牛
            ossObject = qiniuService.upload(userId, albumId, file);
        }

        AjaxResult ajax;
        if (!StringUtils.isBlank(ossObject.getId())) {
            ajax = AjaxResult.success("上传成功", ossObject);
        } else {
            ajax = AjaxResult.success("未知错误", ossObject);
        }
        return ajax;
    }

    /**
     * 分片上传大文件(只支持本地上传)
     * <br/>author: lgx
     * <br/>date: 2021-06-12
     *
     * @param servletRequest 请求服务器
     * @return vip.angryant.framework.web.entity.AjaxResult
     */
    @ApiOperation("上传大文件")
    @PostMapping("doUploadDigFile")
    public AjaxResult doUploadDigFile(HttpServletRequest servletRequest) {
        return ossObjectService.doUploadDigFile(servletRequest);
    }

    /**
     * 合并文件
     * <br/>author: lgx
     * <br/>date: 2021-06-12
     *
     * @param servletRequest
     * @return vip.angryant.framework.web.entity.AjaxResult
     */
    @ApiOperation("大文件合并")
    @PostMapping("/mergeFile")
    public AjaxResult mergeFile(HttpServletRequest servletRequest) throws IOException {
        return ossObjectService.mergeFile(servletRequest);
    }

    /**
     * 方法描述
     * <br/>author: lgx
     * <br/>date: 2021-04-04
     *
     * @param fileUrl  文件url地址 （唯一地址）
     * @param response
     * @return void
     */
    @RequestMapping("/downloadFile")
    public void downloadFile(String fileUrl, HttpServletResponse response) {
        if (StringUtils.isBlank(fileUrl)) {
            new Exception("文件地址不允许为空");
            return;
        }
        QueryWrapper<OssObject> queryWrapper = new QueryWrapper();
        queryWrapper.eq("file_url", fileUrl);

        List<OssObject> list = ossObjectService.list(queryWrapper);
        if (list == null || list.size() == 0) {
            new Exception("文件地址找不到对应记录");
            return;
        }
        if (list.size() > 1) {
            new Exception("文件地址找不到多条记录");
            return;
        }

        ossObjectService.downloadFile(list.get(0), response);

    }


    @GetMapping("getUrl")
    public AjaxResult getUrl(String path) {

        AjaxResult ajaxResult = AjaxResult.success();

        if (path.startsWith("https://")) {
            ZosDownloadLinkRet ret = new ZosDownloadLinkRet();
            ret.setUrl(path);
            ajaxResult.put("data", ret);
            return ajaxResult;
        }

        if (redisCache.hasKey(path)) {
            ZosDownloadLinkRet ret = redisCache.getCacheObject(path);
            return AjaxResult.success(ret);
        }

        ZosDownloadLinkRet ret = null;

        OssObject ossObject = ossObjectService.getByFileUrl(path);
        if (ossObject.getStoreType().equals(StoreTypeUtil.TX_OSS)) {
            ret = cosService.generateObjectDownloadLink(path);
            ajaxResult.put("data", ret.getUrl());
            return ajaxResult;
        } else if (ossObject.getStoreType().equals(StoreTypeUtil.TY_OSS)) {
            ret = zosService.generateObjectDownloadLink(path);
            AjaxResult result = AjaxResult.success();
            result.put("data", ret);
        }



        // 缓存到结果 减少接口请求次数，和前端的流量（浏览器同样的链接会自动缓存到本地）
        redisCache.setCacheObject(path, ret, ret.getTimeout(), TimeUnit.MINUTES);
        return AjaxResult.success();
    }


    /**
     * 上传base64图片
     *
     * @param baseAndName
     * @return vip.angryant.framework.web.entity.AjaxResult
     * @author hqingx@qq.com
     * @date 2022-04-20 8:48
     **/
    @PostMapping("/uploadBase64File")
    public AjaxResult uploadBase64File(String albumId, @RequestBody Map<String, String> baseAndName) throws Exception {
        try {

            OssObject ossObject = ossDefaultOssObjectService.uploadFile(Base64ToMultipartFile.base64ToMultipart(baseAndName.get("base64")), albumId, SecurityUtils.getUserId());
            return AjaxResult.success(ossObject);
        } catch (Exception e) {
            return AjaxResult.error(e.getMessage());
        }
    }

    /**
     * 文件的前缀
     *
     * @return
     */
    @GetMapping("path/base")
    public AjaxResult getBaseFilePath() {
        return AjaxResult.success("成功", ServerConfig.getUrl() + "/profile/upload/");
    }

    /**
     * 获取网络文件的base64
     *
     * @param path
     * @return vip.angryant.framework.web.entity.AjaxResult
     * @author hqingx@qq.com
     * @date 2022-04-20 8:48
     **/
    @GetMapping("getBase64")
    public AjaxResult getBase64(String path) {
        BufferedImage image = null;
        try {
            URL url = new URL(path);
            image = ImageIO.read(url);


            //将图片转换陈字符串给前端
            ByteArrayOutputStream stream = new ByteArrayOutputStream();
            ImageIO.write(image, FileUtil.getSuffix(path), stream);
            String base64 = Base64Utils.encodeToString(stream.toByteArray());
            return AjaxResult.success(base64);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return AjaxResult.success("");
    }


}
