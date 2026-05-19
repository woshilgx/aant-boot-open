package vip.angryant.framework.web.page;

import cn.hutool.core.util.ReflectUtil;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jetbrains.annotations.NotNull;
import vip.angryant.common.exception.CustomException;
import vip.angryant.common.utils.BasePageQuery;
import vip.angryant.common.utils.ServletUtils;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.common.utils.sql.SqlUtil;
import vip.angryant.framework.mybatisplus.annotation.Asc;
import vip.angryant.framework.mybatisplus.annotation.Desc;
import vip.angryant.framework.mybatisplus.util.OrderItemUtil;
import vip.angryant.framework.mybatisplus.util.QueryUtil;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 表格数据处理
 *
 * @author lgx
 * @date 2020-04-30
 */
public class TableSupport {
    /**
     * 当前记录起始索引
     */
    public static final String PAGE_NUM = "pageNum";

    /**
     * 每页显示记录数
     */
    public static final String PAGE_SIZE = "pageSize";

    /**
     * 排序列
     */
    public static final String ORDER_BY_COLUMN = "orderByColumn";

    /**
     * 排序的方向 "desc" 或者 "asc".
     */
    public static final String IS_ASC_DESC = "isAscDesc";

    /**
     * 开启默认排序
     */
    public static final boolean OPEN_DEFAULT_ORDER_BY = true;

    /**
     * 默认排序字段(注意第一个字段大写)
     */
    public static final String DEFAULT_ORDER_BY_COLUMN = "UpdateTime";

    /**
     * 封装分页对象
     */
    public static PageVo getPageVo() {
        PageVo pageVo = new PageVo();
        pageVo.setPageNum(ServletUtils.getParameterToInt(PAGE_NUM));
        pageVo.setPageSize(ServletUtils.getParameterToInt(PAGE_SIZE));
        pageVo.setOrderByColumn(ServletUtils.getParameter(ORDER_BY_COLUMN));
        pageVo.setIsAscDesc(ServletUtils.getParameter(IS_ASC_DESC));
        return pageVo;
    }


    /**
     * 封装 mybatis plus 分页对象,默认排序
     * <br/>author: lgx
     * <br/>date: 2020/5/2
     *
     * @param entityClass
     * @param page
     * @return com.baomidou.mybatisplus.extension.plugins.pagination.Page
     */
    public static void initRequestPage(Class<?> entityClass, @NotNull Page<?> page) {
        TableSupport.initRequestPage(entityClass, page, null, null);
    }

    public static Page<?> initRequestPage() {
        Page<?> page = new Page<>();
        PageVo pageVo = TableSupport.buildPageRequest();
        int pageNum = pageVo.getPageNum();
        pageNum = pageNum == 0 ? 1 : pageNum;

        int pageSize = pageVo.getPageSize();
        pageSize = pageSize == 0 ? 10 : pageSize;

        page.setCurrent(pageNum);
        page.setSize(pageSize);
        return page;
    }


