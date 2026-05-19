package vip.angryant.framework.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpInputMessage;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.RequestBodyAdvice;
import vip.angryant.common.annotation.CheckColumnPermission;
import vip.angryant.common.utils.IColumnPermissionFilllHandler;
import vip.angryant.common.utils.SecurityUtils;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.project.system.vo.ColumnPermissionVo;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 提交参数过滤，如果这个字段没有读或者写权限，值会被置为null
 * @author xhq
 * @date 2021-04-24 9:48
 **/
@ControllerAdvice
public class ColumnPermissionRequestBodyAdvice implements RequestBodyAdvice {

    @Autowired
    private ApplicationContext applicationContext;

    @Override
    public boolean supports(MethodParameter methodParameter, Type type, Class<? extends HttpMessageConverter<?>> aClass) {
        return true;
    }

    @Override
    public HttpInputMessage beforeBodyRead(HttpInputMessage httpInputMessage, MethodParameter methodParameter, Type type, Class<? extends HttpMessageConverter<?>> aClass) throws IOException {
        return httpInputMessage;
    }

    @Override
    public Object afterBodyRead(Object o, HttpInputMessage httpInputMessage, MethodParameter methodParameter, Type type, Class<? extends HttpMessageConverter<?>> aClass) {
        try {
            this.handleObject(o);
        } catch (Exception e) {
            e.printStackTrace();
        }

        return o;
    }

    @Override
    public Object handleEmptyBody(Object o, HttpInputMessage httpInputMessage, MethodParameter methodParameter, Type type, Class<? extends HttpMessageConverter<?>> aClass) {
        return o;
    }


    private boolean handleObject(Object data) throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        if (data == null) {
            return false;
        }
        if (!SecurityUtils.isLogin()) {
            return true;
        }
        List<ColumnPermissionVo> confList = SecurityUtils.getLoginUser().getUser().getColumnFilterConfig();
        Field[] fields = data.getClass().getDeclaredFields();
        for (Field field : fields) {
            CheckColumnPermission fieldAnnotation = field.getAnnotation(CheckColumnPermission.class);
            if (fieldAnnotation == null) {
                continue;
            }

            Class<? extends IColumnPermissionFilllHandler> fillClass = fieldAnnotation.fillHandler();
            IColumnPermissionFilllHandler handler = applicationContext.getBean(fillClass);


            boolean permission = this.hasPermission(confList, fieldAnnotation);
            if (permission == false || !handler.edit()) {
                String setMethodStr = StringUtils.genSetMethod(field.getName());
                Method setMethod = data.getClass().getMethod(setMethodStr, field.getType());
                if (setMethod != null) {

                    setMethod.invoke(data, new Object[]{null});
                }
            }
        }

        return true;
    }

    /**
     * 判断是否可以写（可以读和可以写才能写，如果连读的权限都没有也就不可能有写权限）
     *
     * @param confList
     * @param fieldAnnotation
     * @return boolean
     * @author xhq
     * @date 2021-04-24 9:33
     **/
    private boolean hasPermission(List<ColumnPermissionVo> confList, CheckColumnPermission fieldAnnotation) {

        if(SecurityUtils.getUserId().equals("1")){
            return true;
        }

        if(confList == null){
            return false;
        }

        List<ColumnPermissionVo>  targetList = confList.stream().filter(i->i.getTableName().equalsIgnoreCase(fieldAnnotation.tableName()) && i.getColumnName().equalsIgnoreCase(fieldAnnotation.columnName())).collect(Collectors.toList());

        return targetList.stream().filter(i->i.getReadable() && i.getEdit()).count() > 0;
    }

}
