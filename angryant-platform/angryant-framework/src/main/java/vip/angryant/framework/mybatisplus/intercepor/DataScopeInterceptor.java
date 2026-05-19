package vip.angryant.framework.mybatisplus.intercepor;


import cn.hutool.extra.spring.SpringUtil;
import com.google.common.collect.Lists;
import net.sf.jsqlparser.expression.Alias;
import net.sf.jsqlparser.statement.select.*;
import org.apache.ibatis.executor.statement.StatementHandler;
import org.springframework.util.ClassUtils;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import lombok.extern.slf4j.Slf4j;
import net.sf.jsqlparser.JSQLParserException;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.ExpressionVisitor;
import net.sf.jsqlparser.expression.Parenthesis;
import net.sf.jsqlparser.expression.operators.conditional.AndExpression;
import net.sf.jsqlparser.parser.CCJSqlParserManager;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.parser.SimpleNode;
import net.sf.jsqlparser.schema.Column;
import net.sf.jsqlparser.schema.Table;
import net.sf.jsqlparser.util.TablesNamesFinder;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.SqlCommandType;
import org.apache.ibatis.mapping.SqlSource;
import org.apache.ibatis.plugin.*;
import org.apache.ibatis.reflection.DefaultReflectorFactory;
import org.apache.ibatis.reflection.MetaObject;
import org.apache.ibatis.reflection.factory.DefaultObjectFactory;
import org.apache.ibatis.reflection.wrapper.DefaultObjectWrapperFactory;
import org.apache.ibatis.session.ResultHandler;
import org.apache.ibatis.session.RowBounds;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.ServletRequestAttributes;
import vip.angryant.common.exception.CustomException;
import vip.angryant.common.utils.ServletUtils;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.common.utils.spring.SpringUtils;
import vip.angryant.framework.aspectj.lang.annotation.DataScope;
import vip.angryant.framework.mybatisplus.BoundSqlSqlSource;
import vip.angryant.framework.mybatisplus.DataScopeUtil;
import vip.angryant.framework.mybatisplus.annotation.DataAuth;
import vip.angryant.framework.security.LoginUser;
import vip.angryant.framework.security.service.TokenService;
import vip.angryant.project.system.entity.SysUser;
import vip.angryant.project.system.service.ISysNoticeService;

import java.io.StringReader;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

//@Slf4j
//@Component
//@Intercepts({@Signature(type = Executor.class, method = "query", args = {MappedStatement.class, Object.class, RowBounds.class, ResultHandler.class})})
public class DataScopeInterceptor implements Interceptor, ApplicationContextAware {

    private final static Logger logger = LoggerFactory.getLogger(DataScopeInterceptor.class);
    private static ApplicationContext context;

