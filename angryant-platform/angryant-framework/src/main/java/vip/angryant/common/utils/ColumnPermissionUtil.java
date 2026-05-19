package vip.angryant.common.utils;

import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;
import vip.angryant.common.annotation.CheckColumnPermission;
import vip.angryant.common.annotation.ColumnPermissionTable;
import vip.angryant.project.system.vo.ColumnPermissionVo;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author xhq
 * @version 1.0.0
 * @ClassName ColumnPermissionUtil.java
 * @Description TODO 字段权限工具类
 * @createTime 2021年04月28日 22:53:00
 */
@Component
public class ColumnPermissionUtil implements ApplicationContextAware {


    private static ApplicationContext applicationContext;

    // 获取没有权限的字段列表
    public static List<String> getHasnotColpermission(Class<?> clazz){
        ColumnPermissionTable table = clazz.getAnnotation(ColumnPermissionTable.class);

        List<ColumnPermissionVo> confList = SecurityUtils.getLoginUser().getUser().getColumnFilterConfig();
        Field[] fields = clazz.getDeclaredFields();

        List<String> list = new ArrayList<>();

        if (table == null){
            return list;
        }


        for (Field f : fields) {
            CheckColumnPermission columnPermission = f.getAnnotation(CheckColumnPermission.class);
            if (columnPermission == null){
                continue;
            }
            Optional<ColumnPermissionVo > vo = confList.stream().filter(i->i.getTableName().equalsIgnoreCase(columnPermission.tableName()) && i.getColumnName().equalsIgnoreCase(columnPermission.columnName())).findFirst();

            if(vo.isPresent()){
                if (!vo.get().getEdit()){
                    list.add(f.getName());
                }
            }
        }

        return list;
    }

    public static boolean handleObject(Object data) throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        if (data == null) {
            return false;
        }
        if (!SecurityUtils.isLogin()) {
            return true;
        }
        if(SecurityUtils.getUserId().equals("1")){
            return true;
        }
        List<ColumnPermissionVo> confList = SecurityUtils.getLoginUser().getUser().getColumnFilterConfig();
        Field[] fields = data.getClass().getDeclaredFields();
        for (Field field : fields) {
            CheckColumnPermission fieldAnnotation = field.getAnnotation(CheckColumnPermission.class);
            if (fieldAnnotation == null) {
                continue;
            }
            boolean permission = hasReadPermission(confList, fieldAnnotation);
            if (!permission || fieldAnnotation.mustDoFill()) {
                String setMethodStr = StringUtils.genSetMethod(field.getName());
                Method setMethod = data.getClass().getMethod(setMethodStr, field.getType());
                Class<? extends IColumnPermissionFilllHandler> fillClass = fieldAnnotation.fillHandler();
                IColumnPermissionFilllHandler handler = applicationContext.getBean(fillClass);

                boolean accessible = field.isAccessible();
                field.setAccessible(true);
                Object val = field.get(data);
                field.setAccessible(accessible);

                if (setMethod != null) {
                    setMethod.invoke(data, handler.doFill(data,val,permission));
                }
            }
        }

        return true;
    }

    private static boolean hasReadPermission(List<ColumnPermissionVo> confList, CheckColumnPermission fieldAnnotation) {
        if(SecurityUtils.getUserId().equals("1")){
            return true;
        }
        if(confList == null){
            return false;
        }

        List<ColumnPermissionVo>  targetList = confList.stream().filter(i->i.getTableName().equalsIgnoreCase(fieldAnnotation.tableName()) && i.getColumnName().equalsIgnoreCase(fieldAnnotation.columnName())).collect(Collectors.toList());

        return targetList.stream().filter(i->i.getReadable()).count() > 0;
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        ColumnPermissionUtil.applicationContext = applicationContext;
    }
}
