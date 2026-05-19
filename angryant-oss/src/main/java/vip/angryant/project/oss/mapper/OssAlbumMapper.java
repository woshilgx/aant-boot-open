package vip.angryant.project.oss.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.springframework.stereotype.Repository;
import vip.angryant.framework.aspectj.lang.annotation.CrudDataScope;
import vip.angryant.project.oss.entity.OssAlbum;

/**
 * 相册Mapper接口
 * 
 * @author xhq
 * @date 2020-09-08
 */
@Repository
@CrudDataScope(moduleName = "oss:album",module = "相册")
public interface OssAlbumMapper extends BaseMapper<OssAlbum> {


    /**
     * 物理删除相册
     * 
     * @param id 相册ID
     * @return 结果
     */
    public int deletePhysicsOssAlbumById(String id);

    /**
     * 物理批量删除相册
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    public int deletePhysicsOssAlbumByIds(String[] ids);
}
