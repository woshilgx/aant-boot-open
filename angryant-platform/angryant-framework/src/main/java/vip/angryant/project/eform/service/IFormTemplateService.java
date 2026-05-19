package vip.angryant.project.eform.service;

import com.baomidou.mybatisplus.extension.service.IService;
import vip.angryant.project.eform.entity.FormTemplate;


/**
 * 动态表单模板
 *
 * @author xhq
 * @date 2022-12-03
 */
public interface IFormTemplateService extends IService<FormTemplate> {


    FormTemplate saveOrUpdateByTemplateCode(FormTemplate entity);
}

