package vip.angryant.framework.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * service基类接口
 *
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年05月11日 15:21:00
 */
public interface IBaseService<T> extends IService<T> {


    Object importData(List list, String eventTitle, String eventCat, String userType, String userId) throws Throwable;

    /**
     * 数据导入
     *
     * @param list
     * @return java.lang.Object
     * @author xhq
     * @date 2021-11-18 11:22
     **/
    Object importData(MultipartFile file, Class<?> entityClass, HttpServletRequest request, String eventCat) throws Throwable;

    /**
     * customer 导入
     *
     * @param file
     * @param entityClass
     * @param request
     * @param eventCat
     * @param customerId
     * @return java.lang.Object
     * @author hqingx@qq.com
     * @date 2022-02-22 22:10
     **/
    Object importData(MultipartFile file, Class<?> entityClass, HttpServletRequest request, String eventCat, String customerId) throws Throwable;


    /**
     * 排序移动，升序排序
     *
     * @param id   需要移动的实体id
     * @param step 移动的步数  负数为向上移动 正数为向下移动
     * @return boolean
     * @author xhq
     * @date 2021-11-18 11:22
     **/
    boolean move(String id, int step) throws NoSuchFieldException, IllegalAccessException;
}
