package vip.angryant.project.system.entity.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.util.List;

/**
 * 路由配置信息(Vben admin 对应的路由字段)
 *
 * @author lgx
 * @date 2025-05-25
 */
@Data
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class RouterVbenVo {

    /** ID */
    private String id;

    /** 父级ID */
    private String pid;

    /**
     * 路由名字
     */
    private String name;

    /**
     * 路由地址
     */
    private String path;

    /**
     * 组件地址
     */
    private String component;

    /**
     * 权限代码 对应 perms
     */
    private String authCode;

    /**
     * 对应 menuType （M目录 C菜单 F按钮 E内嵌 L外链）
     * 对于type  （catalog目录 menu菜单 button按钮 embedded内嵌 link外链）
     */
    private String type;

    /**
     * 对应 visible （0显示 1隐藏）对 1显示， 0隐藏
     *
     */
    private Integer status = 1;

    /**
     * 其他元素
     */
    private MetaVbenVo meta;

    /**
     * 子路由
     */
    private List<RouterVbenVo> children;

}
