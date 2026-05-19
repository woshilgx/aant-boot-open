package vip.angryant.framework.datasource;

import com.alibaba.druid.pool.DruidDataSource;
import com.alibaba.druid.spring.boot.autoconfigure.DruidDataSourceBuilder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.datasource.lookup.AbstractRoutingDataSource;
import vip.angryant.project.system.entity.SysTenant;

import javax.sql.DataSource;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 动态数据源
 *
  * @author lgx

 * @date 2020-04-30
 */
@Slf4j
public class DynamicDataSource extends AbstractRoutingDataSource
{

    private Map<Object, Object> targetDataSources = new ConcurrentHashMap<>();
    public DynamicDataSource(DataSource defaultTargetDataSource, Map<Object, Object> targetDataSources)
    {
        super.setDefaultTargetDataSource(defaultTargetDataSource);
        super.setTargetDataSources(targetDataSources);
        super.afterPropertiesSet();
    }

    @Override
    protected Object determineCurrentLookupKey()
    {
        String datasource = DynamicDataSourceContextHolder.getDataSourceType();
        //log.debug("当前数据源：{},线程：{}",datasource,Thread.currentThread().getName());
        return datasource;
    }

    public void addDatasource(SysTenant tenant) {
        DruidDataSource dataSource = DruidDataSourceBuilder.create().build();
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
        this.addDataSource(tenant.getTenantCode(), dataSource);
    }

    // add by xhq  20230708
    @Override
    public void afterPropertiesSet() {

        super.afterPropertiesSet();
        setTargetDataSources(targetDataSources);
        // 必须调用此方法，才能使配置的新数据源生效
        super.determineTargetDataSource();
    }
    // add by xhq  20230708
    //  添加数据源
    public void addDataSource(String key, DataSource dataSource) {
        targetDataSources.put(key.trim(), dataSource);
        afterPropertiesSet();
    }

    // add by xhq  20230810
    //  是否存在数据源
    public boolean hasDatasource(String key){
        return targetDataSources.containsKey(key);
    }


    public void removeDatasource(String key){
        Object ret = targetDataSources.remove(key);
        if (ret != null){
            this.afterPropertiesSet();
        }
    }
}
