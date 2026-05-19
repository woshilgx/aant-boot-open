package vip.angryant.project.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import oshi.util.StringUtil;
import vip.angryant.common.exception.CustomException;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.framework.service.impl.BaseServiceImpl;
import vip.angryant.project.system.entity.Area;
import vip.angryant.project.system.mapper.AreaMapper;
import vip.angryant.project.system.service.IAreaService;
import vip.angryant.project.system.vo.AreaVo;

import java.util.List;

/**
 * 区域Service业务层处理
 *
 * @author xhq
 * @date 2020-12-03
 */
@Service
public class AreaServiceImpl extends BaseServiceImpl<AreaMapper, Area> implements IAreaService {

    private final static String CACHE_SYS_AREA = "CACHE_SYS_AREA";
    @Autowired
    private AreaMapper areaMapper;

    /**
     * 分页查询区域
     *
     * @param page
     * @param queryWrapper
     * @return 结果
     */
    @Override
    public IPage<Area> findPage(Page<Area> page, QueryWrapper<Area> queryWrapper) {
        return super.page(page, queryWrapper);
    }

    /**
     * 新增区域
     *
     * @param area 区域
     * @return 结果
     */
    @Override
    @CacheEvict(value = CACHE_SYS_AREA, allEntries = true)
    public int insertArea(Area area) {
        if(StringUtils.isNotBlank(area.getParentId())){
            if("0".equals(area.getParentId())){
                area.setParentIds("0,");
            }else{
                Area parent = this.getById(area.getParentId());
                area.setParentIds(parent.getParentIds() + "," +parent.getId());
            }
        }
        return baseMapper.insert(area);
    }

    /**
     * 修改区域
     *
     * @param area 区域
     * @return 结果
     */
    @Override
    @CacheEvict(value = CACHE_SYS_AREA, allEntries = true)
    public int updateArea(Area area) {
        if(StringUtils.isNotBlank(area.getParentId())){
            if("0".equals(area.getParentId())){
                area.setParentIds("0,");
            }else{
                Area parent = this.getById(area.getParentId());
                area.setParentIds(parent.getParentIds() + "," +parent.getId());
            }
        }
        return baseMapper.updateById(area);
    }

    /**
     * 批量删除区域
     *
     * @param ids 需要删除的区域ID
     * @return 结果
     */
    @Override
    @CacheEvict(value = CACHE_SYS_AREA, allEntries = true)
    public int deleteAreaByIds(String[] ids) {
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
     * 删除区域信息
     *
     * @param id 区域ID
     * @return 结果
     */
    @Override
    @CacheEvict(value = CACHE_SYS_AREA, allEntries = true)
    public int deleteAreaById(String id) {
        return baseMapper.deleteById(id);
    }

    /**
     * 物理批量删除区域
     *
     * @param ids 需要删除的区域ID
     * @return 结果
     */
    @Override
    @CacheEvict(value = CACHE_SYS_AREA, allEntries = true)
    public int deletePhysicsAreaByIds(String[] ids) {
        return areaMapper.deletePhysicsAreaByIds(ids);
    }

    /**
     * 物理删除区域信息
     *
     * @param id 区域ID
     * @return 结果
     */
    @Override
    @CacheEvict(value = CACHE_SYS_AREA, allEntries = true)
    public int deletePhysicsAreaById(String id) {
        return areaMapper.deletePhysicsAreaById(id);
    }

    @Override
//    @Cacheable(CACHE_SYS_AREA)
    public List<AreaVo> getAllInCache() {
        return this.baseMapper.getAll();
    }



    @Override
    public Area getByCode(String key) {
        QueryWrapper ew = new QueryWrapper();
        ew.eq("code",key);
        ew.last("limit 1");
        return this.baseMapper.selectOne(ew);
    }

    @Override
    public List<Area> getChildrenByParentCode(String parentCode) {
        QueryWrapper ew = new QueryWrapper();
        ew.apply("parent_id = (select id from sys_area where del_flag='0' and code = {0})",parentCode);
        return this.baseMapper.selectList(ew);
    }

    @Override
    public List<Area> getAllChildrenByParentCode(String parentCode) {
        Area parent = this.getByCode(parentCode);
        LambdaQueryWrapper<Area> ew = new LambdaQueryWrapper<>();
        ew.apply("find_in_set({0},parent_ids)",parent.getId());
        ew.orderByAsc(Area::getType,Area::getDoSort);
        return this.list(ew);
    }
}
