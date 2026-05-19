package vip.angryant.project.ossV2.enums;

import lombok.Getter;

/**
 * 引用类型枚举
 *
 * @author lgx
 * @date 2025-01-25
 */
@Getter
public enum RefType {

    /**
     * 正式引用（不会被自动清理）
     */
    FORMAL("正式引用", "FORMAL"),

    /**
     * 临时引用（可被定时任务自动清理）
     */
    TEMP("临时引用", "TEMP");

    private final String desc;
    private final String code;

    RefType(String desc, String code) {
        this.desc = desc;
        this.code = code;
    }

    /**
     * 根据code获取枚举
     */
    public static RefType getByCode(String code) {
        for (RefType type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }
}
