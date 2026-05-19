package vip.angryant.framework.excel;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.springframework.stereotype.Component;
import vip.angryant.framework.web.entity.BaseEntity;

/**
 * 默认导入处理器
 *
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年11月18日 10:24:00
 */
@Component
public class DefaultImportHandler<M extends BaseMapper<T>, T extends BaseEntity> implements IImportHandler<M, T> {
    /**
     * @param data    当前实体
     * @param context 上下文
     * @param m
     * @return java.lang.Object
     * @author hqingx@qq.com
     * @date 2021-12-02 12:08
     **/
    @Override
    public Object importData(T data, ImportContext<T> context, M m) throws Throwable {
        return m.insert(data);
    }

    /**
     * 处理异常的时候处理器
     *
     * @param data    当前实体
     * @param context 上下文
     * @param e
     * @return java.lang.Object
     * @author hqingx@qq.com
     * @date 2021-12-02 12:08
     **/
    @Override
    public Object doError(T data, ImportContext<T> context, Throwable e) throws Throwable {
        return null;
    }

    /**
     * 开始导入前调用
     *
     * @param context
     * @return java.lang.Object
     * @author hqingx@qq.com
     * @date 2021-12-02 12:09
     **/
    @Override
    public Object preHandler(ImportContext<T> context) throws Throwable {
        return null;
    }

    /**
     * 导入完成后调用
     *
     * @param context
     * @return java.lang.Object
     * @author hqingx@qq.com
     * @date 2021-12-02 12:09
     **/
    @Override
    public Object complete(ImportContext<T> context) {
        return null;
    }
}
