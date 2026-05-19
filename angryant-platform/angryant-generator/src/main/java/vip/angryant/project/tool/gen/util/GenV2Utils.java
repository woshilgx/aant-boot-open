package vip.angryant.project.tool.gen.util;

import org.apache.commons.lang3.RegExUtils;
import vip.angryant.common.constant.GenConstants;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.framework.config.GenConfig;
import vip.angryant.project.tool.gen.entity.GenTable;
import vip.angryant.project.tool.gen.entity.GenTableColumn;

import java.util.Arrays;

/**
 * 代码生成器 工具类
 *
  * @author lgx

 * @date 2020-04-30
 */
public class GenV2Utils
{
    /**
     * 初始化表信息
     */
    public static void initTable(GenTable genTable, String operName)
    {
        genTable.setGenTem(GenConfig.getGenTem());
        genTable.setClassName(convertClassName(genTable.getTableName()));
        genTable.setPackageName(getPackageName(genTable));
        genTable.setBusinessName(getBusinessName(genTable.getTableName()));
        genTable.setFunctionName(replaceText(genTable.getTableComment()));
        genTable.setFunctionAuthor(GenConfig.getAuthor());
        genTable.setCreateBy(operName);

        genTable.setPageViewPath(getPageViewPath(genTable));
        genTable.setPageApiPath(getPageApiPath(genTable));

        genTable.setControllerMapping(getControllerMapping(genTable));
        genTable.setPermissionPrefix(getPermissionPrefix(genTable));
        genTable.setViewName(GenConfig.getViewName());
        genTable.setApiName(GenConfig.getApiName());
        genTable.setPageViewPath(getPageViewPath(genTable));
        genTable.setPageApiPath(getPageApiPath(genTable));


        genTable.setModuleName(getModuleName(genTable.getPackageName()));//废除
    }


    /**
     * 初始化列属性字段
     */
    public static void initColumnField(GenTableColumn column, GenTable table)
    {
        String dataType = getDbType(column.getColumnType());
        String columnName = column.getColumnName();
        column.setTableId(table.getTableId());
        column.setCreateBy(table.getCreateBy());
        // 设置java字段名
        column.setJavaField(StringUtils.toCamelCase(columnName));
        column.setRowType("12");
        if (arraysContains(GenConstants.COLUMNTYPE_STR, dataType))
        {
            column.setJavaType(GenConstants.TYPE_STRING);
            // 字符串长度超过225设置为文本域
            Integer columnLength = getColumnLength(column.getColumnType());
            column.setColumnLength(columnLength);
            String htmlType = columnLength >= 225 ? GenConstants.HTML_TEXTAREA : GenConstants.HTML_INPUT;
            column.setHtmlType(htmlType);
            column.setRowType( columnLength >= 225 ? "24" : "12" );
        }
        else if (arraysContains(GenConstants.COLUMNTYPE_TIME, dataType))
        {
            column.setJavaType(GenConstants.TYPE_DATE);
            column.setHtmlType(GenConstants.HTML_DATETIME);
        }
        else if (arraysContains(GenConstants.COLUMNTYPE_BIT, dataType))
        {
            column.setJavaType(GenConstants.TYPE_BOOLEAN);
            column.setHtmlType(GenConstants.HTML_CHECKBOX);
        }
        else if (arraysContains(GenConstants.COLUMNTYPE_NUMBER, dataType))
        {
            column.setHtmlType(GenConstants.HTML_INPUT);

            // 如果是浮点型
            String[] str = StringUtils.split(StringUtils.substringBetween(column.getColumnType(), "(", ")"), ",");
            if (str != null && str.length == 2 && Integer.parseInt(str[1]) > 0)
            {
                column.setJavaType(GenConstants.TYPE_DOUBLE);
            }
            // 如果是整形
            else if (str != null && str.length == 1 && Integer.parseInt(str[0]) <= 10)
            {
                column.setJavaType(GenConstants.TYPE_INTEGER);
            }
            // 长整形
            else
            {
                column.setJavaType(GenConstants.TYPE_LONG);
            }
        }

        // 插入字段（默认所有字段都需要插入）
        column.setIsInsert(GenConstants.REQUIRE);

        // 编辑字段
        if (!arraysContains(GenConstants.COLUMNNAME_NOT_EDIT, columnName) && !column.isPk())
        {
            column.setIsEdit(GenConstants.REQUIRE);
        }
        // 列表字段
        if (!arraysContains(GenConstants.COLUMNNAME_NOT_LIST, columnName) && !column.isPk())
        {
            column.setIsList(GenConstants.REQUIRE);
        }
        // 查询字段
        if (!arraysContains(GenConstants.COLUMNNAME_NOT_QUERY, columnName) && !column.isPk())
        {
            column.setIsQuery(GenConstants.REQUIRE);
        }

        // 查询字段类型
        if (StringUtils.endsWithIgnoreCase(columnName, "name"))
        {
            column.setQueryType(GenConstants.QUERY_LIKE);
        }
        // 状态字段设置单选框
        if (StringUtils.endsWithIgnoreCase(columnName, "status"))
        {
            column.setHtmlType(GenConstants.HTML_RADIO);
        }
        // 类型&性别字段设置下拉框
        else if (StringUtils.endsWithIgnoreCase(columnName, "type")
                || StringUtils.endsWithIgnoreCase(columnName, "sex"))
        {
            column.setHtmlType(GenConstants.HTML_SELECT);
        }
    }


