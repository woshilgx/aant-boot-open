package vip.angryant.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 角色枚举
 *
 */
@Getter
@AllArgsConstructor
public enum DeptEnum {
    /**
     * 默认部门
     */
    ADMIN("100", "默认部门");

    /**
     * 角色id
     */
    private final String deptId;

    /**
     * 描述
     */
    private final String name;
}