    @Override
    public Object intercept(Invocation arg0) throws Throwable {
        MappedStatement mappedStatement = (MappedStatement) arg0.getArgs()[0];

        // 只对查询sql拦截
        if (!SqlCommandType.SELECT.equals(mappedStatement.getSqlCommandType())) {
            return arg0.proceed();
        }
        ServletRequestAttributes sra = ServletUtils.getRequestAttributes();
        if (sra == null){
            return arg0.proceed();
        }

        LoginUser loginUser = SpringUtils.getBean(TokenService.class).getLoginUser(ServletUtils.getRequest());
        if (loginUser == null) {
            logger.warn(">>>>>>>获取不到当前用户");
            return arg0.proceed();
        }
        SysUser currentUser = loginUser.getUser();

        //超级管理员直接放行
        if (currentUser.isAdmin()){
            return arg0.proceed();
        }

        String className = mappedStatement.getId().substring(0, mappedStatement.getId().lastIndexOf("."));
        //System.out.println(">>>>>>>"+className);


        //按照开发规范（代码生成器自动生成）【实体名称A】Mapper，调用做【实体名称A】Mapper的Service
        //应该在【实体名称A】ServiceImpl上做数据权限，而不是在其他 【实体名称B】ServiceImpl做数据权限，我们认
        //为这样的编码习惯是很奇怪的，例如 SysPostMapper，对应的Service为SysPostServiceImpl，需要对SysPost做
        //数据权限的时候，就应该在SysPostServiceImpl 类上某个查询方法上添加@DataScope注解，数据权限将生效，并根据
        //当前用户拥有的角色自动添加数据权限
        //例如：interface vip.angryant.project.system.mapper.SysPostMapper
        String[] classNameArr = className.split("\\.");
        String mapperName = classNameArr[classNameArr.length - 1];//拿最后一个SysPostMapper
        String serviceImplName = mapperName.replace("Mapper", "ServiceImpl");//变成SysPostServiceImpl

        //被调用的ServiceImpl Class
        String invokingServiceImplClassName = null;
        //被调用的ServiceImpl 方法
        String invokingServiceImplMethodName = null;
        //是否是调用super.page(page,queryWrapper);做分页查询
        boolean isMybatisplusSelect = false;
        java.lang.StackTraceElement[] classArray = new Exception().getStackTrace();
        for (int i = 0; i < classArray.length; i++) {
            String classname = classArray[i].getClassName();
            String methodname = classArray[i].getMethodName();

            //logger.info("调用数据源的类名：【"+classname+"】，方法名：【"+methodname+"】");
            //判断是否是mybatisplus自动组装的查询语句，如果不是则是读取xml或者基于Mapper注解的语句
            if (classname.equals("com.baomidou.mybatisplus.extension.service.IService") && methodname.equals("page")) {
                isMybatisplusSelect = true;
            }
            //会出现vip.angryant.project.system.service.impl.SysUserServiceImpl$$FastClassBySpringCGLIB$$1 需要过滤掉
            if (classname.contains("." + serviceImplName) && !classname.contains("BySpring")) {
                //logger.info("调用数据源的类名：【"+classname+"】，方法名：【"+methodname+"】");
                invokingServiceImplMethodName = methodname;
                if (classname.contains("$")) {
                    invokingServiceImplClassName = classname.split("\\$")[0];
                } else {
                    invokingServiceImplClassName = classname;
                }
                break;
            }
        }

        if (StringUtils.isBlank(invokingServiceImplClassName)) {
            logger.info(">>>>invokingServiceImplClassName为空，您可能没有没有遵守数据数据权限的命名规程");
            return arg0.proceed();
        }

        // 注解逻辑判断 添加注解了才拦截追加
        Method method = this.hadAnnotationDataScope(invokingServiceImplClassName, invokingServiceImplMethodName, DataScope.class);

        if (method == null) {
            return arg0.proceed();
        }

        Object parameter = null;
        if (arg0.getArgs().length > 1) {
            parameter = arg0.getArgs()[1];
        }
        BoundSql boundSql = mappedStatement.getBoundSql(parameter);
        MappedStatement newStatement = newMappedStatement(mappedStatement, new BoundSqlSqlSource(boundSql));
        MetaObject msObject = MetaObject.forObject(newStatement, new DefaultObjectFactory(), new DefaultObjectWrapperFactory(), new DefaultReflectorFactory());
        /**
         * 通过JSqlParser解析 原有sql,追加sql条件
         */
        CCJSqlParserManager parserManager = new CCJSqlParserManager();
        Select select = (Select) parserManager.parse(new StringReader(boundSql.getSql()));
        PlainSelect selectBody = (PlainSelect) select.getSelectBody();

        //获取注解标识
        DataScope dataScope = method.getAnnotation(DataScope.class);

        String whereSql = DataScopeUtil.dataScopeFilter(currentUser, dataScope.deptAlias(), dataScope.userAlias());

        //拼接left join
        StringBuilder leftJoinString = new StringBuilder();
        leftJoinString.append(StringUtils.format(" left join sys_user {} on {}.user_id = {}.create_by ",
                dataScope.userAlias(), dataScope.userAlias(), dataScope.selectTabelAlias()));
        leftJoinString.append(StringUtils.format(" left join sys_dept {} on {}.dept_id = {}.dept_id ",
                dataScope.deptAlias(), dataScope.deptAlias(), dataScope.userAlias()));
        leftJoinString.append(StringUtils.format(" left join sys_user_role ur on {}.user_id = ur.user_id ", dataScope.userAlias()));
        leftJoinString.append(" left join sys_role r on r.role_id = ur.role_id ");

        String leftJoinSql = leftJoinString.toString();


        String originalSql = selectBody.toString();
        String newSql = "";
        //基于字段注解查询，添加别名（我们认为基于注解的sql语句都是单表操作，多表操作则使用xml）
        if (isMybatisplusSelect) {
            //添加查询表别名
            Alias tabelAlias = new Alias(dataScope.selectTabelAlias());
            selectBody.getFromItem().setAlias(tabelAlias);
            for (SelectItem item : selectBody.getSelectItems()) {
                String column = item.toString();
                //添加别名前缀
                if (originalSql.contains(StringPool.SPACE + column) &&
                        !originalSql.contains(StringPool.DOT + column + StringPool.COMMA)) {
                    originalSql = originalSql.replace(column, dataScope.selectTabelAlias() + StringPool.DOT + column);
                }
            }
        }


        if (!originalSql.contains("WHERE")) {
            originalSql = originalSql + " WHERE ";
        }

        if (!checkWHERE(originalSql)) {
            //放行：并提示没有打印日志提示没有按照数据权限规范处理
            return arg0.proceed();
        }

        if (!StringUtils.isBlank(whereSql)) {
            whereSql = whereSql + " AND ";
        }
        //再WHERE前后插入权限语句
        newSql = originalSql.replace("WHERE", leftJoinSql + " WHERE " + whereSql);

        //修改sql 语句
        msObject.setValue("sqlSource.boundSql.sql", newSql);
        //Select select_new = (Select) parserManager.parse(new StringReader(newSql));
        //select.setSelectBody(select_new.getSelectBody());
        arg0.getArgs()[0] = newStatement;


        return arg0.proceed();
    }

