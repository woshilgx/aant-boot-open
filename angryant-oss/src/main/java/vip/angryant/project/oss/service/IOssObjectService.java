package vip.angryant.project.oss.service;

import com.baomidou.mybatisplus.extension.service.IService;
import it.sauronsoftware.jave.EncoderException;
import org.springframework.web.multipart.MultipartFile;
import vip.angryant.common.exception.file.InvalidExtensionException;
import vip.angryant.framework.web.entity.AjaxResult;
import vip.angryant.project.oss.entity.OssObject;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;

/**
 * 存储的对象Service接口
 *
 * @author xhq
 * @date 2020-09-08
 */
public interface IOssObjectService extends IService<OssObject> {

    /**
     * 统一上传附件
     * <br/>author: lgx
     * <br/>date: 2021-04-03
     *
     * @param file    文件流
     * @param albumId 相册id add by xhq
     * @param remark  备注
     * @return vip.angryant.project.oss.entity.OssObject
     */
    OssObject doUploadFile(String userId, String albumId, MultipartFile file, String remark) throws IOException, InvalidExtensionException;

    /**
     * 分片上传单文件数据(只支持上传到本地服务器，不支持oss)
     * <br/>author: lgx
     * <br/>date: 2021-06-12
     *
     * @param servletRequest
     * @return vip.angryant.framework.web.entity.AjaxResult
     */
    AjaxResult doUploadDigFile(HttpServletRequest servletRequest);

    /**
     * 合并文件
     * <br/>author: lgx
     * <br/>date: 2021-06-12
     *
     * @param servletRequest
     * @return vip.angryant.framework.web.entity.AjaxResult
     */
    AjaxResult mergeFile(HttpServletRequest servletRequest);

    /**
     * 下载文件
     * <p>
     * <br/>date: 2021-04-04
     *
     * @param ossObject
     * @param response  <br/>author: lgx
     * @return void
     */
    void downloadFile(OssObject ossObject, HttpServletResponse response);

    OssObject uploadToAlbum(String userId, String albumId, MultipartFile file) throws IOException, EncoderException;
    OssObject uploadToAlbum(String userId, String albumId, File file) throws IOException, EncoderException;
    OssObject uploadToAlbum(String userId, String albumId, InputStream inputStream,String fileName) throws IOException, EncoderException;

    OssObject getByFileUrl(String path);
}
