package vip.angryant.framework.mybatisplus;

import cn.hutool.core.lang.ClassScanner;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.TableFieldInfo;
import com.baomidou.mybatisplus.core.metadata.TableInfo;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.session.SqlSessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import vip.angryant.common.exception.BaseException;
import vip.angryant.framework.mybatisplus.annotation.ListenDelete;
import vip.angryant.framework.mybatisplus.util.EntityAntutoUpdateUtil;
import vip.angryant.framework.mybatisplus.util.EntityAutoDeleteConfig;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年11月11日 17:03:00
 */
@Component
@Slf4j
public class EntityAutoDeleteRunner implements ApplicationRunner {

    @Autowired
    private ApplicationContext applicationContext;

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
            List<TableFieldInfo> fieldInfos = tableInfo.getFieldList().stream().filter(f -> f.getField().getAnnotation(ListenDelete.class) != null).collect(Collectors.toList());
            if (!fieldInfos.isEmpty()) {

                String classTypeName = i.getTypeName();
                BaseMapper baseMapper = null;


                for (TableFieldInfo f1 : fieldInfos) {
                    ListenDelete listen = f1.getField().getAnnotation(ListenDelete.class);
                    Class<?> table = listen.table();

                    TableInfo mainTableInfo = TableInfoHelper.getTableInfo(table);

                    try {
//                        String mapperClassName = classTypeName.replace(".entity.", ".mapper.") + "Mapper";
                        Class<?> mapperClass = listen.mapperClass();
                        baseMapper = (BaseMapper) applicationContext.getBean(mapperClass);
                        applicationContext.getBean(mapperClass);
                    }catch (Exception e){
                        e.printStackTrace();
                        throw new BaseException("自动删除配置失败");
                    }

                    if (mainTableInfo == null) {
                        log.error("自动删除子表配置错误，table={}，foreignKey={}", listen.table(), f1.getColumn());
                        continue;
                    }

                    List<EntityAutoDeleteConfig> configList = EntityAntutoUpdateUtil.delConfig.get(table);
                    if (configList == null) {
                        configList = new ArrayList<>();
                        EntityAntutoUpdateUtil.delConfig.put(table, configList);
                    }

                    EntityAutoDeleteConfig config = new EntityAutoDeleteConfig();
                    config.setBaseMapper(baseMapper);
                    config.setForeignKey(f1.getColumn());
                    configList.add(config);
                }

            }
        }

    }

    public static void main(String[] args) throws ClassNotFoundException {
        String str = "vip.angryant.project.wash.entity.WashShop";
        str = str.replace(".entity.",".mapper.");
        str += "Mapper";

        System.out.println(Class.forName(EntityAutoDeleteRunner.class.getTypeName()));
    }
}
