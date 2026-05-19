package vip.angryant.project.system.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.ResultType;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.springframework.stereotype.Repository;
import vip.angryant.project.system.entity.SysColumnPermission;
import vip.angryant.project.system.vo.ColumnPermissionVo;

import java.util.List;

/**
 * 角色过滤字段Mapper接口
 *
 * @author xhq
 * @date 2021-03-29
 */
@Repository
public interface SysColumnPermissionMapper extends BaseMapper<SysColumnPermission> {


    /**
     * 物理删除角色过滤字段
     *
     * @param id 角色过滤字段ID
     * @return 结果
     */
    public int deletePhysicsSysColumnPermissionById(String id);

    /**
     * 物理批量删除角色过滤字段
     *
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    public int deletePhysicsSysColumnPermissionByIds(String[] ids);

    @Select("select column_name,table_name,sum(if(readable>=1,1,0)) as readable, sum(if(edit>=1,1,0)) as edit from sys_column_permission where role_id in (select role_id from sys_user_role where user_id=#{userId}) group by table_name ,column_name ")
    @ResultType(ColumnPermissionVo.class)
    List<ColumnPermissionVo> getByUserId(@Param("userId") String userId);

    @Select("select column_name,table_name,readable,edit,hide from sys_column_permission where role_id=#{roleId}")
    @ResultType(ColumnPermissionVo.class)
    List<ColumnPermissionVo> getByRoleId(@Param("roleId") String roleId);

    @Update("update sys_column_permission set readable=#{read} ,edit=#{edit},hide=#{hide} where table_name=#{tableName} and column_name=#{columnName} and role_id=#{roleId}")
    int updateReadAndEdit(@Param("roleId")String roleId,@Param("tableName") String tableName, @Param("columnName") String columnName, @Param("read") Boolean read, @Param("edit") Boolean edit, @Param("hide") Boolean hide);
    @Select("select column_name,table_name,readable,edit,hide from sys_column_permission ${ew.customSqlSegment}")
    @ResultType(ColumnPermissionVo.class)
    List<ColumnPermissionVo> getByRoleIds(@Param("ew") QueryWrapper ew);
}
