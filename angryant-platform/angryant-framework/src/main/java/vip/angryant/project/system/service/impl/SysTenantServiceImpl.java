package vip.angryant.project.system.service.impl;

import com.alibaba.druid.pool.DruidDataSource;
import com.alibaba.druid.spring.boot.autoconfigure.DruidDataSourceBuilder;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.angryant.common.exception.CustomException;
import vip.angryant.common.utils.*;
import vip.angryant.framework.aspectj.lang.annotation.AngryantDataSource;
import vip.angryant.framework.datasource.DynamicDataSource;
import vip.angryant.framework.datasource.DynamicDataSourceContextHolder;
import vip.angryant.framework.service.impl.BaseServiceImpl;
import vip.angryant.framework.web.entity.AjaxResult;
import vip.angryant.project.system.entity.SysTenant;
import vip.angryant.project.system.mapper.SysTenantMapper;
import vip.angryant.project.system.service.ISysTenantService;
import vip.angryant.project.system.vo.TenantRegistVo;

import javax.sql.DataSource;
import java.io.File;
import java.io.IOException;
import java.io.Serializable;
import java.net.URL;
import java.sql.Connection;
import java.sql.Driver;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.*;


/**
 * 租户Service业务层处理
 *
 * @author xhq
 * @date 2023-08-11
 */
@Service
@Slf4j
public class SysTenantServiceImpl extends BaseServiceImpl<SysTenantMapper, SysTenant> implements ISysTenantService {
    @Autowired
    private DynamicDataSource dynamicDataSource;

    private List<SysTenant> tenantList;


    @Override
    @AngryantDataSource
    public List<SysTenant> list() {
        return super.list();
    }

    /**
     * 分页查询，不集成基类，满足自定义复杂的业务查询
     *
     * @param page         分页数据
     * @param queryWrapper 查询条件
     * @return com.baomidou.mybatisplus.core.metadata.IPage<vip.angryant.project.system.entity . SysUser>
     */
    @Override
    @AngryantDataSource
    public IPage<SysTenant> selectSysTenantPage(Page<SysTenant> page, QueryWrapper<SysTenant> queryWrapper) {
        return baseMapper.selectSysTenantListByWrapper(page, queryWrapper);
    }

    @Override
    @AngryantDataSource
    public <E extends IPage<SysTenant>> E page(E page) {
        return super.page(page);
    }

    /**
     * 新增租户
     *
     * @param sysTenant 租户
     * @return 结果
     */
    @Override
    @AngryantDataSource
    public boolean saveSysTenant(SysTenant sysTenant) {
        this.testDb(sysTenant);
        boolean ret = SqlHelper.retBool(baseMapper.insert(sysTenant));
        this.addDatasource(sysTenant);
        return ret;
    }

    /**
     * 修改租户
     *
     * @param sysTenant 租户
     * @return 结果
     */
    @Override
    @AngryantDataSource
    public boolean updateSysTenant(SysTenant sysTenant) {
        this.testDb(sysTenant);
        boolean ret = SqlHelper.retBool(baseMapper.updateById(sysTenant));
        dynamicDataSource.removeDatasource(sysTenant.getTenantCode());
        this.addDatasource(sysTenant);
        return ret;
    }


    /**
     * 物理批量删除租户
     *
     * @param ids 需要删除的租户ID
     * @return 结果
     */
    @Override
    @AngryantDataSource
    public int deletePhysicsSysTenantByIds(String[] ids) {
        return baseMapper.deletePhysicsSysTenantByIds(ids);
    }

    /**
     * 物理删除租户信息
     *
     * @param id 租户ID
     * @return 结果
     */
    @Override
    public int deletePhysicsSysTenantById(String id) {
        return baseMapper.deletePhysicsSysTenantById(id);
    }

