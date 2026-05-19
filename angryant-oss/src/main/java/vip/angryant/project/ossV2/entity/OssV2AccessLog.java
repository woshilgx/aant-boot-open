package vip.angryant.project.ossV2.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import vip.angryant.framework.aspectj.lang.annotation.Excel;
import vip.angryant.framework.web.entity.BaseEntity;

/**
 * 访问日志实体 oss_v2_access_log
 *
 * @author lgx
 * @date 2025-01-25
 */
@Data
@TableName("oss_v2_access_log")
@ApiModel(value = "OssV2AccessLog对象", description = "访问日志")
public class OssV2AccessLog extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = com.baomidou.mybatisplus.annotation.IdType.AUTO)
    @ApiModelProperty(value = "主键ID（自增）")
    private Long id;

    @ApiModelProperty(value = "文件ID")
    private String objectId;

    @ApiModelProperty(value = "访问用户ID")
    private String userId;

    @Excel(name = "访问类型")
    @ApiModelProperty(value = "访问类型：DIRECT-直接访问，TOKEN-令牌访问")
    private String accessType;

    @Excel(name = "访问IP")
    @ApiModelProperty(value = "访问IP地址")
    private String ipAddress;

    @ApiModelProperty(value = "浏览器信息")
    private String userAgent;

    @Excel(name = "访问结果")
    @ApiModelProperty(value = "访问结果：SUCCESS-成功，DENIED-拒绝")
    private String accessResult;
}
