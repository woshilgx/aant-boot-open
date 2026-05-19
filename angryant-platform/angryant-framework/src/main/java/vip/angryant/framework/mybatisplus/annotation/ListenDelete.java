package vip.angryant.framework.mybatisplus.annotation;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import vip.angryant.framework.web.entity.BaseEntity;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 关联更新 比如 学生表有个字段parentName(家长名称)，当更新家长的时候 希望也更新学生的parentName字段
 *
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年11月11日 15:53:00
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface ListenDelete {

    // 主表的entity class
    Class<? extends BaseEntity> table();



    Class<? extends BaseMapper> mapperClass();

    boolean showSql() default true;
}
