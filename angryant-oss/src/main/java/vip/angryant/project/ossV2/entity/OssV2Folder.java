package vip.angryant.project.ossV2.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import vip.angryant.framework.aspectj.lang.annotation.Excel;
import vip.angryant.framework.mybatisplus.annotation.*;
import vip.angryant.framework.web.entity.BaseEntity;

import java.util.List;

/**
 * 文件夹实体 oss_v2_folder
 *
 * @author lgx
 * @date 2025-01-25
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("oss_v2_folder")
@ApiModel(value = "OssV2Folder对象", description = "文件夹")
public class OssV2Folder extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_UUID)
    @ApiModelProperty(value = "主键ID")
    private String id;

    @Excel(name = "文件夹名称")
    @ApiModelProperty(value = "文件夹名称", required = true)
    @Like
    private String folderName;

    @ApiModelProperty(value = "父文件夹ID", required = true)
    @Eq
    private String parentId;

    @ApiModelProperty(value = "所属用户ID", required = true)
    @Eq(propName = "user_id")
    private String userId;

    @Excel(name = "文件夹类型")
    @ApiModelProperty(value = "文件夹类型：DEFAULT-默认，CUSTOM-自定义")
    @Eq
    private String folderType;

    @ApiModelProperty(value = "完整路径")
    private String path;

    @Excel(name = "排序")
    @ApiModelProperty(value = "排序序号")
    private Integer sortOrder;

    @ApiModelProperty(value = "文件夹图标")
    private String icon;

    @TableField(exist = false)
    @ApiModelProperty(value = "所属用户名称")
    private String userName;

    @TableField(exist = false)
    @ApiModelProperty(value = "子文件夹列表")
    private List<OssV2Folder> children;

    @TableField(exist = false)
    @ApiModelProperty(value = "文件数量")
    private Integer fileCount;
}
