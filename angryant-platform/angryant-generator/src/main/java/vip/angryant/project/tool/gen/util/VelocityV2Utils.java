package vip.angryant.project.tool.gen.util;

import com.alibaba.fastjson.JSONObject;
import org.apache.velocity.VelocityContext;
import vip.angryant.common.constant.GenConstants;
import vip.angryant.common.utils.DateUtils;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.framework.config.GenConfig;
import vip.angryant.project.tool.gen.entity.GenTable;
import vip.angryant.project.tool.gen.entity.GenTableColumn;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

/**
 * 代码生产V2版本
 * @Author: lgx
 * @Date: 2025-9-12
 */
public class VelocityV2Utils {


    /**
     * 设置模板变量信息
     *
     * @return 模板列表
     */
    public static VelocityContext prepareContext(GenTable genTable) {
        String moduleName = genTable.getModuleName();
        String businessName = genTable.getBusinessName();
        String packageName = genTable.getPackageName();
        String tplCategory = genTable.getTplCategory();
        String functionName = genTable.getFunctionName();

        VelocityContext velocityContext = new VelocityContext();
        velocityContext.put("tplCategory", genTable.getTplCategory());
        velocityContext.put("tableName", genTable.getTableName());
        velocityContext.put("functionName", StringUtils.isNotEmpty(functionName) ? functionName : "【请填写功能名称】");
        velocityContext.put("ClassName", genTable.getClassName());
        velocityContext.put("className", StringUtils.uncapitalize(genTable.getClassName()));
        velocityContext.put("moduleName", genTable.getModuleName());
        velocityContext.put("BusinessName", StringUtils.capitalize(genTable.getBusinessName()));//第一个字母大写
        velocityContext.put("businessName", genTable.getBusinessName());
        velocityContext.put("basePackage", getPackagePrefix(packageName));
        velocityContext.put("packageName", packageName);
        velocityContext.put("author", genTable.getFunctionAuthor());
        velocityContext.put("datetime", DateUtils.getDate());
        velocityContext.put("pkColumn", genTable.getPkColumn());
        velocityContext.put("importList", getImportList(genTable.getColumns()));
        velocityContext.put("permi", genTable.getPermi());
        velocityContext.put("viewName", genTable.getViewName());
        velocityContext.put("apiName", genTable.getApiName());
        velocityContext.put("pageViewPath", genTable.getPageViewPath());          // src前面不要/ 不然生成的路径或有一个空的目录
        velocityContext.put("pageApiPath", genTable.getPageApiPath());
        velocityContext.put("simpleApiPath", getSimpleApiPath(genTable.getPageApiPath()));
        velocityContext.put("simpleViewPath", getSimpleViewPath(genTable.getPageViewPath()));
        velocityContext.put("menuId", genTable.getMenuId());
        velocityContext.put("permissionPrefix", genTable.getPermissionPrefix());
        velocityContext.put("controllerMapping", genTable.getControllerMapping());
        velocityContext.put("columns", genTable.getColumns());
        velocityContext.put("table", genTable);
        if (GenConstants.TPL_TREE.equals(tplCategory)) {
            setTreeVelocityContext(velocityContext, genTable);
        }
        return velocityContext;
    }

    /**
     * 获取简化视图路径
     *
     * @param pageViewPath 完整的页面视图路径
     * @return 移除前缀后的简化视图路径
     */
    public static Object getSimpleViewPath(String pageViewPath) {
        String pageViewsPathPrefix =  GenConfig.getPageViewsPathPrefix();
        // 移除路径前缀，得到简化路径
        String simpleViewPath = pageViewPath.replaceAll(pageViewsPathPrefix+"/","");
        return simpleViewPath;
    }


    /**
     * 获取简化版的API路径
     *
     * @param pageApiPath 完整的页面API路径
     * @return 去除前缀后的简化API路径
     */
    public static String getSimpleApiPath(String pageApiPath) {
        // 获取页面API路径前缀
        String pageApiPathPrefix =  GenConfig.getPageApiPathPrefix();
        // 移除路径前缀，得到简化路径
        String simpleApiPath = pageApiPath.replaceAll(pageApiPathPrefix+"/","");
        return simpleApiPath;
    }


