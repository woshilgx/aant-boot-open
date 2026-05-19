package vip.angryant.framework.aspectj;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.framework.aspectj.lang.annotation.AngryantDataSource;
import vip.angryant.framework.datasource.DynamicDataSourceContextHolder;

import java.lang.reflect.Method;

/**
 * 多数据源处理
 *
  * @author lgx

 * @date 2020-04-30
 */
@Aspect
@Order(1)
@Component
@Slf4j
public class DataSourceAspect
{

    @Pointcut("@annotation(vip.angryant.framework.aspectj.lang.annotation.AngryantDataSource)"
            + "|| @within(vip.angryant.framework.aspectj.lang.annotation.AngryantDataSource)")
    public void dsPointCut()
    {
        log.info("Entering dsPointCut method");
    }

    @Around("dsPointCut()")
    public Object around(ProceedingJoinPoint point) throws Throwable
    {
        AngryantDataSource dataSource = getDataSource(point);
        if (StringUtils.isNotNull(dataSource))
        {
            DynamicDataSourceContextHolder.setDataSourceType(dataSource.value());
        }

        try
        {
            return point.proceed();
        }
        finally
        {
            // 销毁数据源 在执行方法之后
            DynamicDataSourceContextHolder.clearDataSourceType();
        }
    }

    /**
     * 获取需要切换的数据源
     */
    public AngryantDataSource getDataSource(ProceedingJoinPoint point)
    {
        MethodSignature signature = (MethodSignature) point.getSignature();
        Class<? extends Object> targetClass = point.getTarget().getClass();
        AngryantDataSource targetDataSource = targetClass.getAnnotation(AngryantDataSource.class);
        if (StringUtils.isNotNull(targetDataSource))
        {
            return targetDataSource;
        }
        else
        {
            Method method = signature.getMethod();
            AngryantDataSource dataSource = method.getAnnotation(AngryantDataSource.class);
            return dataSource;
        }
    }
}
