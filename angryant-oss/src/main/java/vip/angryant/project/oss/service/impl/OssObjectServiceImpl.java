package vip.angryant.project.oss.service.impl;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Maps;
import it.sauronsoftware.jave.Encoder;
import it.sauronsoftware.jave.EncoderException;
import it.sauronsoftware.jave.MultimediaInfo;
import org.apache.commons.io.FilenameUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import vip.angryant.common.exception.CustomException;
import vip.angryant.common.exception.file.InvalidExtensionException;
import vip.angryant.common.utils.DateUtils;
import vip.angryant.common.utils.IdUtils;
import vip.angryant.common.utils.SecurityUtils;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.common.utils.file.FileUploadUtils;
import vip.angryant.framework.config.AngryAntConfig;
import vip.angryant.framework.web.entity.AjaxResult;
import vip.angryant.project.oss.entity.OssObject;
import vip.angryant.project.oss.mapper.OssObjectMapper;
import vip.angryant.project.oss.service.IOssObjectService;
import vip.angryant.project.oss.service.IOssObjectTagService;
import vip.angryant.project.oss.service.IOssSettingService;
import vip.angryant.project.oss.util.FileUtil;
import vip.angryant.project.oss.util.ImgUrlPrefixUtil;
import vip.angryant.project.oss.util.PathUtil;

import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.URLEncoder;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Date;
import java.util.Map;
import java.util.regex.Matcher;

/**
 * 存储的对象Service业务层处理
 *
 * @author xhq
 * @date 2020-09-08
 */
@Service
public class OssObjectServiceImpl extends ServiceImpl<OssObjectMapper, OssObject> implements IOssObjectService {

    @Autowired
    private IOssObjectTagService ossObjectTagService;

    @Autowired
    private IOssSettingService ossSettingService;



    /**
     * 统一上传附件
     * <br/>author: lgx
     * <br/>date: 2021-04-03
     *
     * @param albumId 相册id add by xhq
     * @param file    文件流
     * @param remark  备注
     * @return vip.angryant.project.oss.entity.OssObject
     */
    @Override
    public OssObject doUploadFile(String userId, String albumId, MultipartFile file, String remark) throws IOException, InvalidExtensionException {
        //获取文件后缀名
        String fileType = FileUploadUtils.getExtension(file);
        //获取文件名称
        String fileName = file.getOriginalFilename();
        long fileSize = file.getSize();//

        String newFileName = FileUploadUtils.extractFilename(file);
        File thisFile = FileUploadUtils.uploadFile(FileUploadUtils.getDefaultBaseDir(), file, newFileName);
        String pathFileName = FileUploadUtils.getPathFileName(FileUploadUtils.getDefaultBaseDir(), newFileName);

        OssObject ossObject = new OssObject();
        ossObject.setOpenFill(false);
        ossObject.setId(IdUtils.fastSimpleUUID());
        ossObject.setCreateTime(new Date());
        ossObject.setCreateBy(userId);
        ossObject.setUpdateBy(SecurityUtils.getUserId());
        ossObject.setUpdateTime(new Date());
        ossObject.setFileSize(Long.valueOf(fileSize));
        ossObject.setFileName(fileName.split("\\.")[0]);
        ossObject.setFileUrl(pathFileName);
        ossObject.setLogo(pathFileName);
        ossObject.setFileType(fileType);
        ossObject.setStoreType("local");
        //ossObject.setUserId(userId);
        //特殊写法水务局的，不要提交
        ossObject.setUserId(SecurityUtils.getLoginUser().getUser().getNickName());
        ossObject.setRemark(remark);
        ossObject.setPhysicsPath(thisFile.getPath());
        ossObject.setAlbumId(albumId);
        int r = baseMapper.insert(ossObject);
        if (r > 0) {
            return ossObject;
        }
        return null;
    }

    /**
     * 分片上传单文件数据(只支持上传到本地服务器，不支持oss)
     * <br/>author: lgx
     * <br/>date: 2021-06-12
     *
     * @param servletRequest
     * @return vip.angryant.framework.web.entity.AjaxResult
     */
    @Override
    public AjaxResult doUploadDigFile(HttpServletRequest servletRequest) {
        Map<String, String> resultMap = Maps.newHashMap();
        MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) servletRequest;