    public static void setTreeVelocityContext(VelocityContext context, GenTable genTable) {
        String options = genTable.getOptions();
        JSONObject paramsObj = JSONObject.parseObject(options);
        String treeCode = paramsObj.getString(GenConstants.TREE_CODE);
        String treeParentCode = paramsObj.getString(GenConstants.TREE_PARENT_CODE);
        String treeName = paramsObj.getString(GenConstants.TREE_NAME);

        context.put("treeCode", StringUtils.toCamelCase(treeCode));
        context.put("treeParentCode", StringUtils.toCamelCase(treeParentCode));
        context.put("treeName", StringUtils.toCamelCase(treeName));
        context.put("expandColumn", getExpandColumn(genTable));
//        if (paramsObj.containsKey(GenConstants.TREE_PARENT_CODE)) {
//            context.put("tree_parent_code", paramsObj.getString(GenConstants.TREE_PARENT_CODE));
//        }
//        if (paramsObj.containsKey(GenConstants.TREE_NAME)) {
//            context.put("tree_name", paramsObj.getString(GenConstants.TREE_NAME));
//        }
    }


    public static String toCamelCase(String name) {
        String camelCaseName = StringUtils.uncapitalize(
                StringUtils.toCamelCase(name)
        );
        return camelCaseName;
    }

    /**
     * 获取模板信息
     *
     * @return 模板列表
     */
    public static List<String> getTemplateList(String genTem, String tplCategory) {
        List<String> templates = new ArrayList<String>();
        templates.add("vm/java/entity." + genTem + ".java.vm");
        templates.add("vm/java/mapper." + genTem + ".java.vm");
        templates.add("vm/java/service." + genTem + ".java.vm");
        templates.add("vm/java/serviceImpl." + genTem + ".java.vm");
        templates.add("vm/java/controller." + genTem + ".java.vm");
        templates.add("vm/xml/mapper." + genTem + ".xml.vm");
        templates.add("vm/sql/sql." + genTem + ".vm");
        templates.add("vm/js/api." + genTem + ".js.vm");
        if (GenConstants.TPL_CRUD.equals(tplCategory)) {
            templates.add("vm/vue/index." + genTem + ".vue.vm");
        } else if (GenConstants.TPL_TREE.equals(tplCategory)) {
            templates.add("vm/vue/index-tree." + genTem + ".vue.vm");
        }
        return templates;
    }

    /**
     * 获取文件名
     */
    public static String getFileName(String template, GenTable genTable) {
        // 文件名称
        String fileName = "";
        // 包路径
        String packageName = genTable.getPackageName();
        // 模块名
        //String moduleName = genTable.getModuleName();
        // 大写类名
        String className = genTable.getClassName();
        // 业务名称
        String businessName = genTable.getBusinessName();
        //api路径
        //String pageApiPath = "src/api/" + genTable.getModuleName();
        String pageApiPath = genTable.getPageApiPath();
        String apiName = genTable.getApiName();
        //页面路径
        //String pageViewPath = "src/views/" + genTable.getModuleName() + "/" + genTable.getBusinessName();
        String pageViewPath = genTable.getPageViewPath();
        //页面名称
        String viewName = genTable.getViewName();

        String javaPath = GenConfig.projectPath + "/" + StringUtils.replace(packageName, ".", "/");
        String mybatisPath = GenConfig.getMybatisPath()  + genTable.getControllerMapping();

        String vuePath = "vue";

        String genTem = "." + genTable.getGenTem();

        if (template.contains("entity" + genTem + ".java.vm")) {
            fileName = StringUtils.format("{}/entity/{}.java", javaPath, className);
        } else if (template.contains("mapper" + genTem + ".java.vm")) {
            fileName = StringUtils.format("{}/mapper/{}Mapper.java", javaPath, className);
        } else if (template.contains("service" + genTem + ".java.vm")) {
            fileName = StringUtils.format("{}/service/I{}Service.java", javaPath, className);
        } else if (template.contains("serviceImpl" + genTem + ".java.vm")) {
            fileName = StringUtils.format("{}/service/impl/{}ServiceImpl.java", javaPath, className);
        } else if (template.contains("controller" + genTem + ".java.vm")) {
            fileName = StringUtils.format("{}/controller/{}Controller.java", javaPath, className);
        } else if (template.contains("mapper" + genTem + ".xml.vm")) {
            fileName = StringUtils.format("{}/{}Mapper.xml", mybatisPath, className);
        } else if (template.contains("sql" + genTem + ".vm")) {
            fileName = businessName + "Menu.sql";
        } else if (template.contains("api" + genTem + ".js.vm")) {
            fileName = StringUtils.format("{}/{}/{}.ts", vuePath, pageApiPath, apiName);
        } else if (template.contains("index" + genTem + ".vue.vm")) {
            fileName = StringUtils.format("{}/{}/{}.vue", vuePath, pageViewPath, viewName);
        } else if (template.contains("index-tree" + genTem + ".vue.vm")) {
            fileName = StringUtils.format("{}/{}/{}.vue", vuePath, pageViewPath, viewName);
        }
        return fileName;
    }

