package vip.angryant.framework.mybatisplus.intercepor;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.TableFieldInfo;
import com.baomidou.mybatisplus.core.metadata.TableInfo;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.SqlCommandType;
import org.apache.ibatis.plugin.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.common.utils.reflect.ReflectUtils;
import vip.angryant.framework.exception.AngryantUniqueException;
import vip.angryant.framework.mybatisplus.annotation.Unique;
import vip.angryant.framework.web.entity.BaseEntity;

import java.lang.reflect.Field;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Properties;

/**
 * 逻辑删除唯一键判断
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
public class AngryantUniqueInterceptor implements Interceptor {
    @Autowired
    private ApplicationContext applicationContext;

    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        Object[] args = invocation.getArgs();
        MappedStatement ms = (MappedStatement) args[0];
        // 不是update 或者insert
        if (!(SqlCommandType.UPDATE == ms.getSqlCommandType() || SqlCommandType.INSERT == ms.getSqlCommandType())) {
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
        Unique unique = tableInfo.getEntityType().getAnnotation(Unique.class);


        if (unique == null) {
            return invocation.proceed();
        }
        BaseMapper mapper = applicationContext.getBean(unique.mapperClass());
        String[] columns = unique.columns();
        String[] msgs = unique.messages();
        // 没有配置字段
        if (columns.length == 0) {
            return invocation.proceed();
        }

        String condition = unique.condition();
        // 插入看是否有重复
        if (SqlCommandType.INSERT == ms.getSqlCommandType() && unique.insert()) {
            int index = 0;
            for (String column : columns) {
                Object o = selectByUnique(et, tableInfo, column, condition, mapper);
                if (o != null) {
                    String msg = "唯一键重复：" + column;
                    if (index + 1 <= msgs.length) {
                        msg = msgs[index];
                    }
                    throw new AngryantUniqueException(msg, column,o);
                }
                index++;
            }
        } else if (SqlCommandType.UPDATE == ms.getSqlCommandType() &&unique.update()){
            // 如果是更新
            int index = 0;
            for (String file : columns) {
                Field f = ReflectUtils.getAccessibleField(et,tableInfo.getKeyProperty());

                Object idValue = f.get(et);
                if (idValue != null) {
                    Object o = selectByUnique(et, tableInfo, file, condition, mapper);
                    if (o != null) {
                        // 如果找到了并且id不是当前id就抛异常
                        if (!o.toString().equalsIgnoreCase(idValue.toString())) {
                            String msg = "唯一键重复：" + file;
                            if (index + 1 <= msgs.length) {
                                msg = msgs[index];
                            }
                            throw new AngryantUniqueException(msg, file,o);
                        }
                    }
                }
                index++;
            }
        }
        return invocation.proceed();
    }

    private Object selectByUnique(Object et, TableInfo tableInfo, String file, String condition, BaseMapper mapper) throws IllegalAccessException, SQLException {
        QueryWrapper ew = new QueryWrapper();
        ew.select(tableInfo.getKeyColumn());
        ew.orderByDesc(tableInfo.getKeyColumn());
        List<TableFieldInfo> fileList = tableInfo.getFieldList();
        String[] fs = StringUtils.split(file, ",");
        for (String f : fs) {
            Optional<TableFieldInfo> tableFieldInfo = fileList.stream().filter(i -> i.getColumn().equalsIgnoreCase(f)).findFirst();
            if(!tableFieldInfo.isPresent()){
                throw new RuntimeException("检查唯一性：数据表" + tableInfo.getTableName() + "不存在字段 " + f);
            }
            Field vf = tableFieldInfo.get().getField();
            vf.setAccessible(true);
            Object o = vf.get(et);
            if (o == null || StringUtils.isBlank(o.toString())){
                return null;
            }
            ew.eq(f, o);
        }

        log.debug("检查唯一性：");
        List<Map<String, Object>> ret = mapper.selectMaps(ew);
        if (ret.isEmpty()) {
            return null;
        }

        return ret.get(0).get(tableInfo.getKeyColumn());
    }

    @Override
    public Object plugin(Object target) {
        return target instanceof Executor ? Plugin.wrap(target, this) : target;
    }

    @Override
    public void setProperties(Properties properties) {
    }
}
