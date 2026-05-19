package vip.angryant.common.utils.sql;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import net.sf.jsqlparser.JSQLParserException;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.operators.conditional.AndExpression;
import net.sf.jsqlparser.expression.operators.conditional.OrExpression;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.schema.Column;
import net.sf.jsqlparser.schema.Table;
import net.sf.jsqlparser.statement.select.PlainSelect;
import net.sf.jsqlparser.statement.select.Select;
import net.sf.jsqlparser.statement.select.SelectExpressionItem;
import net.sf.jsqlparser.statement.select.SelectItem;
import vip.angryant.common.utils.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * sql操作工具类
 *
 * @author lgx
 * @date 2020-04-30
 */
public class SqlUtil {

    /**
     * 仅支持字母、数字、下划线、空格、逗号（支持多个字段排序）
     */
    public static String SQL_PATTERN = "[a-zA-Z0-9_\\ \\,]+";
    /**
     * 正则表达式
     **/
    private static String reg = "(?:')|(?:--)|(/\\*(?:.|[\\n\\r])*?\\*/)|"
            + "(\\b(select|update|union|and|or|delete|insert|trancate|char|into|substr|ascii|declare|exec|count|master|into|drop|execute)\\b)";
    /**
     * 正则表达式(支持查询)
     **/
    private static String reg1 = "(?:--)|(/\\*(?:.|[\\n\\r])*?\\*/)|"
            + "(\\b(update|delete|insert|trancate|char|into|substr|ascii|declare|exec|count|master|into|drop|execute)\\b)";
    private static Pattern sqlPattern = Pattern.compile(reg, Pattern.CASE_INSENSITIVE);
    private static Pattern sqlPattern1 = Pattern.compile(reg1, Pattern.CASE_INSENSITIVE);

    /**
     * 检查字符，防止注入绕过
     */
    public static String escapeOrderBySql(String value) {
        if (StringUtils.isNotEmpty(value) && !isValidOrderBySql(value)) {
            return StringUtils.EMPTY;
        }
        return value;
    }

    /**
     * 验证 order by 语法是否符合规范
     */
    public static boolean isValidOrderBySql(String value) {
        return value.matches(SQL_PATTERN);
    }


    /**
     * 检查字符，防止sql注入绕过
     *
     * @param sql
     * @return false 非法
     */
    public static boolean checkOrderBySql(String sql) {
        if (StringUtils.isBlank(sql)) {
            return true;
        }
        if (sqlPattern.matcher(sql.toLowerCase()).find()) {
            return false;
        }
        return true;
    }


    /**
     * 只允许查询相关关键字
     *
     * @param sql
     * @return false 非法
     */
    public static boolean checkSql(String sql) {
        if (StringUtils.isBlank(sql)) {
            return false;
        }
        if (sqlPattern1.matcher(sql.toLowerCase()).find()) {
            return false;
        }
        return true;
    }

    /**
     * 添加sql条件
     *
     * @param sql       原sql语句
     * @param selectItemsSql  自定义查询字段 格式：a,b,c 或者带有别名的 表A.a,表B.b
     * @param condition 条件
     * @param andOr     表达式 and/or
     * @return java.lang.String 新sql语句
     * @author xhq
     * @date 2021-07-07 8:51
     **/
    public static String addWhereCondition(String sql,String selectItemsSql, String condition, String andOr) {
        try {
            andOr = StringUtils.isBlank(andOr) ? "and" : andOr;
            Select select = (Select) CCJSqlParserUtil.parse(sql);
            PlainSelect plainSelect = (PlainSelect) select.getSelectBody();

            //有别名的查询语句
            //selectExpressionItems.add(new SelectExpressionItem(new Column(new Table("sys_post"), "post_code")));
            if(StringUtils.isNotBlank(selectItemsSql)){

                List<SelectExpressionItem> selectExpressionItems = new ArrayList<>();

                String[] selectItemsSqlArr = selectItemsSql.split(",");
                SelectItem[] list = new SelectItem[selectItemsSqlArr.length];
                List<SelectItem> newSelectItemList = Lists.newArrayList();
                Map<String,String> onlyItems = Maps.newHashMap();
                for (String items : selectItemsSqlArr){
                    if(StringUtils.isBlank(items)){
                        continue;
                    }
                    //过滤掉因为多个数据权限重复的字段
                    String trimItems = StringUtils.trim(items);
                    String thisItem = onlyItems.get(trimItems);
                    if(StringUtils.isBlank(thisItem)){
                        onlyItems.put(trimItems,items);
                        selectExpressionItems.add(new SelectExpressionItem(new Column(trimItems)));
                    }
                }
                newSelectItemList.addAll(selectExpressionItems);
                plainSelect.setSelectItems(null);
                plainSelect.setSelectItems(newSelectItemList);
            }



            final Expression expression = plainSelect.getWhere();
            final Expression envCondition = CCJSqlParserUtil.parseCondExpression(condition);
            if (expression == null) {
                plainSelect.setWhere(envCondition);
            } else {
                if ("and".equalsIgnoreCase(andOr)) {
                    AndExpression andExpression = new AndExpression(expression, envCondition);
                    plainSelect.setWhere(andExpression);
                } else {
                    OrExpression orExpression = new OrExpression(expression, envCondition);
                    plainSelect.setWhere(orExpression);
                }
            }
            return plainSelect.toString();
        } catch (JSQLParserException e) {
            throw new RuntimeException(e);
        }
    }

    public static void main(String[] args) {
        // System.out.println(StringEscapeUtils.escapeSql("1' or '1' = '1; drop table test"));
        // //1'' or ''1'' = ''1; drop table test
        String str = "select * from  tabel1 where name='1' and (select * from xxx) or ";

        System.out.println(str.substring(0, str.length() - 3));
    }


}
