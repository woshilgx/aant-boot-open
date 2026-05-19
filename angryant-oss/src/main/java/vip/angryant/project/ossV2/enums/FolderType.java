package vip.angryant.project.ossV2.enums;

import lombok.Getter;

/**
 * 文件夹类型枚举
 *
 * @author lgx
 * @date 2025-01-25
 */
@Getter
public enum FolderType {

    /**
     * 默认文件夹（系统创建）
     */
    DEFAULT("默认文件夹", "DEFAULT"),

    /**
     * 自定义文件夹（用户创建）
     */
    CUSTOM("自定义文件夹", "CUSTOM");

    private final String desc;
    private final String code;

    FolderType(String desc, String code) {
        this.desc = desc;
        this.code = code;
    }

    /**
     * 根据code获取枚举
     */
    public static FolderType getByCode(String code) {
        for (FolderType type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }
}
