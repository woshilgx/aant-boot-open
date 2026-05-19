package vip.angryant.framework.mybatisplus.intercepor;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.binding.MapperMethod;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.SqlCommandType;
import org.apache.ibatis.plugin.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import vip.angryant.framework.mybatisplus.util.EntityAntutoUpdateUtil;
import vip.angryant.framework.mybatisplus.util.EntityAutoDeleteConfig;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Properties;

/**
 * 主表字段更新 ，子表也更新
 *
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年09月21日 20:38:00
 */
@Intercepts({@Signature(
        type = Executor.class,
        method = "update",
        args = {MappedStatement.class, Object.class}
)})
@Slf4j
public class AngryantEntityAutoDeleteInterceptor implements Interceptor {
    @Autowired
    private ApplicationContext applicationContext;

    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        Object[] args = invocation.getArgs();
        MappedStatement ms = (MappedStatement) args[0];
        // 不是update
        if (!(SqlCommandType.UPDATE == ms.getSqlCommandType())) {
            return invocation.proceed();
        }

        String methodId = ms.getId();
        String methodName = methodId.substring(methodId.lastIndexOf(".") + 1);
        // 判断是否是删除方法
        if (methodName.indexOf("delete") != 0) {
            return invocation.proceed();
        }

        MapperMethod.ParamMap param = null;
        if (args[1] instanceof MapperMethod.ParamMap) {
            param = (MapperMethod.ParamMap) args[1];
        } else {
            return invocation.proceed();
        }

        if (param.entrySet().size() == 0) {
            return invocation.proceed();
        }

        Map.Entry p = (Map.Entry) param.entrySet().iterator().next();

        // 删除的主表表
        Class<?> entityClass = ms.getParameterMap().getType();

        List<EntityAutoDeleteConfig> confList = EntityAntutoUpdateUtil.delConfig.get(entityClass);
        if (confList == null || confList.isEmpty()) {
            return invocation.proceed();
        }

        confList.forEach(i -> {

            Object data = p.getValue();
            UpdateWrapper wrapper = new UpdateWrapper();
            boolean flag = false;
            if (data instanceof Collection) {
                Collection d = (Collection) data;
                wrapper.in(i.getForeignKey(), d);
                flag = true;
            } else if (data instanceof Serializable) {
                Serializable d = (Serializable) data;
                wrapper.eq(i.getForeignKey(), d);
                flag = true;
            } else {
                log.error("自动删除子表失败");
            }

            if (flag) {
                log.debug("自动删除子表");
                i.getBaseMapper().delete(wrapper);
            }

        });

        return invocation.proceed();
    }

    @Override
    public Object plugin(Object target) {
        return target instanceof Executor ? Plugin.wrap(target, this) : target;
    }

    @Override
    public void setProperties(Properties properties) {
    }
}
