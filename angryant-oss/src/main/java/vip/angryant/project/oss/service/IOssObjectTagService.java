package vip.angryant.project.oss.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import vip.angryant.project.oss.entity.OssObject;
import vip.angryant.project.oss.entity.OssObjectTag;

import java.util.List;

/**
 * 存储的对象Service接口
 *
 * @author xhq
 * @date 2020-09-08
 */
public interface IOssObjectTagService extends IService<OssObjectTag> {


    /**
     * 获取分页数据存储的对象
     *
     * @param page
     * @param queryWrapper
     * @return 结果
     */
    public IPage<OssObjectTag> findPage(Page<OssObjectTag> page, QueryWrapper<OssObjectTag> queryWrapper);

    /**
     * 新增存储的对象
     *
     * @param ossObject 存储的对象
     * @return 结果
     */
    public int insertOssObjectTag(OssObjectTag ossObject);

    /**
     * 修改存储的对象
     *
     * @param ossObject 存储的对象
     * @return 结果
     */
    public int updateOssObjectTag(OssObjectTag ossObject);

    /**
     * 批量删除存储的对象
     *
     * @param ids 需要删除的存储的对象ID
     * @return 结果
     */
    public int deleteOssObjectTagByIds(String[] ids);

    /**
     * 删除存储的对象信息
     *
     * @param id 存储的对象ID
     * @return 结果
     */
    public int deleteOssObjectTagById(String id);

    /**
     * 物理批量删除存储的对象
     *
     * @param ids 需要删除的存储的对象ID
     * @return 结果
     */
    public int deletePhysicsOssObjectTagByIds(String[] ids);

    /**
     * 物理删除存储的对象信息
     *
     * @param id 存储的对象ID
     * @return 结果
     */
    public int deletePhysicsOssObjectTagById(String id);

    int addOrUpdateTags(String id, String userId, String createBy, List<String> tagList);
}
