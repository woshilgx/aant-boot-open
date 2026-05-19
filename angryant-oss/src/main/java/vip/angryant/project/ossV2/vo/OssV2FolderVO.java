package vip.angryant.project.ossV2.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 文件夹视图对象
 *
 * @author lgx
 * @date 2025-01-25
 */
@Data
@ApiModel(value = "OssV2FolderVO对象", description = "文件夹视图对象")
public class OssV2FolderVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "主键ID")
    private String id;

    @ApiModelProperty(value = "文件夹名称")
    private String folderName;

    @ApiModelProperty(value = "父文件夹ID")
    private String parentId;

    @ApiModelProperty(value = "用户ID")
    private String userId;

    @ApiModelProperty(value = "文件夹类型")
    private String folderType;

    @ApiModelProperty(value = "完整路径")
    private String path;

    @ApiModelProperty(value = "排序")
    private Integer sortOrder;

    @ApiModelProperty(value = "图标")
    private String icon;

    @ApiModelProperty(value = "备注")
    private String remark;

    @ApiModelProperty(value = "文件数量")
    private Integer fileCount;

    @ApiModelProperty(value = "子文件夹列表")
    private List<OssV2FolderVO> children;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "更新时间")
    private Date updateTime;
}
