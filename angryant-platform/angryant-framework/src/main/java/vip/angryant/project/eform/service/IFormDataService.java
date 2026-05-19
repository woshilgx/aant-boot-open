package vip.angryant.project.eform.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import vip.angryant.framework.service.IBaseService;
import vip.angryant.project.eform.entity.FormData;

import java.util.Map;


/**
 * 表单填写数据
 *
 * @author xhq
 * @date 2022-12-03
 */
public interface IFormDataService<T extends FormData> extends IBaseService<T> {
    IPage<T> page(Map<String,Object> query, Page<T>page);
}

