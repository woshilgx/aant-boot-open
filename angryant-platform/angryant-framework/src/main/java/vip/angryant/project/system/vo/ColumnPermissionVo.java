package vip.angryant.project.system.vo;

import lombok.Data;

@Data
public class ColumnPermissionVo {
    // 表名
    private String tableName;
    // 字段名
    private String columnName;
    // 是否可读
    private Boolean readable = true;

    // 是否可以编辑
    private Boolean edit = true;

    // 当不可读时是否隐藏
    private Boolean hide = true;

    //角色id
    private String roleId;
}
