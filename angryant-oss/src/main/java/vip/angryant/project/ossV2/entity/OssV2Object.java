package vip.angryant.project.ossV2.entity;

import java.util.Date;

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

/**
 * 文件对象实体 oss_v2_object
 *
 * @author lgx
 * @date 2025-01-25
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("oss_v2_object")
@ApiModel(value = "OssV2Object对象", description = "文件对象")
public class OssV2Object extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_UUID)
    @ApiModelProperty(value = "主键ID")
    private String id;

    @ApiModelProperty(value = "对象键（S3路径）", required = true)
    private String objectKey;

    @Excel(name = "文件名称")
    @ApiModelProperty(value = "原始文件名", required = true)
    @Like
    private String fileName;

    @Excel(name = "文件类型")
    @ApiModelProperty(value = "文件类型（扩展名）")
    @Eq
    private String fileType;

    @Excel(name = "文件大小")
    @ApiModelProperty(value = "文件大小（字节）", required = true)
    private Long fileSize;

    @ApiModelProperty(value = "MIME类型")
    private String contentType;

    @ApiModelProperty(value = "文件ETag（MD5哈希值）")
    private String etag;

    @Excel(name = "存储桶")
    @ApiModelProperty(value = "存储桶名称", required = true)
    private String bucketName;

    @Excel(name = "存储类型")
    @ApiModelProperty(value = "存储类型：local/minio/ali_oss/tx_oss", required = true)
    @Eq
    private String storeType;

    @Excel(name = "访问级别")
    @ApiModelProperty(value = "访问级别：PUBLIC-公开，PRIVATE-私有", required = true)
    @Eq
    private String accessLevel;

    @ApiModelProperty(value = "所属文件夹ID")
    @Eq
    private String folderId;

    @ApiModelProperty(value = "所属用户ID", required = true)
    @Eq(propName = "a.user_id")
    private String userId;

    @Excel(name = "引用计数")
    @ApiModelProperty(value = "引用计数（被多少业务数据引用）")
    private Integer refCount;

    /**
     * 是否被所有者在个人文件库删除
     * 0 - 否（正常）
     * 1 - 是（被所有者在个人文件库删除）
     */
    @Excel(name = "所有者删除标记")
    @ApiModelProperty(value = "是否被所有者在个人文件库删除")
    @TableField("deleted_owner")
    private Integer deletedOwner;

    /**
     * 所有者删除时间
     */
    @Excel(name = "所有者删除时间", dateFormat = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "所有者删除时间")
    @TableField("deleted_owner_time")
    private Date deletedOwnerTime;

    @Excel(name = "所有者是否可删除")
    @ApiModelProperty(value = "所有者是否可删除：1-可删除，0-不可删除")
    private Integer ownerCanDelete;

    @ApiModelProperty(value = "文件MD5（用于去重和校验）")
    private String md5Hash;

    @ApiModelProperty(value = "图片宽度（像素）")
    private Integer width;

    @ApiModelProperty(value = "图片高度（像素）")
    private Integer height;

    @ApiModelProperty(value = "视频/音频时长（毫秒）")
    private Long duration;

    @ApiModelProperty(value = "扩展元数据（JSON格式）")
    private String metadata;

    @TableField(exist = false)
    @ApiModelProperty(value = "文件访问URL（动态生成）")
    private String fileUrl;

    @TableField(exist = false)
    @ApiModelProperty(value = "文件夹名称")
    private String folderName;
}
