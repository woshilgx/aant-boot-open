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
import vip.angryant.framework.web.entity.BaseEntity;

/**
 * 文件引用关系实体 oss_v2_object_reference
 *
 * @author lgx
 * @date 2025-01-25
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("oss_v2_object_reference")
@ApiModel(value = "OssV2ObjectReference对象", description = "文件引用关系")
public class OssV2ObjectReference extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_UUID)
    @ApiModelProperty(value = "主键ID")
    private String id;

    @Excel(name = "文件ID")
    @ApiModelProperty(value = "文件ID", required = true)
    private String objectId;

    @Excel(name = "业务表名")
    @ApiModelProperty(value = "业务表名（如：business_proof）", required = true)
    private String bizTable;

    @Excel(name = "业务数据ID")
    @ApiModelProperty(value = "业务数据ID", required = true)
    private String bizId;

    @ApiModelProperty(value = "业务字段名（如：head_pic, attachments）")
    private String bizField;

    @Excel(name = "引用类型")
    @ApiModelProperty(value = "引用类型：FORMAL-正式引用，TEMP-临时引用")
    private String refType;

    // ========== 临时字段（用于查询时关联文件信息） ==========

    @TableField(exist = false)
    @ApiModelProperty(value = "文件名称（关联查询时填充）")
    private String fileName;

    @TableField(exist = false)
    @ApiModelProperty(value = "文件类型（关联查询时填充）")
    private String fileType;

    @TableField(exist = false)
    @ApiModelProperty(value = "文件大小（关联查询时填充）")
    private Long fileSize;
}
