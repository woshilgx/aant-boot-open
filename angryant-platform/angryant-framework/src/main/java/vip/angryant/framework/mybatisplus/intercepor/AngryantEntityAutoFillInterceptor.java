package vip.angryant.framework.mybatisplus.intercepor;

import com.baomidou.mybatisplus.core.metadata.TableFieldInfo;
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
import vip.angryant.framework.mybatisplus.annotation.FillBy;
import vip.angryant.framework.mybatisplus.fillhandler.DefaultFillHandler;
import vip.angryant.framework.mybatisplus.fillhandler.IFillHandler;
import vip.angryant.framework.web.entity.BaseEntity;

import java.lang.reflect.Field;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.stream.Collectors;

/**
 * 新增子表的时候，自动子表中的主表每个字段 如主表的名称字段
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
public class AngryantEntityAutoFillInterceptor implements Interceptor {


    @Autowired
    private ApplicationContext applicationContext;

    public static void main(String[] args) {
        String ret = StringUtils.toCamelCase("c_id");
        System.out.println(ret);
    }

    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        Object[] args = invocation.getArgs();
        MappedStatement ms = (MappedStatement) args[0];
        // 不是update
        if (!(SqlCommandType.INSERT == ms.getSqlCommandType() || SqlCommandType.UPDATE == ms.getSqlCommandType())) {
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

        List<TableFieldInfo> fieldInfoList = tableInfo.getFieldList();
        List<TableFieldInfo> fieldInfoRetList = fieldInfoList.stream().filter(i -> i.getField().getAnnotation(FillBy.class) != null).collect(Collectors.toList());
        if (fieldInfoRetList.isEmpty()) {
            return invocation.proceed();
        }

        SqlSessionFactory sqlSessionFactory = applicationContext.getBean(SqlSessionFactory.class);
        SqlSession session = sqlSessionFactory.openSession();
        Connection con = session.getConnection();
        for (TableFieldInfo t : fieldInfoRetList) {
            FillBy fillBy = t.getField().getAnnotation(FillBy.class);
            if (SqlCommandType.INSERT == ms.getSqlCommandType() && !fillBy.insert()) {
                continue;
            }

            if (SqlCommandType.UPDATE == ms.getSqlCommandType() && !fillBy.update()) {
                continue;
            }

            Class<? extends IFillHandler> handlerClass = fillBy.fillHandler();


            if (handlerClass.equals(DefaultFillHandler.class)) {
                Class<?> mainClass = fillBy.table();
                String mainComnum = fillBy.columnName();
                String key = fillBy.foreignKey();
                TableInfo mainTableInfo = TableInfoHelper.getTableInfo(mainClass);

                String fielName = StringUtils.toCamelCase(key);

                Object keyV = ReflectUtils.getFieldValueByMethod(et, fielName);

                if (keyV == null || StringUtils.isBlank(keyV.toString())) {
                    continue;
                }

                String sqlTem = "select %s from %s where %s=?";
                String sql = String.format(sqlTem, mainComnum, mainTableInfo.getTableName(), mainTableInfo.getKeyColumn());

                PreparedStatement pstmt = con.prepareStatement(sql);

                if (fillBy.showSql()) {
                    log.debug("自动填充子表，sql：{}，参数1：{}", sql, keyV);
                }
                this.setParam(pstmt, keyV, 1);

                ResultSet resultSet = pstmt.executeQuery();

                if (resultSet.next()) {
                    String ret = resultSet.getString(mainComnum);
                    Field field1 = t.getField();
                    field1.set(et, ret);
                }

                resultSet.close();
                pstmt.close();
            } else {
                IFillHandler handler = applicationContext.getBean(handlerClass);
                handler.doFill((BaseEntity) et);
            }


        }
        session.close();
        return invocation.proceed();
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
