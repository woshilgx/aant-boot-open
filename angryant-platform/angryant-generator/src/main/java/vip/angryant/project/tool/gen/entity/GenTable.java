package vip.angryant.project.tool.gen.entity;

import java.util.List;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.apache.commons.lang3.ArrayUtils;
import vip.angryant.common.constant.GenConstants;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.framework.mybatisplus.annotation.Between;
import vip.angryant.framework.mybatisplus.annotation.Like;
import vip.angryant.framework.web.entity.BaseEntity;

/**
 * 业务表 gen_table
 *
 * @author lgx
 * @date 2020-04-30
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("gen_table")
public class GenTable extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 编号
     */
    private Long tableId;

    /**
     * 表名称
     */
    @NotBlank(message = "表名称不能为空")
    @Like
    private String tableName;

    /**
     * 表描述
     */
    @NotBlank(message = "表描述不能为空")
    @Like
    private String tableComment;

    /**
     * 实体类名称(首字母大写)
     */
    @NotBlank(message = "实体类名称不能为空")
    private String className;

    /**
     * 使用的模板（crud单表操作 tree树表操作）
     */
    private String tplCategory;

    /**
     * 生成包路径
     */
    @NotBlank(message = "生成包路径不能为空")
    private String packageName;

    /**
     * 生成模块名
     */
    @NotBlank(message = "生成模块名不能为空")
    private String moduleName;

    /**
     * 生成业务名
     */
    @NotBlank(message = "生成业务名不能为空")
    private String businessName;

    /**
     * 生成功能名
     */
    @NotBlank(message = "生成功能名不能为空")
    private String functionName;

    /**
     * 生成作者
     */
    @NotBlank(message = "作者不能为空")
    private String functionAuthor;

    /**
     * 主键信息
     */
    private GenTableColumn pkColumn;

    /**
     * 表列信息
     */
    @Valid
    private List<GenTableColumn> columns;

    /**
     * 其它生成选项
     */
    private String options;

    /**
     * 树编码字段
     */
    private String treeCode;

    /**
     * 树父编码字段
     */
    private String treeParentCode;

    /**
     * 树名称字段
     */
    private String treeName;

    /**
     * 生成模版
     */
    private String genTem;

    /**
     * vue api 生成路径
     */
    private String pageApiPath;

    /**
     * vue 页面 生成路径
     */
    private String pageViewPath;

    /**
     * vue 页面 名称
     */
    private String viewName;

    /**
     * apiName 页面 名称
     */
    private String apiName;

    /**
     * 父菜单id
     */
    private String menuId;

    /**
     * 权限标识-前缀
     */
    private String permissionPrefix;

    /**
     * Controller类上的@RequestMapping值
     */
    private String controllerMapping;


    @Between(propName = "create_time")
    @TableField(exist = false)
    private List<String> createTimeBetween;


    /**  权限标识（临时字段，由moduleName生成）  兼容旧版本，后续可能会废除    */
    private String  permi;

    public String getPermi() {
        if(!StringUtils.isBlank(this.getModuleName())){
            if(this.getModuleName().contains("/")){
                permi = permi.replace("/",":");
            }else{
                permi = this.getModuleName();
            }
        }
        return permi;
    }


    public static boolean isTree(String tplCategory) {
        return tplCategory != null && StringUtils.equals(GenConstants.TPL_TREE, tplCategory);
    }

    public boolean isCrud() {
        return isCrud(this.tplCategory);
    }

    public static boolean isCrud(String tplCategory) {
        return tplCategory != null && StringUtils.equals(GenConstants.TPL_CRUD, tplCategory);
    }

    public boolean isSuperColumn(String javaField) {
        return isSuperColumn(this.tplCategory, javaField);
    }

    public static boolean isSuperColumn(String tplCategory, String javaField) {
        if (isTree(tplCategory)) {
            return StringUtils.equalsAnyIgnoreCase(javaField,
                    ArrayUtils.addAll(GenConstants.TREE_ENTITY, GenConstants.BASE_ENTITY));
        }
        return StringUtils.equalsAnyIgnoreCase(javaField, GenConstants.BASE_ENTITY);
    }


}
