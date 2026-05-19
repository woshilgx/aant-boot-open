package vip.angryant.project.ossV2.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 初始化上传结果VO
 *
 * @author lgx
 * @date 2025-01-26
 */
@Data
@ApiModel(value = "InitUploadResultVO", description = "初始化上传结果")
public class InitUploadResultVO {

    @ApiModelProperty(value = "任务ID")
    private String taskId;

    @ApiModelProperty(value = "是否可以断点续传")
    private Boolean canResume;

    @ApiModelProperty(value = "已上传的分片序号列表")
    private List<Integer> uploadedChunks;

    @ApiModelProperty(value = "总分片数")
    private Integer totalChunks;

    @ApiModelProperty(value = "分片大小")
    private Integer chunkSize;
}
