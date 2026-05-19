package vip.angryant.project.oss.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.ResultType;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;
import vip.angryant.framework.aspectj.lang.annotation.CrudDataScope;
import vip.angryant.project.oss.entity.OssObject;
import vip.angryant.project.oss.vo.ObjectVo;

/**
 * 存储的对象Mapper接口
 * 
 * @author xhq
 * @date 2020-09-08
 */
@Repository
@CrudDataScope(moduleName = "oss:object",module = "对象")
public interface OssObjectMapper extends BaseMapper<OssObject> {


    /**
     * 物理删除存储的对象
     * 
     * @param id 存储的对象ID
     * @return 结果
     */
    public int deletePhysicsOssObjectById(String id);

    /**
     * 物理批量删除存储的对象
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    public int deletePhysicsOssObjectByIds(String[] ids);

    @Select("select o.id,file_name,o.file_url,t.tag_name from oss_object o right join oss_object_tag t on o.id=t.obj_id ${ew.customSqlSegment} order by o.update_time desc")
    @ResultType(ObjectVo.class)
    IPage<ObjectVo> page(Page<OssObject> page, @Param(Constants.WRAPPER) QueryWrapper<OssObject> queryWrapper);
}
