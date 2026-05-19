package vip.angryant.common.utils;

import lombok.Data;
import vip.angryant.project.system.vo.ColumnPermissionVo;

import java.util.List;

/**
 * 用于数据权限的字段过滤配置
 */
@Data
public class ColumnFilterConfig {
    /**
     * 表名
     */
    private String tableName;

    // 可以过滤字段
    private List<ColumnPermissionVo> columnList;
}
