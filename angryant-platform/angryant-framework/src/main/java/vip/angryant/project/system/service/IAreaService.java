package vip.angryant.project.system.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import vip.angryant.framework.service.IBaseService;
import vip.angryant.project.system.entity .Area;
import vip.angryant.project.system.vo.AreaVo;

import java.util.List;

/**
 * 区域Service接口
 *
 * @author xhq
 * @date 2020-12-03
 */
public interface IAreaService extends IBaseService<Area> {


    /**
     * 获取分页数据区域
     *
     * @param page
     * @param queryWrapper
     * @return 结果
     */
    public IPage<Area> findPage(Page<Area> page, QueryWrapper<Area> queryWrapper);

    /**
     * 新增区域
     *
     * @param area 区域
     * @return 结果
     */
    public int insertArea(Area area);

    /**
     * 修改区域
     *
     * @param area 区域
     * @return 结果
     */
    public int updateArea(Area area);

    /**
     * 批量删除区域
     *
     * @param ids 需要删除的区域ID
     * @return 结果
     */
    public int deleteAreaByIds(String[] ids);

    /**
     * 删除区域信息
     *
     * @param id 区域ID
     * @return 结果
     */
    public int deleteAreaById(String id);

    /**
     * 物理批量删除区域
     *
     * @param ids 需要删除的区域ID
     * @return 结果
     */
    public int deletePhysicsAreaByIds(String[] ids);

    /**
     * 物理删除区域信息
     *
     * @param id 区域ID
     * @return 结果
     */
    public int deletePhysicsAreaById(String id);

    public List<AreaVo> getAllInCache();


    Area getByCode(String key);

    List<Area>  getChildrenByParentCode(String parentCode);
    List<Area>  getAllChildrenByParentCode(String parentCode);
}
