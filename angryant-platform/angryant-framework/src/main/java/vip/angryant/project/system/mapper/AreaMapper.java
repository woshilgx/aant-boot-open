package vip.angryant.project.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.ResultType;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;
import vip.angryant.project.system.entity.Area;
import vip.angryant.project.system.vo.AreaVo;

import java.util.List;

/**
 * 区域Mapper接口
 *
 * @author xhq
 * @date 2020-12-03
 */
@Repository
public interface AreaMapper extends BaseMapper<Area> {


    /**
     * 物理删除区域
     *
     * @param id 区域ID
     * @return 结果
     */
    public int deletePhysicsAreaById(String id);

    /**
     * 物理批量删除区域
     *
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    public int deletePhysicsAreaByIds(String[] ids);

    @Select("select id ,type,name ,parent_id,parent_ids,code from sys_area where del_flag='0' order by type asc,do_sort asc")
    @ResultType(AreaVo.class)
    List<AreaVo> getAll();
}
