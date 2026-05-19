package vip.angryant.project.ossV2.enums;

import lombok.Getter;

/**
 * 存储类型枚举
 *
 * @author lgx
 * @date 2025-01-25
 */
@Getter
public enum StoreType {

    /**
     * 本地文件系统（轻量级实现）
     */
    LOCAL("本地文件系统", "local"),

    /**
     * MinIO对象存储（S3兼容）
     */
    MINIO("MinIO对象存储", "minio"),

    /**
     * 阿里云OSS
     */
    ALI_OSS("阿里云OSS", "ali_oss"),

    /**
     * 腾讯云COS
     */
    TX_OSS("腾讯云COS", "tx_oss"),

    /**
     * AWS S3
     */
    AWS_S3("AWS S3", "aws_s3");

    private final String desc;
    private final String code;

    StoreType(String desc, String code) {
        this.desc = desc;
        this.code = code;
    }

    /**
     * 根据code获取枚举
     */
    public static StoreType getByCode(String code) {
        for (StoreType type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }
}
