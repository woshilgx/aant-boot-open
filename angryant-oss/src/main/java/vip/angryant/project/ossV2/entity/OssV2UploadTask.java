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
 * 分片上传任务实体 oss_v2_upload_task
 *
 * @author lgx
 * @date 2025-01-26
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("oss_v2_upload_task")
@ApiModel(value = "OssV2UploadTask对象", description = "分片上传任务")
public class OssV2UploadTask extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_UUID)
    @ApiModelProperty(value = "主键ID")
    private String id;

    @ApiModelProperty(value = "用户ID", required = true)
    private String userId;

    @ApiModelProperty(value = "文件名", required = true)
    private String fileName;

    @ApiModelProperty(value = "文件大小(字节)", required = true)
    private Long fileSize;

    @ApiModelProperty(value = "文件MD5", required = true)
    private String fileMd5;

    @ApiModelProperty(value = "分片大小(字节)", required = true)
    private Integer chunkSize;

    @ApiModelProperty(value = "总分片数", required = true)
    private Integer totalChunks;

    @ApiModelProperty(value = "已上传分片数")
    private Integer uploadedChunks;

    @ApiModelProperty(value = "分片状态JSON: {\"0\":true,\"1\":true}")
    private String chunkStatus;

    @ApiModelProperty(value = "文件夹ID")
    private String folderId;

    @ApiModelProperty(value = "访问级别:PUBLIC/PRIVATE")
    private String accessLevel;

    @ApiModelProperty(value = "状态:UPLOADING/COMPLETED/FAILED/PAUSED")
    private String status;

    @ApiModelProperty(value = "临时存储路径")
    private String uploadPath;

    @ApiModelProperty(value = "错误信息")
    private String errorMsg;

    @ApiModelProperty(value = "过期时间")
    private java.util.Date expireTime;
}
