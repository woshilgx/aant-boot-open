package vip.angryant.project.ossV2.enums;

import lombok.Getter;

/**
 * 访问类型枚举
 *
 * @author lgx
 * @date 2025-01-25
 */
@Getter
public enum AccessType {

    /**
     * 下载
     */
    DOWNLOAD("下载", "DOWNLOAD"),

    /**
     * 预览
     */
    PREVIEW("预览", "PREVIEW"),

    /**
     * 直接访问（公开文件）
     */
    DIRECT("直接访问", "DIRECT"),

    /**
     * Token访问（私有文件）
     */
    TOKEN("Token访问", "TOKEN");

    private final String desc;
    private final String code;

    AccessType(String desc, String code) {
        this.desc = desc;
        this.code = code;
    }

    /**
     * 根据code获取枚举
     */
    public static AccessType getByCode(String code) {
        for (AccessType type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }
}
