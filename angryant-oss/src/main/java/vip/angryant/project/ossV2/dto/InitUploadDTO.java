package vip.angryant.project.ossV2.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;

/**
 * 初始化上传请求DTO
 *
 * @author lgx
 * @date 2025-01-26
 */
@Data
@ApiModel(value = "InitUploadDTO", description = "初始化上传请求")
public class InitUploadDTO {

    @NotBlank(message = "文件名不能为空")
    @ApiModelProperty(value = "文件名", required = true)
    private String fileName;

    @NotNull(message = "文件大小不能为空")
    @Positive(message = "文件大小必须大于0")
    @ApiModelProperty(value = "文件大小(字节)", required = true)
    private Long fileSize;

    @NotBlank(message = "文件MD5不能为空")
    @ApiModelProperty(value = "文件MD5", required = true)
    private String fileMd5;

    @NotNull(message = "分片大小不能为空")
    @Positive(message = "分片大小必须大于0")
    @ApiModelProperty(value = "分片大小(字节)", required = true)
    private Integer chunkSize;

    @ApiModelProperty(value = "文件夹ID")
    private String folderId;

    @ApiModelProperty(value = "访问级别:PUBLIC/PRIVATE")
    private String accessLevel;
}
