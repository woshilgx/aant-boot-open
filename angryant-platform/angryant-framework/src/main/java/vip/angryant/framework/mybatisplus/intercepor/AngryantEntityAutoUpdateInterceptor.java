package vip.angryant.framework.mybatisplus.intercepor;

import cn.hutool.core.io.FileUtil;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.TableInfo;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.SqlCommandType;
import org.apache.ibatis.plugin.*;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.common.utils.reflect.ReflectUtils;
import vip.angryant.framework.mybatisplus.util.EntityAntutoUpdateUtil;
import vip.angryant.framework.mybatisplus.util.EntityAutoUpdateConfig;
import vip.angryant.project.system.entity.SysUser;

import java.lang.reflect.Field;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;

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
public class AngryantEntityAutoUpdateInterceptor implements Interceptor {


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

        Object param = args[1];
        Object et = param;
        if ((param instanceof Map)) {
            Map map = (Map) param;
            et = map.getOrDefault("et", (Object) null);
        }


        if (et == null) {
            return invocation.proceed();
        }

        TableInfo tableInfo = TableInfoHelper.getTableInfo(et.getClass());

        if (tableInfo == null) {
            return invocation.proceed();
        }

        List<EntityAutoUpdateConfig> confList = EntityAntutoUpdateUtil.config.get(tableInfo.getEntityType());
        if (confList == null || confList.isEmpty()) {
            return invocation.proceed();
        }

        Object id = ReflectUtils.getFieldValueByMethod(et, tableInfo.getKeyProperty());
        if (id == null || StringUtils.isBlank(id.toString())) {
            return invocation.proceed();
        }

        Map<String, List<EntityAutoUpdateConfig>> columnGroup = confList.stream().collect(Collectors.groupingBy(i ->i.getForeignKey() + "," + i.getColumnName()));
        Set<Map.Entry<String, List<EntityAutoUpdateConfig>>> entrySet = columnGroup.entrySet();


        EntityAutoUpdateConfig first = confList.get(0);
        BaseMapper masterMapper = null;
        try {
            masterMapper = (BaseMapper) applicationContext.getBean(first.getMasterMapper());
        }catch (Exception e){
            e.printStackTrace();
            log.error("自动更新子表失败");
        }

        if (masterMapper == null){
            return invocation.proceed();
        }
        Object old = masterMapper.selectById(id.toString());


        for (Map.Entry<String, List<EntityAutoUpdateConfig>> en : entrySet) {

            String key = en.getKey();

            String [] ks = key.split(",");
            String foregnKey = ks[0];
            String columnName = ks[1];

            confList = en.getValue();

            Object oldV = ReflectUtils.getFieldValue(old, StringUtils.toCamelCase(columnName));
            Object newV = ReflectUtils.getFieldValue(et, StringUtils.toCamelCase(columnName));


            if (oldV == null && newV == null){
                continue;
            }

            if (oldV != null && newV != null && oldV.equals(newV)){
                continue;
            }


            SqlSessionFactory sqlSessionFactory = applicationContext.getBean(SqlSessionFactory.class);
            SqlSession session = sqlSessionFactory.openSession();
            Connection con = session.getConnection();
            Object finalEt = et;

            confList.forEach(i -> {
                String updateSql = i.getUpdateSql();
                try {
                    Field f = i.getUpdateField();
                    f.setAccessible(true);
                    Object v = f.get(finalEt);
                    if (v != null) {
                        if (i.isShowSql()) {
                            log.debug("自动更新子表，sql:{},参数1：{}，参数2：{}", updateSql, v, id);
                        }
                        PreparedStatement pstmt = con.prepareStatement(updateSql);
                        this.setParam(pstmt, v, 1);
                        this.setParam(pstmt, id, 2);
                        pstmt.execute();
                        pstmt.close();
                    }
                } catch (SQLException | IllegalAccessException e) {
                    e.printStackTrace();
                }
            });
            session.close();
        }

//        con.close();

        return invocation.proceed();
    }

    public static void main(String[] args) {
        SysUser user = new SysUser("idid");
        user.setNickName("222222");
        System.out.println(ReflectUtils.getFieldValue(user,"nickName").toString());
    }

    private void setParam(PreparedStatement pstmt, Object i, int index) throws SQLException {
        if (i instanceof String) {
            pstmt.setString(index, i.toString());
        } else if (i instanceof Date) {
            pstmt.setDate(index, (java.sql.Date) i);
        } else if (i instanceof Double) {
            pstmt.setDouble(index, (Double) i);
        } else if (i instanceof Integer) {
            pstmt.setInt(index, (Integer) i);
        } else if (i instanceof Long) {
            pstmt.setLong(index, (Long) i);
        } else if (i instanceof Float) {
            pstmt.setFloat(index, (Float) i);
        } else if (i instanceof Boolean) {
            pstmt.setBoolean(index, (Boolean) i);
        }
    }


    @Override
    public Object plugin(Object target) {
        return target instanceof Executor ? Plugin.wrap(target, this) : target;
    }

    @Override
    public void setProperties(Properties properties) {
    }
}
