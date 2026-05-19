package vip.angryant.project.eform.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import vip.angryant.framework.mybatisplus.util.QueryUtil;
import vip.angryant.framework.web.controller.BaseController;
import vip.angryant.framework.web.entity.AjaxResult;
import vip.angryant.framework.web.page.TableDataInfo;
import vip.angryant.project.eform.entity.FormTemplate;
import vip.angryant.project.eform.service.IFormTemplateService;

import java.util.Arrays;

/**
 * 动态表单模板
 *
 * @author xhq
 * @date 2022-12-03
 */
@RestController
@RequestMapping("eform/template")
@Api(value = "动态表单模板API", tags = { "动态表单模板API-通用" })
public class FormTemplateController extends BaseController {
	@Autowired
	private IFormTemplateService formTemplateService;

	/**
	 * 列表
	 */
	@GetMapping("/page")
	@PreAuthorize("@ss.hasPermi('eform:template:list')")
	@ApiOperation("动态表单模板列表")
	@ApiResponse(code=0,message="查询成功",response=FormTemplate.class)
	public TableDataInfo page(FormTemplate entity ){
		QueryWrapper<FormTemplate> queryWrapper = QueryUtil.buildWrapper(entity);
		Page<FormTemplate> page = new Page<>();
//		TableSupport.initRequestPage(DemoResume.class, page);
		IPage<FormTemplate> pages = formTemplateService.page(page, queryWrapper);
		return getDataTable(pages);
	}

	/**
	 * 信息
	 */
	@GetMapping("/info/{id}") 
	@ApiOperation("根据ID获取动态表单模板信息")
	@ApiResponse(code=0,message="查询成功",response=FormTemplate.class)
	public AjaxResult info(@PathVariable("id") String id){
		FormTemplate formTemplate = formTemplateService.getById(id);

		return AjaxResult.success(formTemplate);
	}

	/**
	 *  保存，如果不存在则新增
	 */
	@PostMapping("/save")
	@PreAuthorize("@ss.hasPermi('eform:template:edit')")
	@ApiOperation("保存动态表单模板信息") 
	public AjaxResult save(@RequestBody  FormTemplate entity){
		FormTemplate formTemplate = formTemplateService.saveOrUpdateByTemplateCode(entity);
		return AjaxResult.success(formTemplate);
	}
	
	/**
	 *  发布
	 */
	@PostMapping("/publish")
	@PreAuthorize("@ss.hasPermi('eform:template:publish')")
	@ApiOperation("发布动态表单模板信息") 
	public AjaxResult publish(@RequestBody FormTemplate entity){

//		formTemplateService.publish(entity.getId());

		return AjaxResult.success();
	}


	/**
	 * 删除
	 */
	@PostMapping("/delete")
	@PreAuthorize("@ss.hasPermi('eform:template:delete')")
	@ApiOperation("删除动态表单模板信息") 
	public AjaxResult delete(@RequestBody String[] ids){
		formTemplateService.removeByIds(Arrays.asList(ids));

		return AjaxResult.success();
	}

}
