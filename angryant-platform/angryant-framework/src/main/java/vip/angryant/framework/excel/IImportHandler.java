package vip.angryant.framework.excel;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
 * 导入数据处理类
 *
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年11月18日 10:23:00
 */
public interface IImportHandler<M extends BaseMapper, T> {
    /**
     * 导入处理方法
     *
     * @param data
     * @param context
     * @param m
     * @return java.lang.Object
     * @author hqingx@qq.com
     * @date 2022-02-25 0:09
     **/
    default  Object importData(T data, ImportContext<T> context, M m) throws Throwable{ return null;};

    default Object importData(T data, ImportContext<T> context) throws Throwable {return null;};

    default Object atomImportData(ImportContext<T> context) throws Throwable {return null;};



    // 批量导入
    default Object batchImportData(List<T> data, ImportContext<T> context, M m) throws Throwable {
        return null;
    }


    /**
     * 处理错误方法
     *
     * @param data
     * @param context
     * @param e
     * @return java.lang.Object
     * @author hqingx@qq.com
     * @date 2022-02-25 0:09
     **/
    default Object doError(T data, ImportContext<T> context, Throwable e) throws Throwable {
        return null;
    }

    default Object doError(List<T> data, ImportContext<T> context, Throwable e) throws Throwable {
        return null;
    }

    /**
     * 导入前处理方法
     *
     * @param context
     * @return java.lang.Object
     * @author hqingx@qq.com
     * @date 2022-02-25 0:10
     **/
    default Object preHandler(ImportContext<T> context) throws Throwable {
        return null;
    }

    /**
     * 导入完成后执行方法
     *
     * @param context
     * @return java.lang.Object
     * @author hqingx@qq.com
     * @date 2022-02-25 0:10
     **/
    default Object complete(ImportContext<T> context) {
        return null;
    }

    /**
     * redis 锁的范围 默认是当前处理的所有导入，如果是部门级别的 可以返回部门的唯一标识，这样导入不会影响其他部门
     *
     * @param context
     * @return java.lang.String
     * @author hqingx@qq.com
     * @date 2022-02-25 0:11
     **/
    default String getLockStr(ImportContext<T> context) {
        return "";
    }
}
