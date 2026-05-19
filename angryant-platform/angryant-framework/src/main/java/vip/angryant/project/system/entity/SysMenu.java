package vip.angryant.project.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import vip.angryant.framework.web.entity.BaseEntity;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 菜单权限表 sys_menu
 * 
  * @author lgx

 * @date 2020-04-30
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_menu")
public class SysMenu extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 菜单ID */
    @TableId(type = IdType.ASSIGN_UUID)
    private String menuId;

    /** 菜单名称 */
    @NotBlank(message = "菜单名称不能为空")
    @Size(min = 0, max = 50, message = "菜单名称长度不能超过50个字符")
    private String menuName;

    /** 父菜单名称 */
    @TableField(exist = false)
    private String parentName;

    /** 父菜单ID */
    private String parentId;

    /** 显示顺序 */
    @NotBlank(message = "显示顺序不能为空")
    private String orderNum;

    /** 路由地址 */
    @Size(min = 0, max = 200, message = "路由地址不能超过200个字符")
    private String path;

    /** 组件路径 */
    @Size(min = 0, max = 200, message = "组件路径不能超过255个字符")
    private String component;

    /** 是否为外链（0是 1否） */
    private String isFrame;

    /** 类型（M目录 C菜单 F按钮 E内嵌 L外链） */
    @NotBlank(message = "菜单类型不能为空")
    private String menuType;

    /** 菜单状态:0显示,1隐藏 */
    private String visible;

    /** 权限字符串 */
    @Size(min = 0, max = 100, message = "权限标识长度不能超过100个字符")
    private String perms;

    /** 菜单图标 */
    private String icon;

    /** 查询条件是否为菜单 1 菜单  0 否*/
    @TableField(exist = false)
    private Integer isMenu;

    /** 子菜单 */
    @TableField(exist = false)
    private List<SysMenu> children = new ArrayList<SysMenu>();

    /**  以下为兼容 vben 前端设置的菜单属性 开始 */
    /** 后端权限标识 */
    private String authCode;

    /** 路由名称 */
    private String name;

    /** 固定在标签栏 */
    private Boolean affixTab;

    /** 在标签栏固定的顺序 */
    private Integer affixTabOrder;

    /** 额外的路由参数 （json格式） */
    private String query;

    /** 内嵌Iframe的URL */
    private String iframeSrc;

    /** 是否缓存页面 */
    private Boolean keepAlive;

    /** 外链页面的URL */
    private String link;

    /** 无需基础布局 */
    private Boolean noBasicLayout;

    /** 是否在新窗口打开 */
    private Boolean openInNewWindow;

    /** 徽标内容(当徽标类型为normal时有效) */
    private String badge;

    /** 徽标类型 'dot' | 'normal' */
    private String  badgeType;

    /** 徽标颜色  'default' | 'destructive'| 'primary' | 'success' | 'warning'  */
    private String badgeVariants;

    /**  以下为兼容 vben 前端设置的菜单属性 结束 */

}
