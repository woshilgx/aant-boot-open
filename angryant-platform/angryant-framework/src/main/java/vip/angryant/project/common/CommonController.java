package vip.angryant.project.common;

import cn.hutool.core.date.DateUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import vip.angryant.common.constant.Constants;
import vip.angryant.common.exception.file.InvalidExtensionException;
import vip.angryant.common.utils.Base64ToMultipartFile;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.common.utils.file.FileUploadUtils;
import vip.angryant.common.utils.file.FileUtils;
import vip.angryant.common.utils.file.MimeTypeUtils;
import vip.angryant.framework.aspectj.lang.annotation.Log;
import vip.angryant.framework.aspectj.lang.enums.BusinessType;
import vip.angryant.framework.config.AngryAntConfig;
import vip.angryant.framework.config.ServerConfig;
import vip.angryant.framework.web.entity.AjaxResult;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;

/**
 * 通用请求处理
 *
 * @author lgx
 * @date 2020-04-30
 */
@RestController
public class CommonController {
    private static final Logger log = LoggerFactory.getLogger(CommonController.class);

    @Autowired
    private ServerConfig serverConfig;

    /**
     * 处理静态资源访问 - 新增方法
     * 支持访问 /profile/** 路径下的文件
     */
    @GetMapping("/profile/**")
    public ResponseEntity<Resource> getProfileFile(HttpServletRequest request) {
        try {
            // 获取请求的URI，去掉"/profile"前缀
            String requestUri = request.getRequestURI();
            String filePath = requestUri.substring(requestUri.indexOf("/profile/") + "/profile/".length());

            // 构建完整的文件路径
            String fullPath = AngryAntConfig.getProfile() + File.separator + filePath.replace("/", File.separator);
            File file = new File(fullPath);

            // 安全检查：防止路径遍历攻击
            if (filePath.contains("..") || filePath.contains("%2e%2e") || filePath.contains("%2E%2E")) {
                log.warn("检测到路径遍历攻击: {}", filePath);
                return ResponseEntity.status(403).build();
            }

            // 检查文件是否存在
            if (!file.exists() || !file.isFile()) {
                log.warn("文件不存在: {}", fullPath);
                return ResponseEntity.notFound().build();
            }

            // 检查文件是否在允许的目录内（安全考虑）
            if (!isFileInAllowedDirectory(file, AngryAntConfig.getProfile())) {
                log.warn("文件访问越权: {}", fullPath);
                return ResponseEntity.status(403).build();
            }

            // 设置响应头
            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + file.getName() + "\"");

            // 根据文件扩展名设置Content-Type
            String contentType = getContentType(file.getName());
            headers.setContentType(MediaType.parseMediaType(contentType));

            Resource resource = new FileSystemResource(file);

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(resource);

        } catch (Exception e) {
            log.error("访问静态资源失败", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 安全检查：确保文件在允许的目录内
     */
    private boolean isFileInAllowedDirectory(File file, String allowedDir) {
        try {
            String fileCanonicalPath = file.getCanonicalPath();
            String allowedCanonicalPath = new File(allowedDir).getCanonicalPath();
            return fileCanonicalPath.startsWith(allowedCanonicalPath);
        } catch (IOException e) {
            log.error("安全检查失败", e);
            return false;
        }
    }

    /**
     * 根据文件名获取Content-Type
     */
    private String getContentType(String fileName) {
        String extension = fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
        switch (extension) {
            case "jpg":
            case "jpeg":
                return "image/jpeg";
            case "png":
                return "image/png";
            case "gif":
                return "image/gif";
            case "pdf":
                return "application/pdf";
            case "txt":
                return "text/plain";
            case "html":
                return "text/html";
            case "css":
                return "text/css";
            case "js":
                return "application/javascript";
            default:
                return "application/octet-stream";
        }
    }

    /**
     * 通用下载请求
     *
     * @param fileName 文件名称
     * @param delete   是否删除
     */
    @GetMapping("common/download")
    public void fileDownload(@RequestParam("fileName") String fileName,@RequestParam(value = "delete",required = false)  Boolean delete, HttpServletResponse response, HttpServletRequest request) {
        try {

//            if (!FileUtils.isValidFilename(fileName)) {
//                throw new Exception(StringUtils.format("文件名称({})非法，不允许下载。 ", fileName));
//            }

            String realFileName = fileName.substring(fileName.indexOf("_") + 1);

            if(StringUtils.isBlank(realFileName)){
                realFileName = "下载文件.xlsx";
            }

            String filePath = AngryAntConfig.getDownloadPath() + fileName;

            response.setCharacterEncoding("utf-8");
            response.setContentType("multipart/form-data");
            response.setHeader("Content-Disposition",
                    "attachment;fileName=" + FileUtils.setFileDownloadHeader(request, URLDecoder.decode(realFileName,"utf-8")));
            FileUtils.writeBytes(filePath, response.getOutputStream());
            delete = delete==null?false:delete;
            if (delete) {
                FileUtils.deleteFile(filePath);
            }
        } catch (Exception e) {
            log.error("下载文件失败", e);
        }
    }

    /**
     * 通用上传请求
     */
    @PostMapping("/common/upload")
    public AjaxResult uploadFile(MultipartFile file) throws Exception {
        try {
            // 上传文件路径
            String filePath = AngryAntConfig.getUploadPath();
            // 上传并返回新文件名称
            String fileName = FileUploadUtils.upload(filePath, file);
            String url = ServerConfig.getUrl() + "profile/upload/" + fileName;
            AjaxResult ajax = AjaxResult.success();
            ajax.put("fileName", fileName);
            ajax.put("url", url);
            return ajax;
        } catch (Exception e) {
            return AjaxResult.error(e.getMessage());
        }
    }

    @Log(title = "上传头像", businessType = BusinessType.UPDATE)
    @PostMapping("/common/upload1")
    public AjaxResult avatar(@RequestParam("file") MultipartFile file) throws IOException,InvalidExtensionException {
        if (!file.isEmpty()) {
            String path = FileUploadUtils.upload(AngryAntConfig.getUploadPath(), file, MimeTypeUtils.IMAGE_EXTENSION);
            path = path.replace("/profile/avatar", "");

            AjaxResult ajax = AjaxResult.success();

            Map<String, String> r = new HashMap<>();
            r.put("imgUrl", ServerConfig.getUrl() + path);
            ajax.put("data", r);
            return ajax;
        }
        return AjaxResult.error("上传图片异常，请联系管理员");
    }

    @PostMapping("/common/setting/file/upload")
    public AjaxResult settingFileUpload(MultipartFile file) throws Exception {
        try {
            // 上传文件路径
            String filePath = AngryAntConfig.getUploadPath();
            // 上传并返回新文件名称
            String fileName = FileUploadUtils.upload(filePath, file);
            String url = fileName;
            AjaxResult ajax = AjaxResult.success();
            ajax.put("fileName", fileName);
            url = url.replaceAll(Matcher.quoteReplacement(Constants.RESOURCE_PREFIX), "");
            ajax.put("url", url);
            return ajax;
        } catch (Exception e) {
            return AjaxResult.error(e.getMessage());
        }
    }

    @PostMapping("/common/upload/base64")
    public AjaxResult uploadBase64File(@RequestBody Map<String, String> baseAndName, HttpServletRequest request, HttpServletResponse response) throws Exception {
        try {
            // 上传文件路径
            String filePath = AngryAntConfig.getUploadPath();

            // 上传并返回新文件名称
            String fileName = FileUploadUtils.upload(filePath, Base64ToMultipartFile.base64ToMultipart(baseAndName.get("base64")));
            String url = ServerConfig.getUrl() + fileName;
            AjaxResult ajax = AjaxResult.success();
            ajax.put("fileName", fileName);
            ajax.put("url", url);
            return ajax;
        } catch (Exception e) {
            return AjaxResult.error(e.getMessage());
        }
    }

    /**
     * 本地资源通用下载
     */
    @GetMapping("/common/download/resource")
    public void resourceDownload(String name, HttpServletRequest request, HttpServletResponse response) throws Exception {
        // 本地资源路径
        String localPath = AngryAntConfig.getProfile();
        // 数据库资源地址
        String downloadPath = localPath + StringUtils.substringAfter(name, Constants.RESOURCE_PREFIX);
        // 下载名称
        String downloadName = StringUtils.substringAfterLast(downloadPath, "/");
        response.setCharacterEncoding("utf-8");
        response.setContentType("multipart/form-data");
        response.setHeader("Content-Disposition",
                "attachment;fileName=" + FileUtils.setFileDownloadHeader(request, downloadName));
        FileUtils.writeBytes(downloadPath, response.getOutputStream());
    }
}