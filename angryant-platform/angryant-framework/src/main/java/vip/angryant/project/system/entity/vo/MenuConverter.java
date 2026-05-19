package vip.angryant.project.system.entity.vo;

import java.util.HashMap;
import java.util.Map;

/**
 * @description: 菜单类型转换
 * @author: lgx
 * @create: 2025-05-26 18:29
 **/
public class MenuConverter {

    // 使用静态Map存储映射关系
    private static final Map<String, String> MENU_TYPE_MAP = new HashMap<>();

    static {
        MENU_TYPE_MAP.put("M", "catalog");
        MENU_TYPE_MAP.put("C", "menu");
        MENU_TYPE_MAP.put("F", "button");
        MENU_TYPE_MAP.put("E", "embedded");
        MENU_TYPE_MAP.put("L", "link");
    }

    /**
     * 将menuType转换为对应的type
     *
     * @param menuType 输入的menuType值（如"M"、"C"等）
     * @return 对应的type值（如"catalog"、"menu"等）
     * @throws IllegalArgumentException 如果输入无效
     */
    public static String convertMenuType(String menuType) {
        if (menuType == null || menuType.isEmpty()) {
            throw new IllegalArgumentException("menuType不能为空");
        }

        // 提取首字母（如果输入类似"M目录"）
        String code = String.valueOf(menuType.charAt(0)).toUpperCase();
        String type = MENU_TYPE_MAP.get(code);

        if (type == null) {
            throw new IllegalArgumentException("无效的menuType值: " + menuType);
        }
        return type;
    }

}
