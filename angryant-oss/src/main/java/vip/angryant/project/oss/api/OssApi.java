package vip.angryant.project.oss.api;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vip.angryant.common.annotation.AnonymousAccess;
import vip.angryant.common.utils.StringUtils;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

@RestController
@RequestMapping("/oss/file")
public class OssApi {

    @Value("${angryant.profile}")
    private String path;

    @RequestMapping(value = "/{p1}/{p2}/{p3}/{p4}/{p5}.{p6}", produces = MediaType.IMAGE_JPEG_VALUE)
    @ResponseBody
    @AnonymousAccess(tenant = false)
    public Object getImage(@PathVariable("p1") String p1, @PathVariable("p2") String p2,
                           @PathVariable("p3") String p3, @PathVariable("p4") String p4, @PathVariable("p5") String p5,
                           @PathVariable("p6") String p6,
                           @RequestParam(required = false, name = "download") String download,
                           @RequestParam(required = false, name = "fileName") String fileName) throws IOException {

        String str = path.substring(path.length()-1);
        if (!"/".equals(str)){
            path = path + File.separator;
        }
        String filePath = path + "upload" + File.separator + p1 + File.separator + p2 + File.separator + p3 + File.separator + p4 + File.separator + p5 + "." + p6;
//        filePath = filePath.replace(File.separator + "upload" + File.separator,File.separator);
        File file = new File(filePath);

        if(StringUtils.isNotBlank(download) && download.equals("1")){
            // 读取文件资源
            Resource resource = new org.springframework.core.io.UrlResource(file.toPath().toUri());

            // 设置下载文件的响应头
            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + fileName);

            // 返回文件响应实体
            return ResponseEntity.ok()
                    .headers(headers)
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(resource);
        }
        FileInputStream inputStream = new FileInputStream(file);
        byte[] bytes = new byte[inputStream.available()];
        inputStream.read(bytes, 0, inputStream.available());
        return bytes;
    }

    public static void main(String[] args) {
        System.out.println("sdfdsfsd/".substring("sdfdsfsd/".length()-1));
    }
}