    /**
     * 获取控制器映射路径
     *
     * @param genTable 生成表对象，用于获取包名信息
     * @return 控制器映射路径，格式为"/包名路径"，其中包名中的点号被替换为斜杠
     */
    public static String getControllerMapping(GenTable genTable) {
         String packageName = GenV2Utils.dealTableName(genTable);
        // 将包名中的点号替换为斜杠，构建控制器映射路径
        String controllerMapping = "/" + packageName.replaceAll("\\.", "/");
        return controllerMapping;
    }


    /**
     * 获取权限前缀
     *
     * @param genTable 生成表对象，用于获取包名信息
     * @return 返回处理后的权限前缀字符串，将包名中的点号替换为冒号
     */
    public static String getPermissionPrefix(GenTable genTable) {
        String packageName = GenV2Utils.dealTableName(genTable);
        // 将包名中的点号替换为斜杠，构建控制器映射路径
        String permissionPrefix =  packageName.replaceAll("\\.", ":");
        return permissionPrefix;
    }



    /**
     * 校验数组是否包含指定值
     *
     * @param arr 数组
     * @param targetValue 值
     * @return 是否包含
     */
    public static boolean arraysContains(String[] arr, String targetValue)
    {
        return Arrays.asList(arr).contains(targetValue);
    }

    /**
     * 获取模块名称
     *
     * @param genTable 表信息
     * @return 模块名
     */
    public static String getPackageName(GenTable genTable) {
        String packageName = GenConfig.getPackageName();
        if (GenConfig.getAutoFillLastPackageName()) {
            packageName = packageName + "." + GenV2Utils.dealTableName(genTable);
        }
        return packageName;
    }

    /**
     * 处理表名，将其转换为包名格式
     *
     * @param genTable 包含表名信息的GenTable对象
     * @return 转换后的包名字符串，格式为"子包名.类名"，其中类名采用驼峰命名法
     */
    public static String dealTableName(GenTable  genTable)
    {
        String packageName = "";
        String[] tableParts = genTable.getTableName().split("_");
        if (tableParts.length > 0) {
            // 添加第一部分作为子包名
            packageName = tableParts[0].toLowerCase();
            // 处理剩余部分，拼接成驼峰格式
            if (tableParts.length > 1) {
                StringBuilder classNameBuilder = new StringBuilder();
                for (int i = 1; i < tableParts.length; i++) {
                    if (tableParts[i].isEmpty()) {
                        continue; // 跳过空的部分
                    }
                    if (i == 1) {
                        // 第一个保留部分保持原样（首字母小写）
                        classNameBuilder.append(tableParts[i]);
                    } else {
                        // 后续部分首字母大写
                        String part = tableParts[i];
                        classNameBuilder.append(Character.toUpperCase(part.charAt(0)))
                                .append(part.length() > 1 ? part.substring(1) : "");
                    }
                }
                // 将类名部分添加到包名中
                packageName = packageName + "." + classNameBuilder.toString();
            }
        }

        return packageName;
    }


