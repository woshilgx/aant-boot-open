package vip.angryant.framework.web.controller;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import vip.angryant.common.constant.HttpStatus;
import vip.angryant.common.utils.DateUtils;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.common.utils.bean.BeanUtils;
import vip.angryant.common.utils.sql.SqlUtil;
import vip.angryant.framework.web.entity .AjaxResult;
import vip.angryant.framework.web.page.PageVo;
import vip.angryant.framework.web.page.TableDataInfo;
import vip.angryant.framework.web.page.TableSupport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.InitBinder;

import java.beans.PropertyEditorSupport;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * web层通用数据处理
 *
 * @author lgx
 * @date 2020-04-30
 */
public class BaseController {
    protected final Logger logger = LoggerFactory.getLogger(BaseController.class);

    /**
     * 将前台传递过来的日期格式的字符串，自动转化为Date类型
     */
    @InitBinder
    public void initBinder(WebDataBinder binder) {
        // Date 类型转换
        binder.registerCustomEditor(Date.class, new PropertyEditorSupport() {
            @Override
            public void setAsText(String text) {
                setValue(DateUtils.parseDate(text));
            }
        });
    }

    /**
     * 设置请求分页数据
     */
    protected void startPage() {
        PageVo pageVo = TableSupport.buildPageRequest();
        Integer pageNum = pageVo.getPageNum();
        Integer pageSize = pageVo.getPageSize();
        if (StringUtils.isNotNull(pageNum) && StringUtils.isNotNull(pageSize)) {
            String orderBy = SqlUtil.escapeOrderBySql(pageVo.getOrderBy());
            //PageHelper.startPage(pageNum, pageSize, orderBy);
        }
    }

    /**
     * 响应请求分页数据
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    protected TableDataInfo getDataTable(List<?> list) {
        TableDataInfo rspData = new TableDataInfo();
        rspData.setCode(HttpStatus.SUCCESS);
        rspData.setRows(list);
        //rspData.setTotal(new PageInfo(list).getTotal());
        return rspData;
    }

    protected JSONObject getJson(IPage<?> pages) {
        JSONObject rspData = new JSONObject();
        rspData.put("code",200);
        rspData.put("rows",pages.getRecords());
        rspData.put("total",pages.getTotal());
        return rspData;
    }

    /**
     * 响应请求分页数据 (构造返回页面分页模型)  mybatis plus
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    protected TableDataInfo getDataTable(IPage<?> pages) {
        TableDataInfo rspData = new TableDataInfo();
        rspData.setCode(HttpStatus.SUCCESS);
        rspData.setRows(pages.getRecords());
        rspData.setTotal(pages.getTotal());
        return rspData;
    }

    /**
     *
     * @author xhq
     * @date 2021-08-17 21:46
     * @param pages
     * @param clzz

     * @return vip.angryant.framework.web.page.TableDataInfo
     **/
    protected TableDataInfo getDataTable(IPage<?> pages,Class clzz) {
        List list = new ArrayList();
        List ret = pages.getRecords();
        Constructor constructor= null;
        try {
            constructor = clzz.getConstructor();
        } catch (NoSuchMethodException e) {
            e.printStackTrace();
        }
        Constructor finalConstructor = constructor;
        ret.forEach(i->{
            try {
                Object obj = finalConstructor.newInstance();
                BeanUtils.copyProperties(i,obj);
                list.add(obj);
            }  catch (IllegalAccessException e) {
                e.printStackTrace();
            } catch (InstantiationException e) {
                e.printStackTrace();
            } catch (InvocationTargetException e) {
                e.printStackTrace();
            }
        });

        TableDataInfo rspData = new TableDataInfo();
        rspData.setCode(HttpStatus.SUCCESS);
        rspData.setRows(list);
        rspData.setTotal(pages.getTotal());
        return rspData;
    }


    /**
     * 响应返回结果
     *
     * @param rows 影响行数
     * @return 操作结果
     */
    protected AjaxResult toAjax(int rows) {
        return rows > 0 ? AjaxResult.success() : AjaxResult.error();
    }

    protected AjaxResult toAjax(long rows) {
        return rows > 0 ? AjaxResult.success() : AjaxResult.error();
    }

    protected AjaxResult toAjax(boolean rows) {
        return rows ? AjaxResult.success() : AjaxResult.error();
    }
}
