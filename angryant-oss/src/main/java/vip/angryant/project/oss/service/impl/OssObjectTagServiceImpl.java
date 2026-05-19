package vip.angryant.project.oss.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import vip.angryant.common.exception.CustomException;
import vip.angryant.common.utils.IdUtils;
import vip.angryant.project.oss.entity.OssObjectTag;
import vip.angryant.project.oss.mapper.OssObjectTagMapper;
import vip.angryant.project.oss.service.IOssObjectTagService;

import java.util.Date;
import java.util.List;

/**
 * 存储的对象Service业务层处理
 *
 * @author xhq
 * @date 2020-09-08
 */
@Service
public class OssObjectTagServiceImpl extends ServiceImpl<OssObjectTagMapper, OssObjectTag> implements IOssObjectTagService {

    @Autowired
    private OssObjectTagMapper ossObjectTagMapper;


    /**
     * 分页查询存储的对象
     *
     * @param page
     * @param queryWrapper
     * @return 结果
     */
    @Override
    public IPage<OssObjectTag> findPage(Page<OssObjectTag> page, QueryWrapper<OssObjectTag> queryWrapper) {
        return super.page(page, queryWrapper);
    }

    /**
     * 新增存储的对象
     *
     * @param ossObjectTag 存储的对象
     * @return 结果
     */
    @Override
    public int insertOssObjectTag(OssObjectTag ossObjectTag) {
        return baseMapper.insert(ossObjectTag);
    }

    /**
     * 修改存储的对象
     *
     * @param ossObjectTag 存储的对象
     * @return 结果
     */
    @Override
    public int updateOssObjectTag(OssObjectTag ossObjectTag) {
        return baseMapper.updateById(ossObjectTag);
    }

    /**
     * 批量删除存储的对象
     *
     * @param ids 需要删除的存储的对象ID
     * @return 结果
     */
    @Override
    public int deleteOssObjectTagByIds(String[] ids) {
        if (ids == null || ids.length == 0) {
            throw new CustomException(String.format("批量删除失败，ids不能为空！"));
        }
        List<String> list = Lists.newArrayList();
        for (String id : ids) {
            list.add(id);
        }
        return baseMapper.deleteBatchIds(list);
    }

    /**
     * 删除存储的对象信息
     *
     * @param id 存储的对象ID
     * @return 结果
     */
    @Override
    public int deleteOssObjectTagById(String id) {
        return baseMapper.deleteById(id);
    }

    /**
     * 物理批量删除存储的对象
     *
     * @param ids 需要删除的存储的对象ID
     * @return 结果
     */
    @Override
    public int deletePhysicsOssObjectTagByIds(String[] ids) {
        return ossObjectTagMapper.deletePhysicsOssObjectTagByIds(ids);
    }

    /**
     * 物理删除存储的对象信息
     *
     * @param id 存储的对象ID
     * @return 结果
     */
    @Override
    public int deletePhysicsOssObjectTagById(String id) {
        return ossObjectTagMapper.deletePhysicsOssObjectTagById(id);
    }

    @Override
    public int addOrUpdateTags(String objId, String userId, String createBy, List<String> tagList) {

        int count = this.baseMapper.deleteByObjId(objId);
        tagList.forEach(i -> {
            OssObjectTag tag = new OssObjectTag();
            tag.setId(IdUtils.fastSimpleUUID());
            tag.setOpenFill(false);
            tag.setObjId(objId);
            tag.setTagName(i);
            tag.setCreateBy(createBy);
            tag.setUserId(userId);
            tag.setCreateTime(new Date());

            this.insertOssObjectTag(tag);
        });
        return tagList.size();
    }
}
