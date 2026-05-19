package vip.angryant.framework.mybatisplus.intercepor;

import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.plugin.*;
import vip.angryant.common.exception.DemoModeException;
import vip.angryant.common.utils.PropertiesUtil;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Properties;
import java.util.Set;

/**
 * 演示模式拦截器
 * 开启后只允许查询操作，拦截所有新增、修改、删除操作
 *
 * @author lgx
 */
@Intercepts({@Signature(type = Executor.class, method = "update", args = {MappedStatement.class, Object.class})})
public class DemoInterceptor implements Interceptor {

    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        Boolean enabled = PropertiesUtil.get("demo.enabled", Boolean.class, false);
        if (!enabled) {
            return invocation.proceed();
        }

        String whitelistStr = PropertiesUtil.get("demo.whitelist-mappers", String.class, "SysLogininforMapper,SysOperLogMapper");
        Set<String> whitelist = new HashSet<>(Arrays.asList(whitelistStr.split(",")));

        MappedStatement ms = (MappedStatement) invocation.getArgs()[0];
        String mapperId = ms.getId();
        int lastDotIdx = mapperId.lastIndexOf(".");
        String className = mapperId.substring(0, lastDotIdx);
        String mapperSimpleName = className.substring(className.lastIndexOf(".") + 1);

        if (whitelist.contains(mapperSimpleName)) {
            return invocation.proceed();
        }

        throw new DemoModeException();
    }

    @Override
    public Object plugin(Object target) {
        if (target instanceof Executor) {
            return Plugin.wrap(target, this);
        }
        return target;
    }

    @Override
    public void setProperties(Properties properties) {
    }
}