    @Override
    @AngryantDataSource
    public void testDb(SysTenant tenant) {
        DruidDataSource dataSource = DruidDataSourceBuilder.create().build();
        dataSource.setUrl(tenant.getDbUrl());
        dataSource.setUsername(tenant.getDbUsername());
        dataSource.setPassword(tenant.getDbPassword());
        dataSource.setInitialSize(1);

        Class<?> aClass = null;
        Connection connection = null;
        try {
            aClass = Class.forName("com.mysql.cj.jdbc.Driver");
            Driver driver = (Driver) aClass.newInstance();
            // 2.建立连接
            Properties properties = new Properties();
            properties.setProperty("user", tenant.getDbUsername());
            properties.setProperty("password", tenant.getDbPassword());
            connection = driver.connect(tenant.getDbUrl(), properties);
            try {
                connection.close();
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        } catch (SQLException e) {
            log.error("数据库错误:{}", e.getMessage());
            throw new CustomException(e.getMessage());
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void init() {
        tenantList = this.list();
        for (SysTenant tenant : tenantList) {
            addDatasource(tenant);
        }

        if (tenantList.stream().filter(i -> i.getTenantCode().equals("master")).count() == 0) {
            SysTenant master = new SysTenant();
            master.setTenantCode("master");
            tenantList.add(master);
        }
    }

    @Override
    public List<SysTenant> getTenantList() {
        return tenantList;
    }

    @Override
    @AngryantDataSource
    public SysTenant getByCode(String tenantCode) {

        LambdaQueryWrapper<SysTenant> ew = new LambdaQueryWrapper<>();
        ew.eq(SysTenant::getTenantCode, tenantCode);
        return this.getOne(ew);
    }

    @Override
    @AngryantDataSource
    public SysTenant getOne(Wrapper<SysTenant> queryWrapper) {
        return super.getOne(queryWrapper);
    }

    @Override
    @AngryantDataSource
    @Transactional
    public void initDbAndInitData(TenantRegistVo registVo, String dbUrl) {
        // 有效期
        int yxq = PropertiesUtil.get("angryant.tenant.yxq", Integer.class, 7);
        // 有效期单位 1：天 2：星期 3：月 4：年
        int yxqdw = PropertiesUtil.get("angryant.tenant.yxqdw", Integer.class, 1);

        Calendar c = Calendar.getInstance();
        Date now = c.getTime();


        if (yxqdw == 1) {
            c.add(Calendar.DATE, yxq);
        } else if (yxqdw == 2) {
            c.add(Calendar.DATE, yxq * 7);
        } else if (yxqdw == 3) {
            c.add(Calendar.MONTH, yxq);
        } else {
            c.add(Calendar.YEAR, yxq);
        }

        String tenantCode = getTenantCodeByTenantName(registVo.getTenantName());

        SysTenant tenant = new SysTenant();
        tenant.setTenantCode(tenantCode);
        tenant.setTenantName(registVo.getTenantName());
        tenant.setTimeEnd(c.getTime());
        tenant.setTimeStart(new Date());
        tenant.setCreateTime(now);

        // 初始化数据库
        String dburl = PropertiesUtil.get("angryant.tenant.dburl", String.class, "");
        String dbusername = PropertiesUtil.get("angryant.tenant.dbusername", String.class, "");
        String dbpassword = PropertiesUtil.get("angryant.tenant.dbpassword", String.class, "");

        String tenantdburl = PropertiesUtil.get("angryant.tenant.tenantdburl", String.class, "");
        String tenantdbhost = PropertiesUtil.get("angryant.tenant.tenantdbhost", String.class, "127.0.0.1");
        DataSource dataSource = DbUtil.createDataSource(dburl, dbusername, dbpassword);

        String tenandbPassword = IdUtils.fastSimpleUUID();

        tenant.setDbPassword(tenandbPassword);
        tenant.setDbUsername(tenant.getTenantCode());
        tenant.setDbUrl(tenantdburl.replace("DBNAME", tenant.getTenantCode()));

        this.save(tenant);
        try {
            // 创建 Druid 数据源
            // 使用数据源获取连接
            Connection conn = dataSource.getConnection();
            // 创建数据库
            DbUtil.createDatabase(conn, tenant.getTenantCode());
            String baseCmd = "mysql -h" + tenantdbhost + " -u" + dbusername + " -p" + dbpassword;
            String cmd = baseCmd + " " + tenant.getTenantCode() + " < " + dbUrl;
            // 使用 ProcessBuilder 启动命令
            ProcessUtil.run(cmd);

            // 添加用户 脚本只适合mysql 5.7
//            String userSql = "\"GRANT ALL PRIVILEGES on " + tenant.getTenantCode() + ".* to '" + tenant.getTenantCode() + "'@'%' identified by '" + tenandbPassword + "';flush privileges;\"";


            String userSql = "\"CREATE USER '" + tenant.getTenantCode() + "'@'%' IDENTIFIED BY '" + tenandbPassword + "';\n" +
                    "GRANT ALL PRIVILEGES ON * . * TO '" + tenant.getTenantCode() + "'@'%' WITH GRANT OPTION;\n" +
                    "FLUSH PRIVILEGES;\"";

            String cmd1 = baseCmd + " " + tenant.getTenantCode() +" -e "+ userSql;
            ProcessUtil.run(cmd1);


            // 初始化admin用户/修改admin用户的密码 和手机
            String password = PasswordUtil.encryptPassword(registVo.getPassword());
            String updateUserSql = "update sys_user set password='" + password + "',phonenumber='"+registVo.getPhone()+"' where user_name='admin'";

            String updateUserCmd = baseCmd + " " + tenant.getTenantCode() +" -e "+ updateUserSql;
            ProcessUtil.run(updateUserCmd);

            testDb(tenant);

            addDatasource(tenant);


        } catch (Exception e) {
            e.printStackTrace();
            throw new CustomException(e.getMessage());
        }
    }

    /**
     * 生成租户编码 如果重复加编号，加到9 如果还是存在则生成一个随机的，目的就是生成一个唯一的
     * @param tenantName
     * @return
     */
    private String getTenantCodeByTenantName(String tenantName) {
        String tenantCode = StringUtils.toPinyinShouzimu(tenantName);
        String tenantCode1 = tenantCode;

        for (int i=0;i<10;i++){
            long  tenantCount = baseMapper.existsByCode(tenantCode1);
            boolean existTenantCode = tenantCount > 0;

            if (!existTenantCode){
                return tenantCode1;
            }

            tenantCode1 =  tenantCode + i;
        }

        return IdUtils.nanoId();
    }


    @Override
    @AngryantDataSource
    public boolean isExist(String tenantName) {
        LambdaQueryWrapper<SysTenant> ew = new LambdaQueryWrapper<>();
        ew.eq(SysTenant::getTenantName, tenantName);
        return this.baseMapper.exists(ew);
    }

    @Override
    @AngryantDataSource
    public void addDatasource(SysTenant tenant) {
        DruidDataSource dataSource = DruidDataSourceBuilder.create().build();
        log.debug("添加数据源：{}",tenant.getDbUrl());
        dataSource.setUrl(tenant.getDbUrl() + "?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=true&serverTimezone=GMT%2B8");
        dataSource.setUsername(tenant.getDbUsername());
        dataSource.setPassword(tenant.getDbPassword());
        dataSource.setInitialSize(tenant.getInitialSize());
        dataSource.setMaxActive(tenant.getMaxActive());
        dataSource.setMinIdle(tenant.getMinIdle());
        dataSource.setMaxWait(tenant.getMaxWait());
        dataSource.setTimeBetweenEvictionRunsMillis(tenant.getTimeBetweenEvictionRunsMillis());
        dataSource.setMinEvictableIdleTimeMillis(tenant.getMinEvictableIdleTimeMillis());
        dataSource.setMaxEvictableIdleTimeMillis(tenant.getMaxEvictableIdleTimeMillis());
        dataSource.setTestWhileIdle(tenant.isTestWhileIdle());
        dataSource.setTestOnBorrow(tenant.isTestOnBorrow());
        dataSource.setTestOnReturn(tenant.isTestOnReturn());
        dataSource.setValidationQuery(tenant.getValidationQuery());
        dataSource.setRemoveAbandoned(true);
        dynamicDataSource.addDataSource(tenant.getTenantCode(), dataSource);
    }

    @Override
    @AngryantDataSource
    public void addDatasource(String code) {
        LambdaQueryWrapper<SysTenant> ew = new LambdaQueryWrapper<>();
        ew.eq(SysTenant::getTenantCode, code);
        SysTenant tenant = getOne(ew);
        this.addDatasource(tenant);
    }

    @Override
    @AngryantDataSource
    public <E extends IPage<SysTenant>> E page(E page, Wrapper<SysTenant> queryWrapper) {
        return super.page(page, queryWrapper);
    }


    @Override
    @AngryantDataSource
    public SysTenant getById(Serializable id) {
        return super.getById(id);
    }


    @Override
    @AngryantDataSource
    public boolean removeByIds(Collection<?> list) {
        return super.removeByIds(list);
    }

    @Override
    @AngryantDataSource
    public boolean updateById(SysTenant entity) {
        return super.updateById(entity);
    }
}
