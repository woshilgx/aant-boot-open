package vip.angryant.project.demo.test.controller;

import org.springframework.web.bind.annotation.*;
import vip.angryant.common.annotation.AnonymousAccess;
import vip.angryant.framework.aspectj.lang.enums.BusinessType;
import vip.angryant.framework.web.controller.BaseController;
import vip.angryant.framework.web.entity.AjaxResult;

import java.util.Date;
import java.util.Map;

/**
 * 测试接口 - 用于测试IP黑名单和预警API日志功能
 */
@RestController
@RequestMapping("/openApi/v1/test")
public class DemoTestController extends BaseController {

    /**
     * 测试接口1：简单返回当前时间
     * 用于验证IP黑名单拦截器是否对当前IP放行
     */
    @AnonymousAccess
    @GetMapping("/hello")
    public AjaxResult hello() {
        return AjaxResult.success("当前时间: " + new Date());
    }

    /**
     * 测试接口2：带操作日志的新增
     * 触发@Log注解记录操作日志
     */
    @AnonymousAccess
    @PostMapping("/add")
    public AjaxResult add(@RequestBody Map<String, Object> param) {
        String name = (String) param.get("name");
        return AjaxResult.success("新增成功: " + name);
    }

    /**
     * 测试接口3：带操作日志的修改
     * 触发@Log注解记录操作日志
     */
    @AnonymousAccess
    @PutMapping("/edit")
    public AjaxResult edit(@RequestBody Map<String, Object> param) {
        String name = (String) param.get("name");
        return AjaxResult.success("修改成功: " + name);
    }

    /**
     * 测试接口4：带操作日志的删除
     * 触发@Log注解记录操作日志
     */
    @AnonymousAccess
    @DeleteMapping("/delete")
    public AjaxResult delete(@RequestParam String id) {
        return AjaxResult.success("删除成功: " + id);
    }

    /**
     * 测试接口5：带操作日志的导出
     * 触发@Log注解记录操作日志
     */
    @AnonymousAccess
    @GetMapping("/export")
    public AjaxResult export() {
        return AjaxResult.success("导出成功");
    }

    /**
     * 测试接口6：模拟高频请求（配合IP预警测试）
     * 连续请求此接口5次，每次都会触发IP频率计数
     * 用于测试自动拉黑功能
     */
    @AnonymousAccess
    @GetMapping("/burst")
    public AjaxResult burst() {
        return AjaxResult.success("高频请求已发送， " + new Date());
    }
}
