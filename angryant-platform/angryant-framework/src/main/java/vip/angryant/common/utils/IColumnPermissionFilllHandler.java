package vip.angryant.common.utils;

/**
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年09月06日 15:37:00
 */
public interface IColumnPermissionFilllHandler<Entity,T,V> {

    /**
     *
     * @param entity
     * @param val
     * @param permission 有权限的
     * @return
     */
    T doFill(Entity entity ,V val,boolean permission);

    default boolean hide()  {
        return true;
    }

    default boolean edit()  {
        return true;
    }


}
