package vip.angryant.project.ossV2.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import vip.angryant.framework.aspectj.lang.annotation.Excel;
import vip.angryant.framework.web.entity.BaseEntity;

import java.util.Date;

/**
 * 访问令牌实体 oss_v2_access_token
 *
 * @author lgx
 * @date 2025-01-25
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("oss_v2_access_token")
@ApiModel(value = "OssV2AccessToken对象", description = "访问令牌")
public class OssV2AccessToken extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_UUID)
    @ApiModelProperty(value = "主键ID")
    private String id;

    @Excel(name = "文件ID")
    @ApiModelProperty(value = "文件ID", required = true)
    private String objectId;

    @Excel(name = "访问令牌")
    @ApiModelProperty(value = "访问令牌（UUID）", required = true)
    private String token;

    @Excel(name = "访问类型")
    @ApiModelProperty(value = "访问类型：DOWNLOAD-下载，PREVIEW-预览")
    private String accessType;

    @ApiModelProperty(value = "访问用户ID")
    private String userId;

    @Excel(name = "过期时间")
    @ApiModelProperty(value = "过期时间", required = true)
    private Date expireTime;

    @Excel(name = "已访问次数")
    @ApiModelProperty(value = "已访问次数")
    private Integer accessCount;

    @Excel(name = "最大访问次数")
    @ApiModelProperty(value = "最大访问次数")
    private Integer maxAccessCount;
}
