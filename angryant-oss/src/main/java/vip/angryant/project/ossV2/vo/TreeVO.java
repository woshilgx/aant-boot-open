package vip.angryant.project.ossV2.vo;

import lombok.Data;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;
import java.util.List;

/**
 * 文件夹树节点VO
 * 用于构建用户+文件夹混合树形结构
 *
 * @author lgx
 * @date 2025-02-07
 */
@Data
@ApiModel("文件夹树节点VO")
public class TreeVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("节点ID")
    private String id;

    @ApiModelProperty("节点显示名称")
    private String label;

    @ApiModelProperty("节点类型：USER-用户节点，FOLDER-文件夹节点")
    private String type;

    @ApiModelProperty("用户ID（type=USER时有效）")
    private String userId;

    @ApiModelProperty("文件夹ID（type=FOLDER时有效）")
    private String folderId;

    @ApiModelProperty("文件夹类型（type=FOLDER时有效）：DEFAULT-默认文件夹，CUSTOM-自定义文件夹")
    private String folderType;

    @ApiModelProperty("文件夹路径（用于计算层级深度）")
    private String path;

    @ApiModelProperty("文件数量统计（包括子文件夹）")
    private Integer fileCount;

    @ApiModelProperty("子节点列表")
    private List<TreeVO> children;
}
