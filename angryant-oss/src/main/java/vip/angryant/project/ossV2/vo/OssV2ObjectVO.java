package vip.angryant.project.ossV2.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 文件对象视图对象
 *
 * @author lgx
 * @date 2025-01-25
 */
@Data
@ApiModel(value = "OssV2ObjectVO对象", description = "文件对象视图对象")
public class OssV2ObjectVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "主键ID")
    private String id;

    @ApiModelProperty(value = "对象键")
    private String objectKey;

    @ApiModelProperty(value = "文件名称")
    private String fileName;

    @ApiModelProperty(value = "文件类型")
    private String fileType;

    @ApiModelProperty(value = "文件大小（字节）")
    private Long fileSize;

    @ApiModelProperty(value = "文件大小（格式化）")
    private String fileSizeFormat;

    @ApiModelProperty(value = "MIME类型")
    private String contentType;

    @ApiModelProperty(value = "存储桶名称")
    private String bucketName;

    @ApiModelProperty(value = "存储类型")
    private String storeType;

    @ApiModelProperty(value = "访问级别")
    private String accessLevel;

    @ApiModelProperty(value = "文件夹ID")
    private String folderId;

    @ApiModelProperty(value = "文件夹名称")
    private String folderName;

    @ApiModelProperty(value = "用户ID")
    private String userId;

    @ApiModelProperty(value = "引用计数")
    private Integer refCount;

    @ApiModelProperty(value = "所有者是否可删除")
    private Integer ownerCanDelete;

    @ApiModelProperty(value = "是否可删除（业务逻辑）")
    private Boolean isCanDelete;

    @ApiModelProperty(value = "图片宽度")
    private Integer width;

    @ApiModelProperty(value = "图片高度")
    private Integer height;

    @ApiModelProperty(value = "视频/音频时长")
    private Long duration;

    @ApiModelProperty(value = "备注")
    private String remark;

    @ApiModelProperty(value = "文件访问URL（动态生成）")
    private String fileUrl;

    @ApiModelProperty(value = "访问URL（带token，私有文件）")
    private String accessUrl;

    @ApiModelProperty(value = "是否需要token")
    private Boolean needToken;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "更新时间")
    private Date updateTime;
}
