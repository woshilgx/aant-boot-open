package vip.angryant.project.eform.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import vip.angryant.common.validator.group.AddGroup;
import vip.angryant.common.validator.group.UpdateGroup;
import vip.angryant.framework.mybatisplus.annotation.Unique;
import vip.angryant.framework.web.entity.BaseEntity;
import vip.angryant.project.eform.mapper.FormTemplateMapper;

import javax.validation.constraints.Max;
import javax.validation.constraints.NotBlank;

/**
 * 动态表单模板
 *
 * @author xhq
 * @date 2022-12-03
 */
@ApiModel("动态表单模板")
@Data
@TableName("eform_template")
public class FormTemplate extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @NotBlank(message = "ID不能为空", groups = {UpdateGroup.class})
    @TableId(type = IdType.ASSIGN_UUID)
    @TableField("id")
    @ApiModelProperty("ID")
    private String id;

    /**
     * 模板名称
     */
    @ApiModelProperty("模板名称")
    @NotBlank(message = "模板名称不能为空", groups = {AddGroup.class, UpdateGroup.class})
    @Max(value = 200, message = "模板名称最大长度为200")
    private String templateName;
    /**
     * 模板数据json
     */
    @TableField("template_data")
    @ApiModelProperty("模板数据json")
    @NotBlank(message = "模板数据json不能为空", groups = {AddGroup.class, UpdateGroup.class})
    @Max(value = 0, message = "模板数据json最大长度为0")
    private String templateData;
    /**
     * 版本
     */
    @TableField("version")
    @ApiModelProperty("版本")
    @Version
    private Integer version;
    /**
     * 状态 1-发布
     */
    @ApiModelProperty("状态 启用")
    private Integer inused;


}
