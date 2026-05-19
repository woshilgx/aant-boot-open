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

/**
 * 存储配置实体 oss_v2_storage_config
 *
 * @author system
 * @date 2025-01-25
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("oss_v2_storage_config")
@ApiModel(value = "OssV2StorageConfig对象", description = "存储配置")
public class OssV2StorageConfig extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_UUID)
    @ApiModelProperty(value = "主键ID")
    private String id;

    @Excel(name = "配置键")
    @ApiModelProperty(value = "配置键：minio/ali_oss/tx_oss/aws_s3/local", required = true)
    private String configKey;

    @Excel(name = "配置名称")
    @ApiModelProperty(value = "配置名称", required = true)
    private String configName;

    @Excel(name = "是否启用")
    @ApiModelProperty(value = "是否启用：0-禁用，1-启用")
    private String isEnabled;

    @ApiModelProperty(value = "服务端点", required = true)
    private String endpoint;

    @ApiModelProperty(value = "访问密钥ID")
    private String accessKey;

    @ApiModelProperty(value = "访问密钥Secret")
    private String secretKey;

    @Excel(name = "存储桶名称")
    @ApiModelProperty(value = "存储桶名称", required = true)
    private String bucketName;

    @ApiModelProperty(value = "区域")
    private String region;

    @ApiModelProperty(value = "CDN加速域名")
    private String cdnDomain;

    @Excel(name = "排序")
    @ApiModelProperty(value = "排序")
    private Integer sortOrder;
}
