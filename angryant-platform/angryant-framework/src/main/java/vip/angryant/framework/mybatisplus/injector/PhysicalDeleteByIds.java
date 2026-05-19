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
public class PhysicalDeleteByIds extends AbstractMethod {


    protected PhysicalDeleteByIds( ) {
        super("physicalDeleteByIds");
    }

    @Override
    public MappedStatement injectMappedStatement(Class<?> mapperClass, Class<?> modelClass, TableInfo tableInfo) {
        // 准备语句
        String sql =  SqlMethod.DELETE_BATCH_BY_IDS.getSql();
        // 组装sql
        String buildSql = String.format(
                sql,
                // 表名
                tableInfo.getTableName(),
                // 主键（数据库字段名）
                tableInfo.getKeyColumn(),
                // 属性名称为ids,需要做id拼接，DELETE FROM %s WHERE %s IN (#{ids})
                "#{ids}");

        SqlSource sqlSource = languageDriver.createSqlSource(configuration, buildSql, mapperClass);
        return addUpdateMappedStatement(mapperClass, modelClass,"physicalDeleteByIds", sqlSource);
    }
}
