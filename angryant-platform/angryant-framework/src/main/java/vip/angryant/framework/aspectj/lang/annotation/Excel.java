package vip.angryant.framework.aspectj.lang.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 自定义导出Excel数据注解
 *
 * @author lgx
 * @date 2020-04-30
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface Excel {
    /**
     * 导出到Excel中的名字.
     */
    String name() default "";


    /**
     *  不固定列名 正则匹配 到Map 里面
     * @author hqingx@qq.com
     * @date 2022-02-24 12:01
     **/
    String pattern() default "";
    /**
     *  当字段是Map的时候 默认显示的列
     * @author hqingx@qq.com
     * @date 2022-02-24 12:01
     **/
    String[] mapTitles() default {};

    /**
     * 日期格式, 如: yyyy-MM-dd
     */
    String dateFormat() default "";

    /**
     * 读取内容转表达式 (如: 0=男,1=女,2=未知)
     */
    String readConverterExp() default "";

    /**
     * 导出类型（0数字 1字符串）
     */
    ColumnType cellType() default ColumnType.STRING;

    /**
     * 导出时在excel中每个列的高度 单位为字符
     */
    double height() default 14;

    /**
     * 导出时在excel中每个列的宽 单位为字符
     */
    double width() default 16;

    /**
     * 文字后缀,如% 90 变成90%
     */
    String suffix() default "";

    /**
     * 当值为空时,字段的默认值
     */
    String defaultValue() default "";

    /**
     *  是否取出字符串2端空格 和 \n 和 \t
     * @author hqingx@qq.com
     * @date 2022-02-09 22:12
     **/
    boolean trim() default false;

    /**
     * 提示信息
     */
    String prompt() default "";

    /**
     * 设置只能选择不能输入的列内容.
     */
    String[] combo() default {};

    /**
     * 是否导出数据,应对需求:有时我们需要导出一份模板,这是标题需要但内容需要用户手工填写.
     */
    boolean isExport() default true;

    /**
     * 另一个类中的属性名称,支持多级获取,以小数点隔开
     */
    String targetAttr() default "";

    /**
     * 和字典关联字段
     *
     * @author hqingx@qq.com
     * @date 2022-01-09 11:35
     **/
    String dictType() default "";


    /**
     * 是否检查字典值
     * @return
     */
    boolean dictTypeValidation() default true;

    /**
     * 例子
     * @return
     */
    String example() default "";

    // 是否区域 逗号隔开
    boolean area() default false;


    /**
     * 字段类型（0：导出导入；1：仅导出；2：仅导入）
     */
    Type type() default Type.ALL;

    enum Type {
        ALL(0), EXPORT(1), IMPORT(2);
        private final int value;

        Type(int value) {
            this.value = value;
        }

        public int value() {
            return this.value;
        }
    }

    enum ColumnType {
        NUMERIC(0), STRING(1);
        private final int value;

        ColumnType(int value) {
            this.value = value;
        }

        public int value() {
            return this.value;
        }
    }
}
