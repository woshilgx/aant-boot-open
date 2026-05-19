package vip.angryant.project.system.service;
import vip.angryant.project.system.entity .SysTenant;
import vip.angryant.framework.service.IBaseService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import vip.angryant.project.system.vo.TenantRegistVo;

import java.util.List;

/**
 * 租户Service接口
 *
 * @author xhq
 * @date 2023-08-11
 */
public interface ISysTenantService extends IBaseService<SysTenant> {


    /**
     * 分页查询，不集成基类，满足自定义复杂的业务查询
     * @return 结果
     */
    IPage<SysTenant> selectSysTenantPage(Page<SysTenant> page, QueryWrapper<SysTenant> queryWrapper);

    /**
     * 新增租户
     *
     * @param sysTenant 租户
     * @return 结果
     */
     boolean saveSysTenant(SysTenant sysTenant);

     /**
      * 更新租户
      *
      * @param sysTenant 租户
      * @return 结果
      */
     boolean updateSysTenant(SysTenant sysTenant);

    /**
     * 物理批量删除租户
     *
     * @param ids 需要删除的租户ID
     * @return 结果
     */
    int deletePhysicsSysTenantByIds(String[] ids);

    /**
     * 物理删除租户信息
     *
     * @param id 租户ID
     * @return 结果
     */
    int deletePhysicsSysTenantById(String id);


    void testDb(SysTenant tenant);

    void addDatasource(SysTenant tenant);
    void addDatasource(String code);

    void init();

    public List<SysTenant> getTenantList();

    SysTenant getByCode(String tenantCode);

    void initDbAndInitData(TenantRegistVo registVo, String dbUrl);

    boolean isExist(String tenantName);
}
