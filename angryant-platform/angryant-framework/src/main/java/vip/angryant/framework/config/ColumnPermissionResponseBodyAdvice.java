package vip.angryant.framework.config;

import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;
import vip.angryant.common.annotation.CheckColumnPermission;
import vip.angryant.common.utils.ColumnPermissionUtil;
import vip.angryant.common.utils.IColumnPermissionFilllHandler;
import vip.angryant.common.utils.SecurityUtils;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.framework.web.entity.AjaxResult;
import vip.angryant.framework.web.page.TableDataInfo;
import vip.angryant.project.system.vo.ColumnPermissionVo;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 返回参数过滤，如果这个字段没有读权限 值会被重置
 *
 * @author xhq
 * @date 2021-04-24 9:48
 **/
@ControllerAdvice
public class ColumnPermissionResponseBodyAdvice implements ResponseBodyAdvice {

    @Autowired
    private ApplicationContext applicationContext;

    @Override
    public boolean supports(MethodParameter methodParameter, Class aClass) {
        return true;
    }

    @Override
    public Object beforeBodyWrite(Object o, MethodParameter methodParameter, MediaType mediaType, Class aClass, ServerHttpRequest serverHttpRequest, ServerHttpResponse serverHttpResponse) {
        try {

            if (o == null) {
                return null;
            }
            if (o instanceof AjaxResult) {
                Object data = ((AjaxResult) o).get("data");
                ColumnPermissionUtil.handleObject(data);

            } else if (o instanceof TableDataInfo) {
                List list = ((TableDataInfo) o).getRows();
                this.handleList(list);
            } else if (o instanceof JSONObject) {
                JSONObject data = (JSONObject) o;
                data.forEach((k, v) -> {
                    if (v != null) {
                        if (v instanceof List) {
                            try {
                                handleList((List) v);
                            } catch (NoSuchMethodException e) {
                                e.printStackTrace();
                            }
                        } else {
                            try {
                                ColumnPermissionUtil.handleObject(data);
                            } catch (NoSuchMethodException e) {
                                e.printStackTrace();
                            } catch (InvocationTargetException e) {
                                e.printStackTrace();
                            } catch (IllegalAccessException e) {
                                e.printStackTrace();
                            }
                        }
                    }

                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return o;
    }

    private boolean handleList(List list) throws NoSuchMethodException {
        if (list == null || list.size() == 0) {
            return false;
        }
        list.forEach(i -> {
            try {
                ColumnPermissionUtil.handleObject(i);
            } catch (NoSuchMethodException e) {
                e.printStackTrace();
            } catch (InvocationTargetException e) {
                e.printStackTrace();
            } catch (IllegalAccessException e) {
                e.printStackTrace();
            }
        });

        return true;
    }

    private boolean hasPermission(List<ColumnPermissionVo> confList, CheckColumnPermission fieldAnnotation) {
        if(confList == null){
            return false;
        }

        List<ColumnPermissionVo>  targetList = confList.stream().filter(i->i.getTableName().equalsIgnoreCase(fieldAnnotation.tableName()) && i.getColumnName().equalsIgnoreCase(fieldAnnotation.columnName())).collect(Collectors.toList());

        return targetList.stream().filter(i->i.getReadable()).count() > 0;
    }
}