    /**
     * 获取包前缀
     *
     * @param packageName 包名称
     * @return 包前缀名称
     */
    public static String getPackagePrefix(String packageName) {
        int lastIndex = packageName.lastIndexOf(".");
        String basePackage = StringUtils.substring(packageName, 0, lastIndex);
        return basePackage;
    }

    /**
     * 根据列类型获取导入包
     *
     * @param columns 列集合
     * @return 返回需要导入的包列表
     */
    public static HashSet<String> getImportList(List<GenTableColumn> columns) {
        HashSet<String> importList = new HashSet<String>();
        for (GenTableColumn column : columns) {
            if (!column.isSuperColumn() && GenConstants.TYPE_DATE.equals(column.getJavaType())) {
                importList.add("java.util.Date");
            } else if (!column.isSuperColumn() && GenConstants.TYPE_BIGDECIMAL.equals(column.getJavaType())) {
                importList.add("java.math.BigDecimal");
            } else if (!column.isSuperColumn() && GenConstants.TYPE_BOOLEAN.equals(column.getJavaType())) {
                importList.add("java.lang.Boolean");
            }
        }
        return importList;
    }

    /**
     * 获取权限前缀
     *
     * @param moduleName   模块名称
     * @param businessName 业务名称
     * @return 返回权限前缀
     */
    public static String getPermissionPrefix(String moduleName, String businessName) {
        return StringUtils.format("{}:{}", moduleName, businessName);
    }

    /**
     * 获取权限前缀
     *
     * @param permissionPrefix   权限前缀
     * @return 返回权限前缀
     */
    public static String getPermissionPrefix(String permissionPrefix) {
        return permissionPrefix;
    }

    /**
     * 获取树编码
     *
     * @param paramsObj-生成其他选项
     * @return 树编码
     */
    public static String getTreecode(JSONObject paramsObj) {
        if (paramsObj.containsKey(GenConstants.TREE_CODE)) {
            return StringUtils.toCamelCase(paramsObj.getString(GenConstants.TREE_CODE));
        }
        return "";
    }

    /**
     * 获取树父编码
     *
     * @param paramsObj 生成其他选项
     * @return 树父编码
     */
    public static String getTreeParentCode(JSONObject paramsObj) {
        if (paramsObj.containsKey(GenConstants.TREE_PARENT_CODE)) {
            return StringUtils.toCamelCase(paramsObj.getString(GenConstants.TREE_PARENT_CODE));
        }
        return "";
    }

    /**
     * 获取树名称
     *
     * @param paramsObj 生成其他选项
     * @return 树名称
     */
    public static String getTreeName(JSONObject paramsObj) {
        if (paramsObj.containsKey(GenConstants.TREE_NAME)) {
            return StringUtils.toCamelCase(paramsObj.getString(GenConstants.TREE_NAME));
        }
        return "";
    }

    /**
     * 获取需要在哪一列上面显示展开按钮
     *
     * @param genTable 业务表对象
     * @return 展开按钮列序号
     */
    public static int getExpandColumn(GenTable genTable) {
        String options = genTable.getOptions();
        JSONObject paramsObj = JSONObject.parseObject(options);
        String treeName = paramsObj.getString(GenConstants.TREE_NAME);
        int num = 0;
        for (GenTableColumn column : genTable.getColumns()) {
            if (column.isList()) {
                num++;
                String columnName = column.getColumnName();
                if (columnName.equals(treeName)) {
                    break;
                }
            }
        }
        return num;
    }
}
