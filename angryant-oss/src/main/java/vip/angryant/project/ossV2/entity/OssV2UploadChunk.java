package vip.angryant.project.ossV2.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import vip.angryant.framework.web.entity.BaseEntity;

/**
 * 分片上传记录实体 oss_v2_upload_chunk
 *
 * @author lgx
 * @date 2025-01-26
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("oss_v2_upload_chunk")
@ApiModel(value = "OssV2UploadChunk对象", description = "分片上传记录")
public class OssV2UploadChunk extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_UUID)
    @ApiModelProperty(value = "主键ID")
    private String id;

    @ApiModelProperty(value = "任务ID", required = true)
    private String taskId;

    @ApiModelProperty(value = "分片序号(从0开始)", required = true)
    private Integer chunkNumber;

    @ApiModelProperty(value = "分片大小", required = true)
    private Integer chunkSize;

    @ApiModelProperty(value = "分片MD5")
    private String chunkMd5;

    @ApiModelProperty(value = "分片存储路径")
    private String storagePath;

    @ApiModelProperty(value = "状态:COMPLETED/FAILED")
    private String status;

    @ApiModelProperty(value = "上传时间")
    private java.util.Date uploadTime;
}
