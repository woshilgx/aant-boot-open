package vip.angryant.project.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;
import vip.angryant.project.system.entity.SysSetting;

/**
 * 系统设置Mapper接口
 *
 * @author xhq
 * @date 2020-10-02
 */
@Repository
public interface SysSettingMapper extends BaseMapper<SysSetting> {


    /**
     * 物理删除系统设置
     *
     * @param id 系统设置ID
     * @return 结果
     */
    public int deletePhysicsSysSettingById(String id);

    /**
     * 物理批量删除系统设置
     *
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    public int deletePhysicsSysSettingByIds(String[] ids);

    void deletePhysicsSysSettingByType(@Param("settingType") String settingType);
}
