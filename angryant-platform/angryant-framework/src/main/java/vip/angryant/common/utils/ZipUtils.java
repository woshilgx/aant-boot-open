package vip.angryant.common.utils;

import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.nio.file.Files;
import java.util.Enumeration;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

/**
 * 附件打包下载
 * <br/>Author: lgx
 * <br/>date: 2021-12-22
 * <br/>Version: 1.0
 */
public class ZipUtils {

    /**
     * 把接受的全部文件打成压缩包
     *
     * @param files;
     * @param outputStream
     */
    public static void zipFile(List<File> files, ZipOutputStream outputStream) {
        int size = files.size();
        for (int i = 0; i < size; i++) {
            File file = files.get(i);
            zipFile(file, outputStream);
        }
    }

    /**
     * 根据输入的文件与输出流对文件进行打包
     *
     * @param inputFile
     * @param ouputStream
     */
    public static void zipFile(File inputFile, ZipOutputStream ouputStream) {
        try {
            if (inputFile.exists()) {
                if (inputFile.isFile()) {
                    FileInputStream IN = new FileInputStream(inputFile);
                    BufferedInputStream bins = new BufferedInputStream(IN, 512);
                    ZipEntry entry = new ZipEntry(inputFile.getName());
                    ouputStream.putNextEntry(entry);
                    // 向压缩文件中输出数据
                    int nNumber;
                    byte[] buffer = new byte[512];
                    while ((nNumber = bins.read(buffer)) != -1) {
                        ouputStream.write(buffer, 0, nNumber);
                    }
                    // 关闭创建的流对象
                    bins.close();
                    IN.close();
                } else {
                    try {
                        File[] files = inputFile.listFiles();
                        for (int i = 0; i < files.length; i++) {
                            zipFile(files[i], ouputStream);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void unzip(String zipFilePath, String destDirectory) throws IOException {
        File destDir = new File(destDirectory);
        if (!destDir.exists()) {
            destDir.mkdirs(); // 使用mkdirs来创建所有必要的父目录
        }

        try (ZipFile zipFile = new ZipFile(zipFilePath)) {
            Enumeration<? extends ZipEntry> entries = zipFile.entries();

            while (entries.hasMoreElements()) {
                ZipEntry entry = entries.nextElement();
                String filePath = destDirectory + File.separator + entry.getName();

                File destFile = new File(filePath);

                // 如果是目录，则创建目录结构
                if (entry.isDirectory()) {
                    destFile.mkdirs();
                } else {
                    // 如果是文件，则确保父目录存在并提取文件
                    destFile.getParentFile().mkdirs(); // 创建所有必要的父目录
                    Files.copy(zipFile.getInputStream(entry), destFile.toPath());
                }
            }
        }
    }

    private static void extractFile(ZipFile zipFile, ZipEntry entry, String filePath) throws IOException {
        BufferedOutputStream bos = null;
        BufferedInputStream bis = null;
        try {
            FileOutputStream fos = new FileOutputStream(filePath);
            bos = new BufferedOutputStream(fos);
            bis = new BufferedInputStream(zipFile.getInputStream(entry));

            byte[] bytesIn = new byte[4096];
            int read = 0;
            while ((read = bis.read(bytesIn)) != -1) {
                bos.write(bytesIn, 0, read);
            }
        } finally {
            if (bos != null) {
                bos.close();
            }
            if (bis != null) {
                bis.close();
            }
        }
    }

    public static void main(String[] args) throws IOException {
        unzip("/Users/xiehuanqing/Documents/projects/angryant-fc/angryant-fc/zip/20240622164700_WEBANK_customerZip_20240621120202003242302_1_dec.zip","/Users/xiehuanqing/Documents/projects/angryant-fc/angryant-fc/zip/20240622164700_WEBANK_customerZip_20240621120202003242302_1_dec");
    }

    public static HttpServletResponse downloadZip(File file, HttpServletResponse response) {
        if (file.exists() == false) {
            System.out.println("待压缩的文件目录：" + file + "不存在.");
        } else {
            try {
                // 以流的形式下载文件。
                InputStream fis = new BufferedInputStream(new FileInputStream(file.getPath()));
                byte[] buffer = new byte[fis.available()];
                fis.read(buffer);
                fis.close();
                // 清空response
                response.reset();

                OutputStream toClient = new BufferedOutputStream(response.getOutputStream());
                response.setContentType("application/octet-stream");

                //如果输出的是中文名的文件，在此处就要用URLEncoder.encode方法进行处理
                response.setHeader("Content-Disposition", "attachment;filename="
                        + new String(file.getName().getBytes("GB2312"), "ISO8859-1"));

                toClient.write(buffer);
                toClient.flush();
                toClient.close();
            } catch (IOException ex) {
                ex.printStackTrace();
            } finally {
                try {
                    File f = new File(file.getPath());
                    f.delete();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
        return response;
    }


    //使用说明
    /**
     //应用场景 打包
     @RequestMapping(value = "downloadZip")
     public HttpServletResponse downloadZip(HttpServletRequest request,HttpServletResponse response)throws Exception {
     List<File> files = new ArrayList<File>();
     //打包凭证.zip与EXCEL一起打包
     try {
     String zipFilenameA =  Constant.QRC_LOCALPATH + "/tempFileA.zip" ;
     File fileA = new File(zipFilenameA);
     if (!fileA.exists()){
     fileA.createNewFile();
     }
     response.reset();
     //response.getWriter()
     //创建文件输出流
     FileOutputStream fousa = new FileOutputStream(fileA);
     ZipOutputStream zipOutA = new ZipOutputStream(fousa);
     ZipUtils.zipFile(files, zipOutA);
     zipOutA.close();
     fousa.close();
     return ZipUtils.downloadZip(fileA,response);
     }catch (Exception e) {
     e.printStackTrace();
     }
     return response ;
     }
    */

}