    /**
     * 判断是否有注解
     * <br/>author: lgx
     * <br/>date: 2021-04-26
     *
     * @param invokingServiceImplClassName
     * @param invokingServiceImplMethodName
     * @param dataScopeClass
     * @return boolean
     */
    private Method hadAnnotationDataScope(String invokingServiceImplClassName, String invokingServiceImplMethodName, Class<DataScope> dataScopeClass) throws ClassNotFoundException {
        Class<?> classType = Class.forName(invokingServiceImplClassName);
        for (Method method : classType.getDeclaredMethods()) {
            //通过注解和被调用方法双重判断
            if (method.isAnnotationPresent(DataScope.class) && invokingServiceImplMethodName.equals(method.getName())) {
                return method;
            }
        }
        return null;
    }

    /**
     * 验证sql 语句是否准守规范
     * select * from table_a WHERE(必须大小)  其他子条件where必须小写 ....
     * <br/>author: lgx
     * <br/>date: 2021-04-25
     *
     * @param originalSql 原来的sql 语句
     * @return boolean
     */
    private boolean checkWHERE(String originalSql) {
        String[] whereArr = originalSql.split("WHERE");
        //WHERE 大于 2 说明有大于两个WHERE
        if (whereArr.length > 2) {
            logger.warn(">>>>数据权限规范:select * from table_a WHERE(必须大小)  其他子条件where必须小写");
            return false;
        }
        return true;
    }

    public static void main(String[] args) throws JSQLParserException {
        /**  CCJSqlParserManager parserManager = new CCJSqlParserManager();
         Select select = (Select) parserManager.parse(new StringReader("select c.id ,c.follow_up_time,c.status,c.sub_status,c.in_sea_time,c.is_dis,c.pool_id,c.dis_time,c.customer_name ,c.bus_status , c.area_id,fzr.nick_name as fzr_name,c.data_from,p.contract_status,c.create_time,c.apply_momey  from crm_customer c left join crm_customer_progress p on c.id=p.id left join sys_user fzr on fzr.user_id=c.fzr_id LEFT JOIN sys_user jbr on jbr.user_id=p.jbr_id"));
         PlainSelect selectBody = (PlainSelect) select.getSelectBody();
         Join join = new Join();
         Column leftExpression = new Column();
         leftExpression.setTable(new Table("crm_customer"));
         leftExpression.setColumnName("user_id");
         System.out.println(selectBody.toString()); */
    }


    private MappedStatement newMappedStatement(MappedStatement ms, SqlSource newSqlSource) {
        MappedStatement.Builder builder = new MappedStatement.Builder(ms.getConfiguration(),
                ms.getId(), newSqlSource, ms.getSqlCommandType());
        builder.resource(ms.getResource());
        builder.fetchSize(ms.getFetchSize());
        builder.statementType(ms.getStatementType());
        builder.keyGenerator(ms.getKeyGenerator());
        if ((ms.getKeyProperties() != null) &&
                (ms.getKeyProperties().length != 0)) {
            StringBuilder keyProperties = new StringBuilder();
            for (String keyProperty : ms.getKeyProperties()) {
                keyProperties.append(keyProperty).append(",");
            }
            keyProperties.delete(keyProperties.length() - 1,
                    keyProperties.length());
            builder.keyProperty(keyProperties.toString());
        }
        builder.timeout(ms.getTimeout());
        builder.parameterMap(ms.getParameterMap());
        builder.resultMaps(ms.getResultMaps());
        builder.resultSetType(ms.getResultSetType());
        builder.cache(ms.getCache());
        builder.flushCacheRequired(ms.isFlushCacheRequired());
        builder.useCache(ms.isUseCache());
        return builder.build();
    }

    /**
     * 当目标类是Executor类型时，才包装目标类，否者直接返回目标本身,减少目标被代理的次数
     */
    @Override
    public Object plugin(Object target) {
        if (target instanceof Executor) {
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
