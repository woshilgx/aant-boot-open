package vip.angryant.project.ossV2.enums;

import lombok.Getter;

/**
 * 访问结果枚举
 *
 * @author lgx
 * @date 2025-01-25
 */
@Getter
public enum AccessResult {

    /**
     * 访问成功
     */
    SUCCESS("成功", "SUCCESS"),

    /**
     * 访问拒绝
     */
    DENIED("拒绝", "DENIED");

    private final String desc;
    private final String code;

    AccessResult(String desc, String code) {
        this.desc = desc;
        this.code = code;
    }

    /**
     * 根据code获取枚举
     */
    public static AccessResult getByCode(String code) {
        for (AccessResult result : values()) {
            if (result.getCode().equals(code)) {
                return result;
            }
        }
        return null;
    }
}
