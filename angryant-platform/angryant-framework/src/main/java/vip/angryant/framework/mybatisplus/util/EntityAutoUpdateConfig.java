package vip.angryant.framework.mybatisplus.util;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import lombok.Data;

import java.lang.reflect.Field;

/**
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年11月11日 17:48:00
 */
@Data
public class EntityAutoUpdateConfig {
    // 被更新表的外键 条件值和更新值
    private String updateSql;

    // 子表的字段
    private Field updateField;

    private Class<?> masterMapper;

    private Class<?> followMapper;

    private String foreignKey;

    // 主表的字段名称
    private String columnName;

    private boolean showSql;


}