        // 获得文件分片数据
        MultipartFile multipartFile = multipartRequest.getFile("file");
        if (multipartFile == null) {
            return AjaxResult.error("无上传文件");
        }
        //当前片数
        String index = multipartRequest.getParameter("chunkNumber");
        //文件名（名称+后缀名）
        String filename = multipartRequest.getParameter("filename");
        //拿到后缀名
        String extension = FilenameUtils.getExtension(filename);
        //总片数
        String totalChunks = multipartRequest.getParameter("totalChunks");
        //去掉前缀的文件名
        String o_name = StringUtils.replace(filename, "." + extension, "");
        //片区文件名字（唯一标识+总数+当前片数）
        String chunksFileName = o_name + "_" + extension + "_" + totalChunks + "_" + index + ".tmp";
        //片区文件夹（用文件名做目录可能会出现同名，目前不考虑）
        String chunksDir = DateUtils.datePath() + "/" + o_name + "_tmp";
        System.out.println(">>>>chunksDir>>>" + chunksDir);
        try {
            File parentFileDir = new File(FileUploadUtils.getDefaultBaseDir() + "/" + chunksDir);
            if (!parentFileDir.exists()) {
                parentFileDir.mkdirs();
            }
            // 临时文件
            File tempPartFile = new File(parentFileDir, chunksFileName);
            multipartFile.transferTo(tempPartFile);

        } catch (IOException e) {
            e.printStackTrace();
            throw new CustomException("切片上传错误");
        }

