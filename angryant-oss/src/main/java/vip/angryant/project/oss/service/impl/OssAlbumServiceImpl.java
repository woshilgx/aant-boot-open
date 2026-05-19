package vip.angryant.project.oss.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.stereotype.Service;
import vip.angryant.common.utils.IdUtils;
import vip.angryant.framework.service.impl.BaseTreeServiceImpl;
import vip.angryant.project.oss.entity.OssAlbum;
import vip.angryant.project.oss.mapper.OssAlbumMapper;
import vip.angryant.project.oss.service.IOssAlbumService;
import vip.angryant.project.oss.util.AlbumUtil;

import java.util.Date;

/**
 * 相册Service业务层处理
 *
 * @author xhq
 * @date 2020-09-08
 */
@Service
public class OssAlbumServiceImpl extends BaseTreeServiceImpl<OssAlbumMapper, OssAlbum> implements IOssAlbumService {

    /**
     * 获取默认相册  如果没有就创建一个
     *
     * @param userId
     * @return vip.angryant.project.oss.entity.OssAlbum
     * @author hqingx@qq.com
     * @date 2021-05-18 21:41
     **/
    @Override
    public OssAlbum getDefaultAlbum(String userId) {
        QueryWrapper<OssAlbum> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);
        wrapper.eq("is_default", "1");
        wrapper.last("limit 1");
        OssAlbum album = getOne(wrapper);

        if (album == null) {
            album = new OssAlbum();
            album.setId(IdUtils.fastSimpleUUID());
            album.setAlbumCode(AlbumUtil.genAlbumCode());
            album.setAlbumName("默认相册");
            album.setUserId(userId);
            album.setIsDefault("1");
            album.setOpenFill(false);
            album.setCreateTime(new Date());
            album.setCreateBy(userId);
            this.save(album);
        }

        return album;
    }


}
