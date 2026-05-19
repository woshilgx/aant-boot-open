package vip.angryant.framework.tenant;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.core.Ordered;
import vip.angryant.common.exception.CustomException;
import vip.angryant.common.utils.PropertiesUtil;
import vip.angryant.framework.datasource.DynamicDataSourceContextHolder;
import vip.angryant.project.system.entity.SysTenant;
import vip.angryant.project.system.service.ISysTenantService;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
public class TenantInitializationListener implements ApplicationListener<ContextRefreshedEvent>, BeanPostProcessor, Ordered {
    private List<SysTenant> sysTenantList;


    private List<InitMethod> target = new ArrayList<>();


    @Autowired
    private ApplicationContext applicationContext;



    @Override
    public Object postProcessBeforeInitialization(Object bean, String beanName) throws BeansException {
        Class<?> beanClass = bean.getClass();
        Method[] methods = beanClass.getMethods();
        List<Method> methodList = Arrays.asList(methods);
        methodList = methodList.stream().filter(i -> {
            InitData initData = i.getAnnotation(InitData.class);
            return initData != null;
        }).collect(Collectors.toList());


        if (beanClass.getSuperclass() != null) {
            beanClass = beanClass.getSuperclass();
            methods = beanClass.getMethods();
            List<Method> superMethodList = Arrays.asList(methods);
            methodList.addAll(superMethodList.stream().filter(i -> {
                InitData initData = i.getAnnotation(InitData.class);
                return initData != null;
            }).collect(Collectors.toList()));
        }

        if (methodList.isEmpty()) {
            return bean;
        }
        for (Method m : methodList) {
            InitData initData = m.getAnnotation(InitData.class);
            InitMethod initMethod = new InitMethod();
            initMethod.setMethod(m);
            initMethod.setSort(initData.sort());
            initMethod.setObject(bean);
            initMethod.setTenant(initData.tenant());
            target.add(initMethod);
        }

        return bean;
    }

    @Override
    public void onApplicationEvent(ContextRefreshedEvent event) {
        Boolean flag = PropertiesUtil.get("angryant.tenant.open", Boolean.class, false);
        List<InitMethod> sortedInitMethods = target.stream()
                .sorted(Comparator.comparingInt(InitMethod::getSort).reversed())
                .collect(Collectors.toList());

        ISysTenantService sysTenantService = applicationContext.getBean(ISysTenantService.class);
        if(flag){
            sysTenantService.init();
        }
        for (InitMethod initMethod : sortedInitMethods) {

            Object bean = initMethod.getObject();
            Method method = initMethod.getMethod();
            if (flag && initMethod.isTenant()) {
                if (sysTenantList == null) {
                    sysTenantList = sysTenantService.getTenantList();
                }
                for (SysTenant tenant : sysTenantList) {
                    DynamicDataSourceContextHolder.setDataSourceType(tenant.getTenantCode());
                    try {
                        try {
                            method.invoke(bean);
                        } catch (Exception e) {
                            e.printStackTrace();
                            log.error("租户初始化数据失败，租户：{}，初始化bean:{}，方法：{},异常：{}", tenant.getTenantName(), bean.getClass().getName(), method.getName(),e.getMessage());
                            throw new CustomException("租户初始化数据失败");
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    } finally {
                        DynamicDataSourceContextHolder.clearDataSourceType();
                    }
                }
            } else {
                try {
                    method.invoke(bean);
                } catch (Exception e) {
                    log.error("初始化数据失败，初始化bean:{}，方法：{}，错误信息：{}", bean.getClass().getName(), method.getName(),e.getMessage());
                    throw new CustomException("初始化数据失败",e);
                }
            }
        }
    }

    @Override
    public int getOrder() {
        return Integer.MIN_VALUE;
    }

    @Data
    static class InitMethod {
        private Object object;
        private Method method;
        private boolean tenant;
        private int sort;
    }
}
