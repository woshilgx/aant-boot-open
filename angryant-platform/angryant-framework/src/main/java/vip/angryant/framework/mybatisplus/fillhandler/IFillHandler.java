package vip.angryant.framework.mybatisplus.fillhandler;

import vip.angryant.framework.web.entity.BaseEntity;

/**
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年11月21日 21:52:00
 */
public interface IFillHandler<T extends BaseEntity> {
    void doFill(T t);
}
