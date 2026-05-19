package vip.angryant.project.eform.entity;

import javax.validation.constraints.Max;
import javax.validation.constraints.NotBlank;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.extension.handlers.FastjsonTypeHandler;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import vip.angryant.common.validator.group.AddGroup;
import vip.angryant.common.validator.group.UpdateGroup;
import vip.angryant.framework.web.entity.BaseEntity;

/**
 * 表单填写数据
 * 
 * @author  xhq
 * @date 2022-12-03
 */ 
@ApiModel("表单填写数据")
@Data
public class FormData extends BaseEntity {
	/**
	 * ID
	 */
	@NotBlank(message="ID不能为空", groups = {UpdateGroup.class})
	@TableId(type=IdType.ASSIGN_UUID)
	@TableField("id")
	@ApiModelProperty("ID")
	private String id;
	/**
	 * 填写数据
	 */
	@TableField(value="form_data",typeHandler= FastjsonTypeHandler.class  )
	@ApiModelProperty("填写数据")
	private JSONObject formData;
 
	/**
	 * 模板code
	 */
	@TableField("form_code")
	@ApiModelProperty("模板code")
	@NotBlank(message="模板code不能为空", groups = {AddGroup.class, UpdateGroup.class})
	@Max(value = 20,message = "模板code最大长度为20")
	private String formCode;
	/**
	 * 模板ID
	 */
	@TableField("form_id") 
	@ApiModelProperty("模板ID")
	@NotBlank(message="模板ID不能为空", groups = {AddGroup.class, UpdateGroup.class})
	@Max(value = 32,message = "模板ID最大长度为32")
	private String formId;


}
