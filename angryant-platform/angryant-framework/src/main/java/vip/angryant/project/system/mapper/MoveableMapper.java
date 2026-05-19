package vip.angryant.project.system.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import vip.angryant.project.system.vo.SortVo;

import java.util.List;

/**
 * @author xhq
 * @version 1.0.0
 * @Description TODO 数据库记录可以上下移动的，sort 降序排序的
 * @createTime 2021年05月10日 22:32:00
 */
public interface MoveableMapper {

    @Select("select id ,sort from ${tableName} where sort>=#{sort} ORDER BY sort asc limit 2")
    List<SortVo> get2RowsForUp(@Param("tableName") String tableName, @Param("sort") Integer sort);

    /**
     * 增强的
     *
     * @param tableName
     * @param sort
     * @param ew
     * @return java.util.List<vip.angryant.project.system.vo.SortVo>
     * @author xhq
     * @date 2021-05-12 13:32
     **/
    @Select("<script>select id ,sort from ${tableName} where del_flag='0' and sort &gt;=#{sort} <if test=\"ew.sqlSegment!=null and ew.sqlSegment!=''\">  and ${ew.sqlSegment}</if> ORDER BY sort asc limit 2 </script>")
    List<SortVo> get2RowsForUpExt(@Param("tableName") String tableName, @Param("sort") Integer sort, @Param("ew") QueryWrapper ew);

    @Select("select id ,sort from ${tableName} where del_flag='0' and sort>=#{sort} and deep=#{deep} ORDER BY sort asc limit 2")
    List<SortVo> get2RowsForUpTree(@Param("tableName") String tableName, @Param("deep") int deep, @Param("sort") Integer sort);

    @Select("select id ,sort from ${tableName} where del_flag='0' and sort<=#{sort} ORDER BY sort desc limit 2")
    List<SortVo> get2RowsForDown(@Param("tableName") String tableName, @Param("sort") Integer sort);

    @Select("<script>select id ,sort from ${tableName} where del_flag='0' and sort &lt;=#{sort} <if test=\"ew.sqlSegment!=null and ew.sqlSegment!=''\">  and ${ew.sqlSegment}</if> ORDER BY sort desc limit 2</script>")
    List<SortVo> get2RowsForDownExt(@Param("tableName") String tableName, @Param("sort") Integer sort, @Param("ew") QueryWrapper ew);

    @Select("select id ,sort from ${tableName} where del_flag='0' and sort<=#{sort} and deep=#{deep} ORDER BY sort desc limit 2")
    List<SortVo> get2RowsForDownTree(@Param("tableName") String tableName, @Param("deep") int deep, @Param("sort") Integer sort);

    @Update("update ${tableName} set sort=#{sort} where id=#{id} and del_flag='0'")
    int updateSort(@Param("tableName") String tableName, @Param("id") String id, @Param("sort") int sort);

    @Update("update ${tableName} set deep=deep+#{deep} where find_in_set(#{parentId},parentIds) and del_flag='0'")
    int plusDeep(@Param("tableName") String tableName, @Param("parentId") String parentId, @Param("deep") Integer deep);
}
