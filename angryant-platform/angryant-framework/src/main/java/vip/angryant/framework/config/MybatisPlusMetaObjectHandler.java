package vip.angryant.framework.config;


import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import org.apache.ibatis.reflection.MetaObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import vip.angryant.common.utils.SecurityUtils;
import vip.angryant.common.utils.StringUtils;

import java.util.Date;

/**
 * 自动填充配置
 * <br/>Author: lgx
 * <br/>date: 2020/5/5
 * <br/>Version: 1.0
 */
@Component
public class MybatisPlusMetaObjectHandler implements MetaObjectHandler {

    protected final Logger logger = LoggerFactory.getLogger(MybatisPlusMetaObjectHandler.class);

    //新增填充
    @Override
    public void insertFill(MetaObject metaObject) {
        //是否开启自动填充
        Boolean openFill = (Boolean) metaObject.getValue("openFill");
        if (false == openFill) {
            return;
        }

        //Object createBy = metaObject.getValue("createBy");
        Object createTime = metaObject.getValue("createTime");
        Object updateTime = metaObject.getValue("updateTime");

        //获取当前登录用户
        try {
            String userId = SecurityUtils.getUserId();
            if (StringUtils.isBlank(userId)) {
                logger.warn(">>>>>>>>>警告：获取不到当前用户信息");
            } else {
                metaObject.setValue("createBy", userId);
                metaObject.setValue("updateBy", userId);
            }
            if (null == createTime) {
                metaObject.setValue("createTime", new Date());
            }
            if (null == updateTime) {
                metaObject.setValue("updateTime", new Date());
            }
        } catch (Exception e) {
            logger.warn(">>>>>>>>>警告：获取不到当前用户信息");
        }


    }

    //更新填充
    @Override
    public void updateFill(MetaObject metaObject) {
        //是否开启自动填充
        Boolean openFill = (Boolean) metaObject.getValue("openFill");
        if (false == openFill) {
            return;
        }

        //Object updateBy = metaObject.getValue("updateBy");
        //Object updateTime = metaObject.getValue("updateTime");

        //获取当前登录用户
        String userId = SecurityUtils.getUserId();
        if (StringUtils.isBlank(userId)) {
            logger.warn(">>>>>>>>>警告：获取不到当前用户信息");
        } else {
            metaObject.setValue("updateBy", userId);
        }
        metaObject.setValue("updateTime", new Date());

    }
}
