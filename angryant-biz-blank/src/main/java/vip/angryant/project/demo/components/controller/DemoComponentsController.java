package vip.angryant.project.demo.components.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vip.angryant.framework.mybatisplus.util.QueryUtil;
import vip.angryant.framework.web.controller.BaseController;
import vip.angryant.framework.web.entity.AjaxResult;
import vip.angryant.project.demo.components.entity.DemoComponents;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * 组件使用示例Controller
 *出啦度claude
 * @author lgx
 * @date 2025-09-17
 */
@RestController
@RequestMapping("/demo/components")
public class DemoComponentsController extends BaseController {

    /**
     * 获取日期时间范围之间的数据
     *
     * @param demoComponents 包含查询条件的组件对象，用于构建查询包装器和获取日期时间范围
     * @return AjaxResult 返回包含日期时间范围数据的统一响应结果
     */
    @GetMapping("/getDateTimeRangeBetween")
    public AjaxResult page(DemoComponents demoComponents) {
        // 构建查询条件包装器
        QueryWrapper<DemoComponents> queryWrapper = QueryUtil.buildWrapper(demoComponents);
        // 返回日期时间范围查询结果
        return AjaxResult.success(demoComponents.getDateTimeRangeBetween());
    }



    /**
     * 生成三级树形结构测试数据
     *
     * @return AjaxResult 包含树形结构数据的统一响应结果
     */
    @GetMapping("/getTreeSelect")
    public AjaxResult getTreeSelect() {
        // 创建测试数据列表
        List<Map<String, Object>> treeData = Arrays.asList(
                // 一级节点 1
                createNode("1", "一级节点1", "0"),
                // 二级节点 1-1
                createNode("11", "二级节点1-1", "1"),
                // 三级节点 1-1-1
                createNode("111", "三级节点1-1-1", "11"),
                // 三级节点 1-1-2
                createNode("112", "三级节点1-1-2", "11"),
                // 二级节点 1-2
                createNode("12", "二级节点1-2", "1"),
                // 三级节点 1-2-1
                createNode("121", "三级节点1-2-1", "12"),
                // 三级节点 1-2-2
                createNode("122", "三级节点1-2-2", "12"),

                // 一级节点 2
                createNode("2", "一级节点2", "0"),
                // 二级节点 2-1
                createNode("21", "二级节点2-1", "2"),
                // 三级节点 2-1-1
                createNode("211", "三级节点2-1-1", "21"),
                // 三级节点 2-1-2
                createNode("212", "三级节点2-1-2", "21")
        );

        return AjaxResult.success(treeData);
    }

    /**
     * 创建一个节点Map
     *
     * @param id 节点ID
     * @param name 节点名称
     * * @param parentId 父节点ID
     * @return Map<String, Object> 节点信息Map
     */
    private Map<String, Object> createNode(String id, String name, String parentId) {
        Map<String, Object> node = new HashMap<>();
        node.put("id", id);
        node.put("name", name);
        node.put("parentId", parentId);
        return node;
    }

}