        resultMap.put("chunkNumber", index);
        resultMap.put("filename", filename);
        resultMap.put("oName", o_name);
        resultMap.put("totalChunks", totalChunks);
        resultMap.put("chunksDir", chunksDir);
        resultMap.put("extension", extension);
        return AjaxResult.success("切片上传成功", resultMap);
    }

    @Override
    public AjaxResult mergeFile(HttpServletRequest request) {
        Map<String, Object> resultMap = Maps.newHashMap();

        String chunksDir = request.getParameter("chunksDir");
        String fileName = request.getParameter("fileName");
        String totalChunks = request.getParameter("totalChunks");
        String extension = request.getParameter("extension");
        String fileSize = request.getParameter("fileSize");
        String remark = request.getParameter("remark");

        if (StringUtils.isBlank(chunksDir)) {
            return AjaxResult.error("数据错误:chunksDir为空");
        }
        if (StringUtils.isBlank(fileName)) {
            return AjaxResult.error("数据错误:fileName为空");
        }
        if (StringUtils.isBlank(chunksDir)) {
            return AjaxResult.error("数据错误:chunksDir为空");
        }
        if (StringUtils.isBlank(totalChunks)) {
            return AjaxResult.error("数据错误:totalChunks为空");
        }
        if (StringUtils.equals(remark, "undefined")) {
            remark = "";
        }
        //去掉前缀的文件名
        String o_name = StringUtils.replace(fileName, "." + extension, "");

        //拼接获取文件分片目录
        String chunksDir_all = FileUploadUtils.getDefaultBaseDir() + "/" + chunksDir;
        int totalChunks_int = Convert.toInt(totalChunks);

        //存储片区文件
        File[] file_all_chunk = new File[totalChunks_int];
        for (int i = 0; i < totalChunks_int; i++) {
            int j = i + 1;
            String chunksFileName = o_name + "_" + extension + "_" + totalChunks + "_" + j + ".tmp";
            file_all_chunk[i] = new File(chunksDir_all + "/" + chunksFileName);
            // 不存在或不是文件
            if (!file_all_chunk[i].exists() || !file_all_chunk[i].isFile()) {
                log.error("数据错误:合并文件失败, 错误片区在>>" + chunksFileName);
                throw new CustomException("数据错误:合并文件失败");
            }
        }

        //定义合并后的文件
        String newFileName = DateUtils.datePath()
                + "/" + IdUtil.objectId() + "." + extension;
        String finalFileName = FileUploadUtils.getDefaultBaseDir() + "/" + newFileName;
        System.out.println(">>>>>>>>" + finalFileName);
        File resultFile = new File(finalFileName);

        try {
            // RandomAccessFile可随机访问文件 即支持任意位置读写 操作时零内存
            FileChannel fileChannel = new RandomAccessFile(resultFile, "rw").getChannel();

            for (int i = 0; i < totalChunks_int; i++) {
                FileChannel blk = new FileInputStream(file_all_chunk[i]).getChannel();
                fileChannel.transferFrom(blk, fileChannel.size(), blk.size());
                blk.close();
            }
            fileChannel.close();

            // 删除临时文件
            for (int i = 0; i < totalChunks_int; i++) {
                file_all_chunk[i].delete();
            }
            // 删除临时文件夹
            File tempFile = new File(chunksDir_all);
            tempFile.delete();

            String pathFileName = FileUploadUtils.getPathFileName(FileUploadUtils.getDefaultBaseDir(), newFileName);

            OssObject ossObject = new OssObject();
            ossObject.setOpenFill(false);
            ossObject.setId(IdUtils.fastSimpleUUID());
            ossObject.setCreateTime(new Date());
            ossObject.setCreateBy(SecurityUtils.getUserId());
            ossObject.setUpdateBy(SecurityUtils.getUserId());
            ossObject.setUpdateTime(new Date());

            ossObject.setFileSize(Convert.toLong(fileSize, 0L));
            ossObject.setFileName(o_name);
            ossObject.setFileUrl(pathFileName);
            ossObject.setLogo(pathFileName);
            ossObject.setFileType(extension);
            ossObject.setStoreType("local");
            //ossObject.setUserId(userId);
            //特殊写法水务局的，不要提交
            ossObject.setUserId(SecurityUtils.getLoginUser().getUser().getNickName());
            ossObject.setRemark(remark);
            ossObject.setPhysicsPath(null);
            ossObject.setAlbumId(remark);
            int r = baseMapper.insert(ossObject);

            resultMap.put("id", ossObject.getId());
        } catch (FileNotFoundException e) {
            e.printStackTrace();
            throw new CustomException("数据错误");
        } catch (IOException e) {
            e.printStackTrace();
            throw new CustomException("数据错误");
        }
        return AjaxResult.success("上传成功", resultMap);
    }

    @Override
    public OssObject uploadToAlbum(String userId, String albumId, MultipartFile file) throws IOException, EncoderException {
        String fileName = file.getOriginalFilename();
        String strs[] = fileName.split("\\.");
        String fileType = strs[strs.length - 1];
        // 上传文件路径
        String basePath = AngryAntConfig.getUploadPath();


        String filePath = PathUtil.genUuidNameWitchYmd(fileType);
        String str = basePath.substring(basePath.length() - 1);

        if (!("/".equalsIgnoreCase(str) || "\\".equalsIgnoreCase(str))) {
            basePath = basePath + File.separator;
        }

        String savePath = userId + File.separator + albumId + File.separator + filePath;


        String fileFullPath = basePath + savePath;
        File desc = new File(fileFullPath);

        if (!desc.getParentFile().exists()) {
            desc.getParentFile().mkdirs();
        }
        if (!desc.exists()) {
            desc.createNewFile();
        }
        file.transferTo(desc);


        OssObject oo = new OssObject();
        oo.setPhysicsPath(fileFullPath);
        oo.setId(IdUtils.fastSimpleUUID());
        oo.setOpenFill(false);
        oo.setCreateBy(userId);
        oo.setCreateTime(new Date());
        oo.setUpdateTime(new Date());
        oo.setAlbumId(albumId);
        oo.setFileName(strs[0]);
        oo.setFileSize(file.getSize());
        oo.setFileType(fileType);
        oo.setUserId(userId);
        String ft = FileUtil.getFileType(fileType);
        if (ft.equalsIgnoreCase(FileUtil.IMAGE)) {
            File img = new File(fileFullPath);
            if (img.exists()) {
                BufferedImage image = ImageIO.read(img);
                if (image != null) {//如果image=null 表示上传的不是图片格式
                    oo.setImgHeight(image.getHeight());
                    oo.setImgWidth(image.getWidth());
                }
            }

        } else if (ft.equalsIgnoreCase(FileUtil.VIDEO)) {
            Encoder encoder = new Encoder();
            File mediaFile = new File(fileFullPath);
            try{
                MultimediaInfo m = encoder.getInfo(mediaFile);

                long ls = m.getDuration() / 1000; //ls是获取到的秒数
                oo.setMediaLen(ls);
            }catch (Exception e){
                e.printStackTrace();
            }

        }

        String fullUrl = ossSettingService.getBaseUrl() + ImgUrlPrefixUtil.FILEURLPREFIX + savePath.replaceAll(Matcher.quoteReplacement(File.separator), "/");

        oo.setFileUrl(fullUrl);

        oo.setLogo(fullUrl);
        oo.setUserId(userId);
        this.baseMapper.insert(oo);
        return oo;
    }


    @Override
    public OssObject uploadToAlbum(String userId, String albumId, File file) throws IOException, EncoderException {
        String fileName = file.getName();
        String strs[] = fileName.split("\\.");
        String fileType = strs[strs.length - 1];
        // 上传文件路径
        String basePath = AngryAntConfig.getUploadPath();


        String filePath = PathUtil.genUuidNameWitchYmd(fileType);
        String str = basePath.substring(basePath.length() - 1);

        if (!("/".equalsIgnoreCase(str) || "\\".equalsIgnoreCase(str))) {
            basePath = basePath + File.separator;
        }

        String savePath = userId + File.separator + albumId + File.separator + filePath;


        String fileFullPath = basePath + savePath;
        File desc = new File(fileFullPath);

        if (!desc.getParentFile().exists()) {
            desc.getParentFile().mkdirs();
        }
        if (!desc.exists()) {
            desc.createNewFile();
        }
        Path sourcePath = file.toPath();
        Path targetPath = desc.toPath();
        Files.move(sourcePath, targetPath, StandardCopyOption.REPLACE_EXISTING);


        OssObject oo = new OssObject();
        oo.setPhysicsPath(fileFullPath);
        oo.setId(IdUtils.fastSimpleUUID());
        oo.setOpenFill(false);
        oo.setCreateBy(userId);
        oo.setCreateTime(new Date());
        oo.setUpdateTime(new Date());
        oo.setAlbumId(albumId);
        oo.setFileName(strs[0]);
        oo.setFileSize(file.length());
        oo.setFileType(fileType);
        oo.setUserId(userId);
        String ft = FileUtil.getFileType(fileType);
        if (ft.equalsIgnoreCase(FileUtil.IMAGE)) {
            File img = new File(fileFullPath);
            if (img.exists()) {
                BufferedImage image = ImageIO.read(img);
                if (image != null) {//如果image=null 表示上传的不是图片格式
                    oo.setImgHeight(image.getHeight());
                    oo.setImgWidth(image.getWidth());
                }
            }

        } else if (ft.equalsIgnoreCase(FileUtil.VIDEO)) {
            Encoder encoder = new Encoder();
            File mediaFile = new File(fileFullPath);
            try{
                MultimediaInfo m = encoder.getInfo(mediaFile);

                long ls = m.getDuration() / 1000; //ls是获取到的秒数
                oo.setMediaLen(ls);
            }catch (Exception e){
                e.printStackTrace();
            }

        }

        String fullUrl = ossSettingService.getBaseUrl() + ImgUrlPrefixUtil.FILEURLPREFIX + savePath.replaceAll(Matcher.quoteReplacement(File.separator), "/");

        oo.setFileUrl(fullUrl);

        oo.setLogo(fullUrl);
        oo.setUserId(userId);
        this.baseMapper.insert(oo);
        return oo;
    }

    @Override
    public OssObject uploadToAlbum(String userId, String albumId, InputStream inputStream,String fileName) throws IOException, EncoderException {
        String strs[] = fileName.split("\\.");
        String fileType = strs[strs.length - 1];
        // 上传文件路径
        String basePath = AngryAntConfig.getUploadPath();


        String filePath = PathUtil.genUuidNameWitchYmd(fileType);
        String str = basePath.substring(basePath.length() - 1);

        if (!("/".equalsIgnoreCase(str) || "\\".equalsIgnoreCase(str))) {
            basePath = basePath + File.separator;
        }

        String savePath = userId + File.separator + albumId + File.separator + filePath;


        String fileFullPath = basePath + savePath;
        File desc = new File(fileFullPath);

        if (!desc.getParentFile().exists()) {
            desc.getParentFile().mkdirs();
        }
        if (!desc.exists()) {
            desc.createNewFile();
        }
        try {
            OutputStream os = new FileOutputStream(desc);
            int bytesRead = 0;
            byte[] buffer = new byte[8192];
            while ((bytesRead = inputStream.read(buffer, 0, 8192)) != -1) {
                os.write(buffer, 0, bytesRead);
            }
            os.close();
            inputStream.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        OssObject oo = new OssObject();
        oo.setPhysicsPath(fileFullPath);
        oo.setId(IdUtils.fastSimpleUUID());
        oo.setOpenFill(false);
        oo.setCreateBy(userId);
        oo.setCreateTime(new Date());
        oo.setUpdateTime(new Date());
        oo.setAlbumId(albumId);
        oo.setFileName(strs[0]);
        oo.setFileSize(desc.length());
        oo.setFileType(fileType);
        oo.setUserId(userId);
        String ft = FileUtil.getFileType(fileType);
        if (ft.equalsIgnoreCase(FileUtil.IMAGE)) {
            File img = new File(fileFullPath);
            if (img.exists()) {
                BufferedImage image = ImageIO.read(img);
                if (image != null) {//如果image=null 表示上传的不是图片格式
                    oo.setImgHeight(image.getHeight());
                    oo.setImgWidth(image.getWidth());
                }
            }

        } else if (ft.equalsIgnoreCase(FileUtil.VIDEO)) {
            Encoder encoder = new Encoder();
            File mediaFile = new File(fileFullPath);
            try{
                MultimediaInfo m = encoder.getInfo(mediaFile);

                long ls = m.getDuration() / 1000; //ls是获取到的秒数
                oo.setMediaLen(ls);
            }catch (Exception e){
                e.printStackTrace();
            }

        }

        String fullUrl = ossSettingService.getBaseUrl() + ImgUrlPrefixUtil.FILEURLPREFIX + savePath.replaceAll(Matcher.quoteReplacement(File.separator), "/");

        oo.setFileUrl(fullUrl);

        oo.setLogo(fullUrl);
        oo.setUserId(userId);
        this.baseMapper.insert(oo);
        return oo;
    }

    @Override
    public OssObject getByFileUrl(String path) {
        LambdaQueryWrapper<OssObject> ew = new LambdaQueryWrapper<>();
        ew.eq(OssObject::getFileUrl,path);
        return baseMapper.selectOne(ew);
    }

    /**
     * 下载文件
     * <br/>author: lgx
     * <br/>date: 2021-04-04
     *
     * @param ossObject
     * @param response
     * @return void
     */
    @Override
    public void downloadFile(OssObject ossObject, HttpServletResponse response) {

        try {
            // 指想要下载的文件的路径
            File file = new File(ossObject.getPhysicsPath());
            // 获取文件名
            String filename = ossObject.getFileName();
            // 获取文件后缀名
            String ext = ossObject.getFileType();

            // 将文件写入输入流
            FileInputStream fileInputStream = new FileInputStream(file);
            InputStream fis = new BufferedInputStream(fileInputStream);
            byte[] buffer = new byte[fis.available()];
            fis.read(buffer);
            fis.close();

            // 清空response
            response.reset();
            // 设置response的Header
            response.setCharacterEncoding("UTF-8");
            //Content-Disposition的作用：告知浏览器以何种方式显示响应返回的文件，用浏览器打开还是以附件的形式下载到本地保存
            //attachment表示以附件方式下载   inline表示在线打开   "Content-Disposition: inline; filename=文件名.mp3"
            // filename表示文件的默认名称，因为网络传输只支持URL编码的相关支付，因此需要将文件名URL编码后进行传输,前端收到后需要反编码才能获取到真正的名称
            response.addHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(filename, "UTF-8"));
            // 告知浏览器文件的大小
            response.addHeader("Content-Length", "" + file.length());
            OutputStream outputStream = new BufferedOutputStream(response.getOutputStream());
            response.setContentType("application/octet-stream");
            outputStream.write(buffer);
            outputStream.flush();
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
}
