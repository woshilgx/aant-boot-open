package vip.angryant.framework.aspectj.lang.annotation;

import vip.angryant.framework.excel.DefaultImportHandler;
import vip.angryant.framework.excel.IImportHandler;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 表格导入处理类配置
 *
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年11月18日 10:26:00
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface ExcelImportConfig {

    String title() default "导入模版";
    /**
     * 导入处理类
     **/
    Class<? extends IImportHandler> handlerClass() default DefaultImportHandler.class;



    /**
     * 是否发送事件
     */
    boolean sendMsg() default true;

    /**信息提醒模版*/
    String messageTemplate() default "<h3>导入总数：{TOTAL}，成功：{SUCCESS}，失败：{FAIL}，耗时：{TIME}</h3><br/> <a target='_blank' href='{DOWNLOADURL}'>{DOWNLOADURL_LINKNAME}</a>";

    /**
     * 是否发送详细错误信息
     */
    boolean sendDetail() default true;

    /**
     * 是否批量导入
     */
    boolean batchImport() default false;

    /**
     * batchImport=true的时候有效，批量导入的数量
     */
    int batchCount() default 10;

    /**
     * 原子操作  如果true 那么只调用IImportHandler.atomImportData 否则会 importData
     */
    boolean atom() default false;

    /**
     * 表头的第n行开始
     * @return
     */
    int headerRowIndex() default 0;

    /**
     * 是否是树结构的表头
     * @return
     */
    boolean isTree() default false;

    /**
     * 指定表头的行数，如果是树结构的导入表格那么这个参数生效
     * @return
     */
    int treeHeaderRowNum() default 1;

}
