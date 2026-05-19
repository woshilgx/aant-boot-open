package vip.angryant.project.ossV2.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 引用关系DTO
 *
 * @author lgx
 * @date 2025-01-25
 */
@Data
@ApiModel(value = "OssV2ReferenceDTO对象", description = "引用关系参数")
public class OssV2ReferenceDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "文件ID", required = true)
    private String objectId;

    @ApiModelProperty(value = "文件ID列表（批量引用）")
    private List<String> objectIds;

    @ApiModelProperty(value = "业务表名", required = true)
    private String bizTable;

    @ApiModelProperty(value = "业务数据ID", required = true)
    private String bizId;

    @ApiModelProperty(value = "业务字段名")
    private String bizField;

    @ApiModelProperty(value = "引用类型：FORMAL/TEMP，默认FORMAL")
    private String refType;
}
