package vip.angryant.project.system.service.impl;


import cn.hutool.core.util.ClassUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;
import vip.angryant.common.annotation.CheckColumnPermission;
import vip.angryant.common.annotation.ColumnPermissionTable;
import vip.angryant.common.utils.ColumnFilterConfig;
import vip.angryant.common.utils.IColumnPermissionFilllHandler;
import vip.angryant.project.system.service.IColumnPermissionService;
import vip.angryant.project.system.vo.ColumnPermissionVo;

import java.lang.reflect.Field;
import java.util.*;

/**
 * 获取字段权限配置
 *
 * @author xhq
 * @date 2021-04-28 15:57
 **/
@Service
public class ColumnFilterServiceImpl implements IColumnPermissionService {

    private List<ColumnFilterConfig> list;

    @Autowired
    private ApplicationContext applicationContext;

    @Override
    public List<ColumnFilterConfig> getAll() {
        if (list != null) {
            return list;
        }
        try {
            Set<Class<?>> set = ClassUtil.scanPackageByAnnotation("vip.angryant.project", ColumnPermissionTable.class);

            list = new ArrayList<>();
            Iterator<Class<?>> it = set.iterator();

            Map<String, List<ColumnPermissionVo>> config = new HashMap<>();

            while (it.hasNext()) {
                Class<?> clazz = it.next();
                ColumnPermissionTable confAnnotation = clazz.getAnnotation(ColumnPermissionTable.class);
                if (confAnnotation == null) {
                    continue;
                }

                List<ColumnPermissionVo> columnList = null;
                Field[] fields = clazz.getDeclaredFields();


                for (Field field : fields) {
                    CheckColumnPermission annotation = field.getAnnotation(CheckColumnPermission.class);
                    if (annotation == null) {
                        continue;
                    }

                    String tableName = annotation.tableName();
                    String columnName = annotation.columnName();


                    if (!config.containsKey(tableName)) {
                        columnList = new ArrayList<>();
                        config.put(tableName, columnList);
                    } else {
                        columnList = config.get(tableName);
                    }

                    boolean b = columnList.stream().anyMatch(task -> task.getTableName().equalsIgnoreCase(tableName) && task.getColumnName().equalsIgnoreCase(columnName));
                    if (b) {
                        continue;
                    }

                    IColumnPermissionFilllHandler handler = applicationContext.getBean(annotation.fillHandler());

                    ColumnPermissionVo columnFilterVo = new ColumnPermissionVo();
                    columnFilterVo.setColumnName(columnName);
                    columnFilterVo.setTableName(tableName);

                    if (handler != null) {
                        columnFilterVo.setHide(handler.hide());
                    }
                    columnList.add(columnFilterVo);
                }
            }

            config.keySet().forEach(k -> {
                ColumnFilterConfig config1 = new ColumnFilterConfig();
                config1.setTableName(k);
                config1.setColumnList(config.get(k));
                list.add(config1);
            });
            return list;
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("系统异常");
        }
    }

    @Override
    public ColumnPermissionVo get(String tableName, String columnName) {
        for (ColumnFilterConfig conf :
                list) {
            if (!conf.getTableName().equalsIgnoreCase(tableName)) {
                continue;
            }

            for (ColumnPermissionVo column :
                    conf.getColumnList()) {
                if (column.getColumnName().equalsIgnoreCase(columnName)) {
                    return column;
                }
            }
        }
        return null;
    }

}
