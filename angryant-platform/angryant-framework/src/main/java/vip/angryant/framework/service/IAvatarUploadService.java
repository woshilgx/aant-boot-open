package vip.angryant.framework.service;

import org.springframework.web.multipart.MultipartFile;

public interface IAvatarUploadService {

    String updateAvatar(MultipartFile file, String userId);
}
