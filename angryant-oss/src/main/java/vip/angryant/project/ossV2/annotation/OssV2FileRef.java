package vip.angryant.project.ossV2.annotation;

import java.lang.annotation.*;

/**
 * OSS V2 文件字段标记注解
 * <p>
 * 标记在 Entity 的文件字段上，自动创建引用关系
 * <p>
 * 使用示例：
 * <pre>
 * &#64;Data
 * &#64;TableName("sys_user")
 * public class User extends BaseEntity {
 *     private String userName;
 *
 *     // 方式1：使用注解标记（推荐）
 *     &#64;OssV2FileRef(field = "avatar")
 *     private String avatarFileId;
 *
 *     // 方式2：不使用注解，通过命名约定自动识别
 *     // private String avatarFileId;  // 自动识别为 "avatar" 字段
 * }
 * </pre>
 * <p>
 * 命名约定（无需注解）：
 * <ul>
 *   <li>单个文件：字段名以 "FileId" 结尾（如 avatarFileId → avatar）</li>
 *   <li>多个文件：字段名以 "FileIds" 结尾（如 attachmentFileIds → attachments）</li>
 * </ul>
 *
 * @author lgx
 * @date 2025-03-01
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface OssV2FileRef {

    /**
     * 业务字段名
     * <p>
     * 默认：自动从字段名提取（如 avatarFileId → avatar）
     * <p>
     * 示例：
     * <ul>
     *   <li>field = "avatar" - 头像字段</li>
     *   <li>field = "attachments" - 附件字段</li>
     *   <li>field = "idCardFront" - 身份证正面</li>
     * </ul>
     */
    String field() default "";

    /**
     * 引用类型（默认 FORMAL）
     * <ul>
     *   <li>FORMAL - 正式引用（持久化引用关系）</li>
     *   <li>TEMP - 临时引用（可自动清理）</li>
     * </ul>
     */
    String refType() default "FORMAL";
}
