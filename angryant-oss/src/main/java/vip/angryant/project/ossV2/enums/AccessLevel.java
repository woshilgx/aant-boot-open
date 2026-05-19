package vip.angryant.project.ossV2.enums;

import lombok.Getter;

/**
 * 访问级别枚举
 *
 * @author lgx
 * @date 2025-01-25
 */
@Getter
public enum AccessLevel {

    /**
     * 公开文件（无需登录即可访问）
     */
    PUBLIC("公开", "PUBLIC"),

    /**
     * 私有文件（需要登录验证）
     */
    PRIVATE("私有", "PRIVATE");

    private final String desc;
    private final String code;

    AccessLevel(String desc, String code) {
        this.desc = desc;
        this.code = code;
    }

    /**
     * 根据code获取枚举
     */
    public static AccessLevel getByCode(String code) {
        for (AccessLevel level : values()) {
            if (level.getCode().equals(code)) {
                return level;
            }
        }
        return null;
    }
}