    /**
     * 获取模块名
     *
     * @param packageName 包名
     * @return 模块名
     */
    public static String getModuleName(String packageName)
    {
        int lastIndex = packageName.lastIndexOf(".");
        int nameLength = packageName.length();
        String moduleName = StringUtils.substring(packageName, lastIndex + 1, nameLength);
        return moduleName;
    }

    /**
     * 获取PageViewPath
     *
     * @param genTable 表信息
     * @return 模块名
     */
    public static String getPageViewPath(GenTable genTable){
        String vueViewsPath = GenConfig.getPageViewsPathPrefix();
        if(GenConfig.getAutoFillLastPackageName()){
            String packageName = GenV2Utils.dealTableName(genTable);
            String path = "/" + packageName.replaceAll("\\.", "/");
            vueViewsPath = vueViewsPath + path;
        }
        return vueViewsPath;
    }

    /**
     * 获取ApiPath
     *
     * @param genTable 表信息
     * @return 模块名
     */
    public static String getPageApiPath(GenTable genTable){
        String vueApiPath = GenConfig.getPageApiPathPrefix();
        if(GenConfig.getAutoFillLastPackageName()){
            String packageName = GenV2Utils.dealTableName(genTable);
            String path = "/" + packageName.replaceAll("\\.", "/");
            vueApiPath = vueApiPath + path;
        }
        return vueApiPath;
    }


    /**
     * 获取业务名
     * 将表名按下划线分割，去掉第一部分，并将剩余部分拼接成驼峰命名格式
     *
     * @param tableName 表名
     * @return 业务名
     */
    public static String getBusinessName(String tableName) {
        if (tableName == null || tableName.isEmpty()) {
            return "";
        }

        // 按"_"分割字符串
        String[] parts = tableName.split("_");

        // 如果分割后只有一个部分或没有部分，返回空字符串
        if (parts.length <= 1) {
            return "";
        }

        // 跳过第一个部分，处理剩余部分
        StringBuilder result = new StringBuilder();
        for (int i = 1; i < parts.length; i++) {
            if (parts[i].isEmpty()) {
                continue; // 跳过空的部分
            }

            if (i == 1) {
                // 第一个保留部分保持原样（首字母小写）
                result.append(parts[i]);
            } else {
                // 后续部分首字母大写
                result.append(Character.toUpperCase(parts[i].charAt(0)))
                        .append(parts[i].length() > 1 ? parts[i].substring(1) : "");
            }
        }

        return result.toString();
    }

    /**
     * 表名转换成Java类名
     *
     * @param tableName 表名称
     * @return 类名
     */
    public static String convertClassName(String tableName)
    {
        boolean autoRemovePre = GenConfig.getAutoRemovePre();
        String tablePrefix = GenConfig.getTablePrefix();
        if (autoRemovePre && StringUtils.isNotEmpty(tablePrefix))
        {
            String[] searchList = StringUtils.split(tablePrefix, ",");
            tableName = replaceFirst(tableName, searchList);
        }
        return StringUtils.convertToCamelCase(tableName);
    }

    /**
     * 批量替换前缀
     *
     * @param replacementm 替换值
     * @param searchList 替换列表
     * @return
     */
    public static String replaceFirst(String replacementm, String[] searchList)
    {
        String text = replacementm;
        for (String searchString : searchList)
        {
            if (replacementm.startsWith(searchString))
            {
                text = replacementm.replaceFirst(searchString, "");
                break;
            }
        }
        return text;
    }

    /**
     * 关键字替换
     *
     * @param text 需要被替换的名字
     * @return 替换后的名字@
     */
    public static String replaceText(String text)
    {
        return RegExUtils.replaceAll(text, "(?:表|若依)", "");
    }

    /**
     * 获取数据库类型字段
     *
     * @param columnType 列类型
     * @return 截取后的列类型
     */
    public static String getDbType(String columnType)
    {
        if (StringUtils.indexOf(columnType, "(") > 0)
        {
            return StringUtils.substringBefore(columnType, "(");
        }
        else
        {
            return columnType;
        }
    }

    /**
     * 获取字段长度
     *
     * @param columnType 列类型
     * @return 截取后的列类型
     */
    public static Integer getColumnLength(String columnType)
    {
        if (StringUtils.indexOf(columnType, "(") > 0)
        {
            String length = StringUtils.substringBetween(columnType, "(", ")");
            return Integer.valueOf(length);
        }
        else
        {
            return 0;
        }
    }
}
