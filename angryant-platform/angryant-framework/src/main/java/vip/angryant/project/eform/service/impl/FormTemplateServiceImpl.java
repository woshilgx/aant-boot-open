package vip.angryant.project.eform.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.angryant.common.utils.IdUtils;
import vip.angryant.framework.service.impl.BaseServiceImpl;
import vip.angryant.project.eform.entity.FormTemplate;
import vip.angryant.project.eform.mapper.FormTemplateMapper;
import vip.angryant.project.eform.service.IFormTemplateService;


@Service
public class FormTemplateServiceImpl extends BaseServiceImpl<FormTemplateMapper, FormTemplate> implements IFormTemplateService {

    @Override
    @Transactional
    public FormTemplate saveOrUpdateByTemplateCode(FormTemplate entity) {
        boolean ret = this.updateById(entity);
        if (!ret){
            this.save(entity);
        }
        return entity;
    }
}
