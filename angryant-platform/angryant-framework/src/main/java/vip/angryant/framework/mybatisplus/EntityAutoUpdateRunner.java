package vip.angryant.framework.mybatisplus;

import cn.hutool.core.lang.ClassScanner;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.core.metadata.TableFieldInfo;
import com.baomidou.mybatisplus.core.metadata.TableInfo;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.ApplicationContext;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import vip.angryant.common.exception.BaseException;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.framework.mybatisplus.annotation.Listen;
import vip.angryant.framework.mybatisplus.util.EntityAntutoUpdateUtil;
import vip.angryant.framework.mybatisplus.util.EntityAutoUpdateConfig;
import vip.angryant.project.system.entity.SysUser;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年11月11日 17:03:00
 */
@Component
@Order
@Slf4j
public class EntityAutoUpdateRunner implements ApplicationRunner {

    @Autowired
    private ApplicationContext applicationContext;

    public static void main(String[] args) throws ClassNotFoundException {
        String enClass = SysUser.class.getTypeName();
        String mapperClassName = enClass.replace(".entity.", ".mapper.") + "Mapper";

        Class<?> clazz = Class.forName(mapperClassName);
        System.out.println(mapperClassName);
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        Set<Class<?>> classes = ClassScanner.scanAllPackageByAnnotation("vip.angryant.project", TableName.class);

        if (classes.isEmpty()) {
            return;
        }

        for (Class<?> i : classes) {
            TableInfo tableInfo = TableInfoHelper.getTableInfo(i);

            if (tableInfo == null) {
                continue;
            }
            if (tableInfo.getFieldList() == null) {
                continue;
            }

            // 有注解的属性
            List<TableFieldInfo> fieldInfos = tableInfo.getFieldList().stream().filter(f -> f.getField().getAnnotation(Listen.class) != null).collect(Collectors.toList());
            if (!fieldInfos.isEmpty()) {

                String sqlTem = "update %s set %s=? where %s=?";

                for (TableFieldInfo f1 : fieldInfos) {
                    Listen listen = f1.getField().getAnnotation(Listen.class);
                    Class<?>[] tables = listen.table();
                    String[] columnNames = listen.columnName();
                    String[] foreignKeys = listen.foreignKey();

                    if (tables.length != columnNames.length) {
                        throw new BaseException("@Listen参数错误");
                    }

                    for (int index = 0; index < tables.length; index++) {
                        if (tables.length != foreignKeys.length) {
                            throw new BaseException("@Listen参数错误");
                        }

                        String masterEntityClassName = tables[index].getTypeName();
                        String masterMapperClassName = masterEntityClassName.replace(".entity.", ".mapper.") + "Mapper";

                        String followEntityClassName = i.getTypeName();
                        String followMapperClassName = followEntityClassName.replace(".entity.", ".mapper.") + "Mapper";

                        Class<?> table = tables[index];
                        String columnName = columnNames[index];
                        String foreignKey = foreignKeys[index];

                        TableInfo mainTableInfo = TableInfoHelper.getTableInfo(table);

                        if (mainTableInfo == null) {
                            log.error("自动更新子表配置错误，table={}，columnName={}，foreignKey={}", listen.table(), listen.columnName(), foreignKey);
                            continue;
                        }
                        Optional<TableFieldInfo> mainField = mainTableInfo.getFieldList().stream().filter(i1 -> i1.getColumn().equalsIgnoreCase(columnName)).findAny();

                        if (!mainField.isPresent()) {
                            log.error("自动更新子表配置错误 字段找不到，table={}，columnName={}，foreignKey={}", listen.table(), listen.columnName(), foreignKey);
                            continue;
                        }

                        List<EntityAutoUpdateConfig> configList = EntityAntutoUpdateUtil.config.get(table);
                        if (configList == null) {
                            configList = new ArrayList<>();
                            EntityAntutoUpdateUtil.config.put(table, configList);
                        }

                        Class masterMapperClass = null;
                        Class followMapperClass = null;


                        try {
                            masterMapperClass = Class.forName(masterMapperClassName);
                        } catch (ClassNotFoundException e) {
                            e.printStackTrace();
                            throw new BaseException(StringUtils.format("@Listen 设置的 EntityClass：{}， 和对应的mapperClass：{} 名称规范错误，请检查", masterEntityClassName,masterMapperClassName));
                        }

                        try {
                            followMapperClass = Class.forName(followMapperClassName);
                        } catch (ClassNotFoundException e) {
                            e.printStackTrace();
                            throw new BaseException(StringUtils.format("@Listen 设置的 EntityClass：{}， 和对应的mapperClass：{} 名称规范错误，请检查", followEntityClassName,followMapperClassName));
                        }
                        String sql = String.format(sqlTem, tableInfo.getTableName(), f1.getColumn(), foreignKey);
                        EntityAutoUpdateConfig config = new EntityAutoUpdateConfig();
                        config.setUpdateField(mainField.get().getField());
                        config.setUpdateSql(sql);
                        config.setShowSql(listen.showSql());
                        config.setMasterMapper(masterMapperClass);
                        config.setFollowMapper(followMapperClass);
                        config.setForeignKey(foreignKey);
                        config.setColumnName(columnNames[index]);
                        configList.add(config);
                    }
                }

            }
        }

    }
}
