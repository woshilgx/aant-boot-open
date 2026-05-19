package vip.angryant.framework.mybatisplus.intercepor;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.cache.CacheKey;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.SqlCommandType;
import org.apache.ibatis.plugin.*;
import org.apache.ibatis.session.ResultHandler;
import org.apache.ibatis.session.RowBounds;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import vip.angryant.common.utils.PropertiesUtil;
import vip.angryant.framework.aspectj.lang.enums.DataSourceType;
import vip.angryant.framework.datasource.DynamicDataSourceContextHolder;

import java.util.Properties;

/**
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2022年10月05日 09:41:00
 */
@Intercepts({
        @Signature(type = Executor.class, method = "update", args = {
                MappedStatement.class, Object.class}),
        @Signature(type = Executor.class, method = "query", args = {
                MappedStatement.class, Object.class, RowBounds.class,
                ResultHandler.class}),
        @Signature(type = Executor.class, method = "query", args = {
                MappedStatement.class, Object.class, RowBounds.class,
                ResultHandler.class, CacheKey.class, BoundSql.class})})
@Slf4j
@Component
public class DynamicInterceptor implements Interceptor {

    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        Boolean flag = PropertiesUtil.get("angryant.tenant.open", Boolean.class, false);
        if (flag) {
            return invocation.proceed();
        }
        Boolean slave = PropertiesUtil.get("spring.datasource.druid.slave.enabled", Boolean.class, false);

        //检查当前线程是否绑定了一个事务同步。如果返回 true，则表示当前线程有一个活动的事务同步，通常这意味着该线程正在执行一个事务操作。如果返回 false，则表示当前线程没有活动的事务同步
        boolean synchronizationActive = TransactionSynchronizationManager.isSynchronizationActive();
        if (!synchronizationActive && slave) {
            Object[] objects = invocation.getArgs();
            MappedStatement ms = (MappedStatement) objects[0];
            try {
                if (ms.getSqlCommandType().equals(SqlCommandType.SELECT)) {
                    DynamicDataSourceContextHolder.setDataSourceType(DataSourceType.SLAVE.name());
                } else {
                    DynamicDataSourceContextHolder.setDataSourceType(DataSourceType.MASTER.name());
                }
                Object proceed = invocation.proceed();
                return proceed;
            }finally {
                DynamicDataSourceContextHolder.clearDataSourceType();
            }
        }
        return invocation.proceed();
    }

    @Override
    public Object plugin(Object target) {
        if (target instanceof Executor) {
            return Plugin.wrap(target, this);
        } else {
            return target;
        }
    }

    @Override
    public void setProperties(Properties properties) {
    }
}