    /**
     * 封装 mybatis plus 分页对象,默认排序
     * <br/>author: lgx
     * <br/>date: 2020/5/2
     *
     * @param entityClass
     * @param page
     * @param tableAlias         表别名 默认为空
     * @param openDefaultOrderBy 是否默认开启排序字段
     * @return com.baomidou.mybatisplus.extension.plugins.pagination.Page
     */
    public static void initRequestPage(Class<?> entityClass, @NotNull Page<?> page, String tableAlias, Boolean openDefaultOrderBy) {

        PageVo pageVo = TableSupport.buildPageRequest();
        int pageNum = pageVo.getPageNum();
        pageNum = pageNum == 0 ? 1 : pageNum;

        int pageSize = pageVo.getPageSize();
        pageSize = pageSize == 0 ? 10 : pageSize;

        page.setCurrent(pageNum);
        page.setSize(pageSize);


        //设置默认排序，判断是否有 updateTime 字段，默认按updateTime 倒叙
        if (openDefaultOrderBy == null && StringUtils.isBlank(pageVo.getIsAscDesc())) {
            openDefaultOrderBy = OPEN_DEFAULT_ORDER_BY;
        }
        //点击列表排序
        if (!StringUtils.isBlank(pageVo.getIsAscDesc()) && !StringUtils.isBlank(pageVo.getOrderByColumn())) {
            String ORDER_BY_COLUMN = StringUtils.toUnderScoreCase(pageVo.getOrderByColumn());
            if (StringUtils.isNotBlank(tableAlias)) {
                ORDER_BY_COLUMN = tableAlias + "." + ORDER_BY_COLUMN;
            }
            if ("desc".equals(pageVo.getIsAscDesc())) {
                OrderItem orderItem = OrderItem.desc(ORDER_BY_COLUMN);
                page.getOrders().add(orderItem);
            } else if ("asc".equals(pageVo.getIsAscDesc())) {
                OrderItem orderItem = OrderItem.asc(ORDER_BY_COLUMN);
                page.getOrders().add(orderItem);
            }
        } else if (openDefaultOrderBy != null && true == openDefaultOrderBy) {
            Method method = ReflectUtil.getMethod(entityClass, "get" + DEFAULT_ORDER_BY_COLUMN);
            if (method != null) {
                //进行驼峰转换
                String ORDER_BY_COLUMN = StringUtils.toUnderScoreCase(DEFAULT_ORDER_BY_COLUMN);
                if (StringUtils.isNotBlank(tableAlias)) {
                    ORDER_BY_COLUMN = tableAlias + "." + ORDER_BY_COLUMN;
                }
                OrderItem orderItem = OrderItem.desc(ORDER_BY_COLUMN);
                page.getOrders().add(orderItem);
            }
        }

        for (OrderItem order : page.getOrders()) {
            if(!SqlUtil.checkOrderBySql(order.getColumn())){
                throw new CustomException("非法查询语句");
            }
        }
    }

    public static Page initPage(Page page) {
        PageVo pageVo = TableSupport.buildPageRequest();
        int pageNum = pageVo.getPageNum();
        pageNum = pageNum == 0 ? 1 : pageNum;
        int pageSize = pageVo.getPageSize();
        pageSize = pageSize == 0 ? 10 : pageSize;

        page.setCurrent(pageNum);
        page.setSize(pageSize);

        return page;
    }

    public static PageVo buildPageRequest() {
        return getPageVo();
    }


