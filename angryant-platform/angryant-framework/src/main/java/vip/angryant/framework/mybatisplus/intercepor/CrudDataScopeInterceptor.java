package vip.angryant.framework.mybatisplus.intercepor;

import com.baomidou.mybatisplus.core.toolkit.PluginUtils;
import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.executor.statement.StatementHandler;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.SqlCommandType;
import org.apache.ibatis.plugin.*;
import org.apache.ibatis.reflection.MetaObject;
import org.apache.ibatis.reflection.SystemMetaObject;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.ServletRequestAttributes;
import vip.angryant.common.exception.CustomException;
import vip.angryant.common.utils.SecurityUtils;
import vip.angryant.common.utils.ServletUtils;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.common.utils.spring.SpringUtils;
import vip.angryant.common.utils.sql.SqlUtil;
import vip.angryant.framework.aspectj.lang.annotation.CrudDataScope;
import vip.angryant.framework.security.LoginUser;
import vip.angryant.framework.security.service.TokenService;
import vip.angryant.project.system.entity.SysUser;

import java.lang.reflect.Method;
import java.sql.Connection;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 数据权限
 *
 * @author xhq
 * @date 2021-07-06 15:39
 **/
@Slf4j
@Intercepts({
        @Signature(type = StatementHandler.class, method = "prepare", args = { Connection.class, Integer.class }) })
@Component
@AllArgsConstructor
public class CrudDataScopeInterceptor implements Interceptor, ApplicationContextAware {

    private static ApplicationContext context;

    @Override
    public Object intercept(Invocation arg0) throws Throwable {
        ServletRequestAttributes sra = ServletUtils.getRequestAttributes();
        if (sra == null) {
            return arg0.proceed();
        }
        LoginUser loginUser = SpringUtils.getBean(TokenService.class).getLoginUser(ServletUtils.getRequest());
        if (loginUser == null) {
            return arg0.proceed();
        }
        SysUser currentUser = loginUser.getUser();

        // 超级管理员直接放行
        if (currentUser.isAdmin()) {
            return arg0.proceed();
        }

        StatementHandler statementHandler = (StatementHandler) PluginUtils.realTarget(arg0.getTarget());
        MetaObject metaObject = SystemMetaObject.forObject(statementHandler);
        // this.sqlParser(metaObject);
        MappedStatement mappedStatement = (MappedStatement) metaObject.getValue("delegate.mappedStatement");

        if (SqlCommandType.UPDATE.equals(mappedStatement.getSqlCommandType())
                || SqlCommandType.DELETE.equals(mappedStatement.getSqlCommandType())) {
            return this.handlerUpdate(arg0, mappedStatement, statementHandler, currentUser);
        }
        // SELECT 查询不再进行 sys_data_scope 配置型数据权限拦截
        return arg0.proceed();
    }

    private Method getMedhod(Method[] methods, String methodName, List<Class<?>> params) {

        for (int i = 0; i < methods.length; i++) {
            Method method = methods[i];
            if (params == null) {

            }
            if (!methodName.equalsIgnoreCase(method.getName())) {
                continue;
            }
            if (method.getParameterCount() != params.size()) {
                continue;
            }

            Class<?>[] classes = method.getParameterTypes();
            boolean fail = false;
            for (int j = 0; j < classes.length; j++) {
                if (!classes[j].isAssignableFrom(params.get(j))) {
                    fail = true;
                    break;
                }
            }
            if (fail) {
                continue;
            }

            return method;
        }

        return null;
    }

    private Object handlerUpdate(Invocation arg0, MappedStatement mappedStatement, StatementHandler statementHandler,
            SysUser currentUser) throws Throwable {

        int lastDotIdx = mappedStatement.getId().lastIndexOf(".");
        String className = mappedStatement.getId().substring(0, lastDotIdx);

        Class<?> clazz = Class.forName(className);
        CrudDataScope annotation1 = clazz.getAnnotation(CrudDataScope.class);
        if (annotation1 == null) {
            return arg0.proceed();
        }

        if (annotation1.isFilter() == false) {
            return arg0.proceed();
        }

        if (annotation1.isFilter() == false) {
            return arg0.proceed();
        }

        String module = annotation1.module();
        if (StringUtils.isBlank(module)) {
            return arg0.proceed();
        }
        final String deptId = currentUser.getDeptId();
        MetaObject metaObject = SystemMetaObject.forObject(statementHandler);
        BoundSql boundSql = (BoundSql) metaObject.getValue("delegate.boundSql");
        Object paramObj = boundSql.getParameterObject();
        String originalSql = boundSql.getSql();
        String methodName = mappedStatement.getId().substring(lastDotIdx + 1);

        List<Class<?>> classes = new ArrayList<>();
        if (paramObj != null && paramObj instanceof Map) {
            Iterator<Map.Entry> var8 = ((Map) paramObj).entrySet().iterator();

            while (var8.hasNext()) {
                Map.Entry entry = var8.next();
                if (entry.getKey().toString().contains("param")) {
                    classes.add(entry.getValue().getClass());
                }
            }
        } else if (paramObj != null) {
            classes.add(paramObj.getClass());
        }
        Method method = this.getMedhod(clazz.getMethods(), methodName, classes);

        if (method != null) {
            CrudDataScope methodAnnotation = method.getAnnotation(CrudDataScope.class);
            if (methodAnnotation != null && methodAnnotation.isFilter() == false) {
                return arg0.proceed();
            }
        }

        // 是否删除（方法名称包含delete或者remove）
        boolean isDelete = methodName.contains("delete") || methodName.contains("remove");

        String action = isDelete ? "delete" : "update";

        // 所有权限
        boolean f = SecurityUtils.hasPermission(module + ":" + action + ":1"); // 拼装权限字符串：如 sys:user:delete:1
        if (f) {
            return arg0.proceed();
        }

        // 部门及以下数据权限
        f = SecurityUtils.hasPermission(module + ":" + action + ":4");
        if (f) {
            originalSql += " and create_by in (select user_id from sys_user where find_in_set(dept_id ,(select ancestors from sys_dept where dept_id='"
                    + deptId + "' limit 1 )))";
            metaObject.setValue("delegate.boundSql.sql", originalSql);
            return arg0.proceed();
        }

        // 本部门
        f = SecurityUtils.hasPermission(module + ":" + action + ":3");
        if (f) {
            originalSql += " and create_by in (select user_id from sys_user where dept_id='" + deptId + "')";
            metaObject.setValue("delegate.boundSql.sql", originalSql);
            return arg0.proceed();
        }

        // 仅放行自己的数据
        originalSql += " and create_by='" + currentUser.getUserId() + "'";
        metaObject.setValue("delegate.boundSql.sql", originalSql);
        return arg0.proceed();

    }

    /**
     * 当目标类是Executor类型时，才包装目标类，否者直接返回目标本身,减少目标被代理的次数
     */
    @Override
    public Object plugin(Object target) {
        if (target instanceof StatementHandler) {
            return Plugin.wrap(target, this);
        }
        return target;
    }

    @Override
    public void setProperties(Properties arg0) {
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        context = applicationContext;
    }
}
