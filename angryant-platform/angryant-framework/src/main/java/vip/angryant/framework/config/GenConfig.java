package vip.angryant.framework.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 读取代码生成相关配置
 *
 * @author lgx
 * @date 2020-04-30
 */
@Component
@ConfigurationProperties(prefix = "gen")
public class GenConfig {
    /** 作者 */
    public static String author;

    /** 生成包路径 */
    public static String packageName;

    /** 项目根路径 */
    public static String projectPath;

    /** 生成MyBatis XML 路径 */
    public static String mybatisPath;

    /** 默认生成页面基础路径 */
    public static String pageViewsPathPrefix = "/src/views";



    /** 默认生成ts路径基础路径 */
    public static String pageApiPathPrefix = "/src/api";

    /** 默认生成模版名称 */
    private static String genTem;

    /** ts接口文件通用名称 */
    public static String apiName = "index";

    /** vue页面通用名称 */
    public static String viewName = "index";

    /** 自动去除表前缀，默认是true */
    public static boolean autoRemovePre;

    /** 自动根据表名前缀填充packageName最后一个包名，默认是false */
    public static boolean autoFillLastPackageName;

    /** 表前缀(类名不会包含表前缀) */
    public static String tablePrefix;

    public static String getAuthor() {
        return author;
    }

    /** 默认使用模版 */
    public static String getGenTem() {
        return genTem;
    }

    public void setGenTem(String genTem) {
        GenConfig.genTem = genTem;
    }

    public void setAuthor(String author) {
        GenConfig.author = author;
    }

    public static String getPackageName() {
        return packageName;
    }

    public void setPackageName(String packageName) {
        GenConfig.packageName = packageName;
    }

    public static String getProjectPath() {
        return projectPath;
    }

    public void setProjectPath(String projectPath) {
        GenConfig.projectPath = projectPath;
    }

    public static String getMybatisPath() {
        return mybatisPath;
    }

    public void setMybatisPath(String mybatisPath) {
        GenConfig.mybatisPath = mybatisPath;
    }

    public static String getPageViewsPathPrefix() {
        return pageViewsPathPrefix;
    }

    public void setPageViewsPathPrefix(String pageViewsPathPrefix) {
        GenConfig.pageViewsPathPrefix = pageViewsPathPrefix;
    }

    public static String getPageApiPathPrefix() {
        return pageApiPathPrefix;
    }

    public void setPageApiPathPrefix(String pageApiPathPrefix) {
        GenConfig.pageApiPathPrefix = pageApiPathPrefix;
    }

    public static String getApiName() {
        return apiName;
    }

    public void setApiName(String apiName) {
        GenConfig.apiName = apiName;
    }

    public static String getViewName() {
        return viewName;
    }

    public void setViewName(String viewName) {
        GenConfig.viewName = viewName;
    }

    public static boolean getAutoRemovePre() {
        return autoRemovePre;
    }

    public void setAutoRemovePre(boolean autoRemovePre) {
        GenConfig.autoRemovePre = autoRemovePre;
    }

    public static String getTablePrefix() {
        return tablePrefix;
    }

    public void setTablePrefix(String tablePrefix) {
        GenConfig.tablePrefix = tablePrefix;
    }

    public static boolean getAutoFillLastPackageName() {
        return autoFillLastPackageName;
    }

    public void setAutoFillLastPackageName(boolean autoFillLastPackageName) {
        GenConfig.autoFillLastPackageName = autoFillLastPackageName;
    }
}
