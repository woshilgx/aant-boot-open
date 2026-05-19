package vip.angryant.project.oss.service;

import it.sauronsoftware.jave.EncoderException;
import org.springframework.web.multipart.MultipartFile;
import vip.angryant.project.oss.entity.OssObject;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;

/**
 * @author hqingx@qq.com
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年05月29日 12:56:00
 */
public interface IOssDefaultOssObjectService {
    OssObject uploadFile(MultipartFile file, String albumId,String userId) throws IOException, EncoderException;
    OssObject uploadFile(File file, String albumId,String userId) throws IOException, EncoderException;
    OssObject uploadFile(MultipartFile file, String albumId,String userId,String storeType) throws IOException, EncoderException;
    OssObject uploadFile(InputStream inputStream, String albumId,String userId,String fileName) throws IOException, EncoderException;

    OssObject uploadFileToDefaultAlbmn(MultipartFile file, String userId) throws IOException, EncoderException;
    OssObject uploadFileToDefaultAlbmn(File file, String userId) throws IOException, EncoderException;
    OssObject uploadFileToDefaultAlbmn(MultipartFile file, String userId,String storeType) throws IOException, EncoderException;

    String uploadFileToSecret(MultipartFile file) throws IOException, EncoderException;
    OssObject uploadFileToDefaultAlbmn(InputStream inputStream, String userId,String fileName) throws IOException, EncoderException;
    public OssObject uploadFile(File file, String albumId, String userId,String folderName) throws IOException, EncoderException;
}
