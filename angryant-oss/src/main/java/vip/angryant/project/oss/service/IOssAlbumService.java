package vip.angryant.project.oss.service;

import com.baomidou.mybatisplus.extension.service.IService;
import vip.angryant.framework.service.IBaseTreeService;
import vip.angryant.project.oss.entity.OssAlbum;

/**
 * 相册Service接口
 *
 * @author xhq
 * @date 2020-09-08
 */
public interface IOssAlbumService extends IBaseTreeService<OssAlbum> {

    OssAlbum getDefaultAlbum(String userId);
}
