package vip.angryant.framework.datasource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import vip.angryant.common.utils.StringUtils;

import java.util.Stack;

/**
 * 数据源切换处理
 *
 * @author lgx
 * @date 2020-04-30
 */
public class DynamicDataSourceContextHolder {
    public static final Logger log = LoggerFactory.getLogger(DynamicDataSourceContextHolder.class);

    private static final String TENANT_KEY = "tenant";

    /**
     * 使用ThreadLocal维护变量，ThreadLocal为每个使用该变量的线程提供独立的变量副本，
     * 所以每一个线程都可以独立地改变自己的副本，而不会影响其它线程所对应的副本。
     */
    private static final ThreadLocal<Stack<String>> CONTEXT_HOLDER = new ThreadLocal<>();

    /**
     * 设置数据源的变量
     */
    public static void setDataSourceType(String dsType) {
        Stack<String> strings = CONTEXT_HOLDER.get();
        if (strings == null) {
            strings = new Stack<>();
        }
        MDC.put(TENANT_KEY, dsType);
        strings.add(dsType);
        log.debug("切换到{}数据源,当前线程：{}", dsType, Thread.currentThread().getName());
        CONTEXT_HOLDER.set(strings);
    }

    /**
     * 获得数据源的变量
     */
    public static String getDataSourceType() {
        Stack<String> strings = CONTEXT_HOLDER.get();
        if (strings == null || strings.isEmpty()) {
            // 非租户模式的时候 可能没有设置数据源
            return "master";
        }
        return strings.get(strings.size() - 1);
    }



    /**
     * 清空数据源变量
     */
    public static void clearDataSourceType() {
        log.debug("清理数据源,当前线程：{}", Thread.currentThread().getName());
        Stack<String> strings = CONTEXT_HOLDER.get();
        if (strings != null) {
            strings.pop();
            if (strings.isEmpty()) {
                CONTEXT_HOLDER.remove();
            }
        }
        MDC.remove(TENANT_KEY);
    }
}
