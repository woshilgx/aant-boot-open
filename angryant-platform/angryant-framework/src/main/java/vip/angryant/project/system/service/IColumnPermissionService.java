package vip.angryant.project.system.service;

import vip.angryant.common.utils.ColumnFilterConfig;
import vip.angryant.project.system.vo.ColumnPermissionVo;

import java.util.List;

public interface IColumnPermissionService {
    List<ColumnFilterConfig> getAll();

    ColumnPermissionVo get(String tableName, String columnName);

}
