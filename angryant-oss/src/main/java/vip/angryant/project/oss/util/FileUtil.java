package vip.angryant.project.oss.util;

import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.commons.CommonsMultipartFile;
import vip.angryant.common.utils.PropertiesUtil;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.project.oss.service.IOssSettingService;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * @author hqingx@qq.com
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年05月18日 17:58:00
 */
@Component
public class FileUtil implements ApplicationContextAware {

    public static final String IMAGE = "image";
    public static final String TXT = "txt";
    public static final String AUDIO = "audio";
    public static final String VIDEO = "video";

    final static Map<String, String> TYPE_MAP = new HashMap<>();

    static {
        TYPE_MAP.put("txt", "txt doc pdf ppt pps xlsx xls docx");
        TYPE_MAP.put("audio", "mp3 wav wma mpa ram ra aac aif m4a");
        TYPE_MAP.put("video", "avi mpg mpe mpeg asf wmv mov qt rm mp4 flv m4v webm ogv ogg");
        TYPE_MAP.put("image", "bmp dib pcp dif wmf gif jpg tif eps psd cdr iff tga pcd mpt png jpeg");
    }

    private static ApplicationContext applicationContext;

    /**
     * 获取后缀
     *
     * @param path
     * @return java.lang.String
     * @author hqingx@qq.com
     * @date 2021-05-18 18:49
     **/
    public static String getSuffix(String path) {
        if (StringUtils.isBlank(path)) {
            throw new RuntimeException("获取文件后缀失败");
        }
        int dot = path.lastIndexOf('.');
        if ((dot > -1) && (dot < (path.length() - 1))) {
            return path.substring(dot + 1);
        }

        throw new RuntimeException("获取文件后缀失败");
    }


    /**
     * 获取文件类型
     *
     * @param suffix 文件后缀
     * @return java.lang.String
     * @author hqingx@qq.com
     * @date 2021-05-18 18:49
     **/
    public static String getFileType(String suffix) {
        Set<Map.Entry<String, String>> set = TYPE_MAP.entrySet();
        for (Map.Entry<String, String> e : set) {
            if (e.getValue().contains(suffix)) {
                return e.getKey();
            }
        }
        return "";
    }

    public static String getFileName(String path) {
        if (StringUtils.isBlank(path)) {
            throw new RuntimeException("获取文件后缀失败");
        }
        int dot = path.lastIndexOf('.');
        if ((dot > -1) && (dot < (path.length() - 1))) {
            return path.substring(0, dot);
        }

        throw new RuntimeException("获取文件后缀失败");
    }

    public static File multipartFileToFile(MultipartFile file) throws Exception {

        File toFile = null;
        if (file.equals("") || file.getSize() <= 0) {
            file = null;
        } else {
            InputStream ins = null;
            ins = file.getInputStream();
            toFile = new File(file.getOriginalFilename());
            inputStreamToFile(ins, toFile);
            ins.close();
        }
        return toFile;
    }

    //获取流文件
    private static void inputStreamToFile(InputStream ins, File file) {
        try {
            OutputStream os = new FileOutputStream(file);
            int bytesRead = 0;
            byte[] buffer = new byte[8192];
            while ((bytesRead = ins.read(buffer, 0, 8192)) != -1) {
                os.write(buffer, 0, bytesRead);
            }
            os.close();
            ins.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static String getLocalFilePath(String url) {
        if (StringUtils.isBlank(url)) {
            return "";
        }

        IOssSettingService ossSettingService = applicationContext.getBean(IOssSettingService.class);

        String path = PropertiesUtil.get("angryant.profile", String.class, "");
        url = url.replace("/oss/file", "upload");

        url = url.replace(ossSettingService.getBaseUrl(), "");

        url =  path + File.separator +url;
        url = cn.hutool.core.io.FileUtil.normalize(url);

        return url;
    }

    public static void main(String[] args) {
        System.out.println(getFileName("sdfsdf.sdfsdf.png"));

        String url = "/oss/file\\asd";

        url = cn.hutool.core.io.FileUtil.normalize(url);
        System.out.println(url);


    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
    }
}