    /**
     * @param basePageQuery
     * @param tableAlias         表别名
     * @param openDefaultOrderBy 是否开启默认的排序
     * @return com.baomidou.mybatisplus.extension.plugins.pagination.Page<T>
     * @author hqingx@qq.com
     * @date 2022-04-28 16:13
     **/
    public static <T> Page<T> initRequestPage(BasePageQuery basePageQuery, String tableAlias, Boolean openDefaultOrderBy) {
        Page<T> page = new Page<>();
        if (basePageQuery != null) {
            page.setSize(basePageQuery.getPageSize() == null ? 10 : basePageQuery.getPageSize());
            page.setCurrent(basePageQuery.getPageNum() == null ? 1 : basePageQuery.getPageNum());
        } else {
            page.setSize(10);
            page.setCurrent(1);
        }

        PageVo pageVo = TableSupport.buildPageRequest();

        List<Field> fields = QueryUtil.getAllFields(basePageQuery.getClass(), new ArrayList<>());
        List<OrderItemUtil> orderItems = new ArrayList();

        //点击列表排序
        if (!StringUtils.isBlank(pageVo.getIsAscDesc()) && !StringUtils.isBlank(pageVo.getOrderByColumn())) {
            String ORDER_BY_COLUMN = StringUtils.toUnderScoreCase(pageVo.getOrderByColumn());
            if (StringUtils.isNotBlank(tableAlias)) {
                ORDER_BY_COLUMN = tableAlias + "." + ORDER_BY_COLUMN;
            }

            if ("desc".equals(pageVo.getIsAscDesc())) {
                OrderItem orderItem = OrderItem.desc(ORDER_BY_COLUMN);
                page.getOrders().add(orderItem);
            } else if ("asc".equals(pageVo.getIsAscDesc())) {
                OrderItem orderItem = OrderItem.asc(ORDER_BY_COLUMN);
                page.getOrders().add(orderItem);
            }
        } else if (StringUtils.isNotBlank(basePageQuery.getProp()) && StringUtils.isNotBlank(basePageQuery.getOrder())) {
            if (basePageQuery.getOrder().equalsIgnoreCase("asc") || "ascending".equalsIgnoreCase(basePageQuery.getOrder())) {
                page.addOrder(OrderItem.asc(StringUtils.toUnderScoreCase(basePageQuery.getProp())));
            } else {
                page.addOrder(OrderItem.desc(StringUtils.toUnderScoreCase(basePageQuery.getProp())));
            }

            for (OrderItem order : page.getOrders()) {
                if(!SqlUtil.checkOrderBySql(order.getColumn())){
                    throw new CustomException("非法查询语句");
                }
            }


            return page;
        }
        for (Field field : fields) {
            Desc desc = field.getAnnotation(Desc.class);
            if (desc != null) {
                String propName = StringUtils.isNotBlank(desc.propName()) ? desc.propName() : StringUtils.toUnderScoreCase(field.getName());
                orderItems.add(OrderItemUtil.builder().order(desc.order()).orderItem(OrderItem.desc(propName)).build());
                continue;
            }

            Asc asc = field.getAnnotation(Asc.class);
            if (asc != null) {
                String propName = StringUtils.isNotBlank(asc.propName()) ? asc.propName() : StringUtils.toUnderScoreCase(field.getName());
                orderItems.add(OrderItemUtil.builder().order(asc.order()).orderItem(OrderItem.desc(propName)).build());
                continue;
            }

        }

        if (orderItems.isEmpty() && openDefaultOrderBy) {
            if (StringUtils.isNotBlank(tableAlias)) {
                page.getOrders().add(OrderItem.desc(tableAlias + "." + "update_time"));
            } else {
                page.getOrders().add(OrderItem.desc("update_time"));
            }
        } else {
            orderItems.sort(Comparator.comparingInt(OrderItemUtil::getOrder));

            orderItems.forEach(i -> {
                page.getOrders().add(i.getOrderItem());
            });
        }
        for (OrderItem order : page.getOrders()) {
            if(!SqlUtil.checkOrderBySql(order.getColumn())){
                throw new CustomException("非法查询语句");
            }
        }

        return page;
    }

    /**
     * @param basePageQuery
     * @param tableAlias
     * @return com.baomidou.mybatisplus.extension.plugins.pagination.Page<T>
     * @author hqingx@qq.com
     * @date 2022-03-10 15:10
     **/
    public static <T> Page<T> initRequestPage(BasePageQuery basePageQuery, String tableAlias) {
        return initRequestPage(basePageQuery, tableAlias, true);
    }

    /**
     * 初始化page
     *
     * @param basePageQuery
     * @return com.baomidou.mybatisplus.extension.plugins.pagination.Page<T>
     * @author hqingx@qq.com
     * @date 2022-04-28 16:10
     **/
    public static <T> Page<T> initRequestPage(BasePageQuery basePageQuery) {
        return initRequestPage(basePageQuery, "");
    }

    /**
     * 初始化page
     *
     * @param basePageQuery
     * @param openDefaultOrderBy
     * @return com.baomidou.mybatisplus.extension.plugins.pagination.Page<T>
     * @author hqingx@qq.com
     * @date 2022-04-28 16:10
     **/
    public static <T> Page<T> initRequestPage(BasePageQuery basePageQuery, Boolean openDefaultOrderBy) {
        return initRequestPage(basePageQuery, "", openDefaultOrderBy);
    }


    public static void main(String[] agr) {
        // Method method = ReflectUtil.getMethod(SysJobLog.class, "getUpdateTime");
        //TableSupport.OPEN_DEFAULT_ORDER_BY = false;
        //System.out.println(TableSupport.OPEN_DEFAULT_ORDER_BY);
        System.out.println(StringUtils.toUnderScoreCase(DEFAULT_ORDER_BY_COLUMN));
    }
}
