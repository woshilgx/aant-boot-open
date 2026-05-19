package vip.angryant.project.eform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import vip.angryant.common.exception.BaseException;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.framework.service.impl.BaseServiceImpl;
import vip.angryant.project.eform.annotation.Eform;
import vip.angryant.project.eform.entity.FormData;
import vip.angryant.project.eform.entity.FormTemplate;
import vip.angryant.project.eform.mapper.FormDataMapper;
import vip.angryant.project.eform.mapper.FormTemplateMapper;
import vip.angryant.project.eform.service.IFormDataService;

import java.util.Map;
import java.util.Set;

/**
 * 1：搜索条件（搜索逻辑 eq，between，like ，left like ，right like ，）
 * 2：统计
 * 3：
 * @param <M>
 * @param <T>
 */
public class FormDataServiceImpl<M extends FormDataMapper<T>, T extends FormData>  extends BaseServiceImpl<M, T> implements IFormDataService<T> {


	@Autowired
	private FormTemplateMapper formTemplateMapper;

	@Override
	public IPage<T> page(Map<String, Object> params, Page<T> page) {

		// 拿到表单的配置 根据字段key的逻辑添加条件
		Eform eform = this.entityClass.getAnnotation(Eform.class);
		if (eform == null){
			throw new BaseException("实体类没有Eform注解");
		}

		String formName = eform.formName();
		LambdaQueryWrapper<FormTemplate> ew = new LambdaQueryWrapper<>();
		ew.eq(FormTemplate::getId,formName);
		FormTemplate formTemplate = formTemplateMapper.selectOne(ew);
		if (formTemplate == null){
			throw new BaseException("表单配置不存在");
		}



		QueryWrapper queryWrapper = new QueryWrapper();
		if(params != null && !params.isEmpty()) {
			Set<Map.Entry<String, Object>> es = params.entrySet();
			for(Map.Entry<String, Object> e : es) {
				String key = e.getKey();

				if(key.endsWith("_label") || key.equals("code")) continue ;

				Object value = e.getValue();
				//query.like(StringUtils.isNotBlank(key) && StringUtils.isNotBlank(value.toString()), "json_extract(form_data)   " + "'" + key + "'" , value);
				queryWrapper.apply(StringUtils.isNotBlank(key) && StringUtils.isNotBlank(value.toString()), "json_extract(form_data , {0}) like concat('%' , {1} , '%')", "$." + key , value);
			}
		}
		return null;
	}
}
