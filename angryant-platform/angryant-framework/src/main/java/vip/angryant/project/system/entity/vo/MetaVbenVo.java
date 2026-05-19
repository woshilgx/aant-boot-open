package vip.angryant.project.system.entity.vo;

import lombok.Data;

import java.util.Map;

/**
 * 路由显示信息（Vben admin 对应的路由字段）
 *
 * @author lgx
 * @date 2025-05-25
 */
@Data
public class MetaVbenVo {
    /**
     * 设置该路由在侧边栏和面包屑中展示的名字
     */
    private String title;

    /**
     * 设置该路由的图标
     */
    private String icon;

    /**
     * 排序
     */
    private Integer order;

    /**
     * 缓存标签页
     */
    private Boolean keepAlive;

    /** 固定在标签栏 */
    private Boolean affixTab;

    /** 在标签栏固定的顺序 */
    private Integer affixTabOrder;

    /** 额外的路由参数 （json格式） */
    private String query;

    /** 内嵌Iframe的URL */
    private String iframeSrc;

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


}
