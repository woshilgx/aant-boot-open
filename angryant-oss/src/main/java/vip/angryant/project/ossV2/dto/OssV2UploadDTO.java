package vip.angryant.project.ossV2.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 文件上传DTO
 *
 * @author lgx
 * @date 2025-01-25
 */
@Data
@ApiModel(value = "OssV2UploadDTO对象", description = "文件上传参数")
public class OssV2UploadDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "文件夹ID（可选，不传则上传到默认文件夹）")
    private String folderId;

    @ApiModelProperty(value = "访问级别：PUBLIC/PRIVATE，默认PRIVATE")
    private String accessLevel;

    @ApiModelProperty(value = "业务表名（可选，用于建立引用关系）")
    private String bizTable;

    @ApiModelProperty(value = "业务数据ID（可选）")
    private String bizId;

    @ApiModelProperty(value = "业务字段名（可选）")
    private String bizField;

    @ApiModelProperty(value = "备注")
    private String remark;
}
