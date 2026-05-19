package vip.angryant.common.utils;

public interface IColumnPermissionInfo {
    boolean canRead(String columnName);
    boolean canEdit(String columnName);
}
