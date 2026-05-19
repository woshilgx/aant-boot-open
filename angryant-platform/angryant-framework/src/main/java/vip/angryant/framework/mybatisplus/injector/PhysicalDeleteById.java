package vip.angryant.framework.mybatisplus.injector;

import com.baomidou.mybatisplus.core.enums.SqlMethod;
import com.baomidou.mybatisplus.core.injector.AbstractMethod;
import com.baomidou.mybatisplus.core.metadata.TableInfo;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.SqlSource;

/**
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年09月26日 17:16:00
 */
public class PhysicalDeleteById extends AbstractMethod {
    protected PhysicalDeleteById( ) {
        super("physicalDeleteById");
    }

    @Override
    public MappedStatement injectMappedStatement(Class<?> mapperClass, Class<?> modelClass, TableInfo tableInfo) {
        // 准备语句
        String sql =  SqlMethod.DELETE_BY_ID.getSql();

        // 组装sql
        String buildSql = String.format(
                sql,
                // 表名
                tableInfo.getTableName(),
                // 主键（数据库字段名）
                tableInfo.getKeyColumn(),
                // 主键属性
                tableInfo.getKeyProperty());

        SqlSource sqlSource = languageDriver.createSqlSource(configuration, buildSql, mapperClass);
        return addUpdateMappedStatement(mapperClass, modelClass,"physicalDeleteById", sqlSource);
    }
}
