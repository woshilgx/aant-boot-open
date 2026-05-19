package vip.angryant.project.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import vip.angryant.framework.aspectj.lang.annotation.Excel;
import vip.angryant.framework.aspectj.lang.annotation.ExcelImportConfig;
import vip.angryant.framework.web.entity.BaseEntity;
import vip.angryant.project.system.excel.handler.AreaImportHandler;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.util.List;

/**
 * 区域对象 sys_area
 *
 * @author xhq
 * @date 2020-12-03
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_area")
@ExcelImportConfig(handlerClass = AreaImportHandler.class)
public class Area extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 编号
     */
    @TableId(type = IdType.ASSIGN_UUID)
    private String id;
    /**
     * 父级编号
     */
    @Size(max = 64, message = "父级编号 长度不能超过64")
    @NotBlank(message = "父级编号 不能为空")
    private String parentId;
    /**
     * 所有父级编号
     */
    @Size(max = 2000, message = "所有父级编号 长度不能超过2000")
    //@NotBlank(message = "所有父级编号 不能为空")
    private String parentIds;
    /**
     * 名称
     */
    @Size(max = 100, message = "名称 长度不能超过100")
    @NotBlank(message = "名称 不能为空")
    @Excel(name = "名称")
    private String name;
    /**
     * 排序
     */
    @Excel(name = "排序")
    private Long doSort;
    /**
     * 区域编码
     */
    @Size(max = 100, message = "区域编码 长度不能超过100")
    @Excel(name = "编码")
    private String code;
    /**
     * 区域类型
     */
    @Size(max = 1, message = "区域类型 长度不能超过1")
    private String type;

    @TableField(exist = false)
    private List<Integer> types;

}
