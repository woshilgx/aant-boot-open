package vip.angryant.project.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.common.utils.poi.ExcelUtil;
import vip.angryant.framework.aspectj.lang.annotation.Log;
import vip.angryant.framework.aspectj.lang.enums.BusinessType;
import vip.angryant.framework.web.controller.BaseController;
import vip.angryant.framework.web.entity.AjaxResult;
import vip.angryant.framework.web.page.TableDataInfo;
import vip.angryant.framework.web.page.TableSupport;
import vip.angryant.project.system.entity.Area;
import vip.angryant.project.system.excel.AreaImportVo;
import vip.angryant.project.system.service.IAreaService;
import vip.angryant.project.system.vo.AreaVo;

import javax.validation.Valid;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 区域Controller
 *
 * @author xhq
 * @date 2020-12-03
 */
@RestController
@RequestMapping("/system/area")
public class AreaController extends BaseController {

    @Autowired
    private IAreaService areaService;

    /**
     * 查询区域列表
     */
    @GetMapping("/list")
    public TableDataInfo list(Area area) {
        //查询条件 自己设置
        QueryWrapper<Area> queryWrapper = this.initQueryWrapper(area);

        Page<Area> page = new Page<>();
        OrderItem sortItem = OrderItem.asc("do_sort");
        page.getOrders().add(sortItem);
        TableSupport.initRequestPage(Area.class, page);
        IPage<Area> pages = areaService.findPage(page, queryWrapper);

        return getDataTable(pages);
    }

    @GetMapping("/list/all")
    public AjaxResult listAll(String rootCode) {
        List<AreaVo> pages = areaService.getAllInCache();
        if (StringUtils.isBlank(rootCode)){
            return AjaxResult.success(pages);
        }
        AreaVo vo = pages.stream().filter(i->i.getCode().equalsIgnoreCase(rootCode)).findFirst().orElse(null);
        if(vo == null){
            return AjaxResult.success(new ArrayList<>());
        }
        List<AreaVo> ret = pages.stream().filter(i-> i.getParentIds() != null && Arrays.asList(i.getParentIds().split(",")).indexOf(vo.getId()) >= 0).collect(Collectors.toList());
        ret.add(0,vo);
        return AjaxResult.success(ret);
    }

    /**
     * 导出区域列表
     */
    @Log(title = "区域", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(Area area) {
        QueryWrapper<Area> queryWrapper = this.initQueryWrapper(area);
        List<Area> list = areaService.list(queryWrapper);
        ExcelUtil<Area> util = new ExcelUtil<Area>(Area.class);
        return util.exportExcel(list, "area");
    }

    /**
     * 获取区域详细信息
     */
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id) {
        return AjaxResult.success(areaService.getById(id));
    }

    /**
     * 获取区域详细信息(新方法)
     */
    @GetMapping(value = "/detail")
    public AjaxResult detail(@RequestParam("id") String id) {
        return AjaxResult.success(areaService.getById(id));
    }

    /**
     * 新增区域
     */
    @PreAuthorize("@ss.hasPermi('system:area:add')")
    @Log(title = "区域", businessType = BusinessType.INSERT)
    @RequestMapping(value={"/add"},method = {RequestMethod.PUT,RequestMethod.POST})
    public AjaxResult add(@Valid @RequestBody Area area) {
        return toAjax(areaService.insertArea(area));
    }

    /**
     * 修改区域
     */
    @PreAuthorize("@ss.hasPermi('system:area:edit')")
    @Log(title = "区域", businessType = BusinessType.UPDATE)
    @RequestMapping(value={"/edit"},method = {RequestMethod.PUT,RequestMethod.POST})
    public AjaxResult edit(@Valid @RequestBody Area area) {
        if(StringUtils.isBlank(area.getId())){
            return this.add(area);
        }
        return toAjax(areaService.updateArea(area));
    }

    /**
     * 删除区域
     */
    @PreAuthorize("@ss.hasPermi('system:area:remove')")
    @Log(title = "区域", businessType = BusinessType.DELETE)
    @RequestMapping(value = "/{ids}",method = {RequestMethod.DELETE,RequestMethod.POST})
    public AjaxResult remove(@PathVariable String[] ids) {
        return toAjax(areaService.deleteAreaByIds(ids));
    }

    @Log(title = "区域", businessType = BusinessType.DELETE)
    @RequestMapping(value = "/delete", method = RequestMethod.POST)
    public AjaxResult delete(@RequestBody Map<String, String[]> requestMap) {
        String[] idsArr = requestMap.get("ids");
        if (idsArr == null || idsArr.length == 0) {
            return AjaxResult.error("参数不能为空");
        }
        return toAjax(areaService.removeByIds(Arrays.asList(idsArr)));
    }

    @PreAuthorize("@ss.hasPermi('system:area:edit')")
    @GetMapping("/template")
    public AjaxResult template() {
        List<Area> list = new ArrayList<>();
        ExcelUtil<Area> util = new ExcelUtil(Area.class);
        AjaxResult ret = util.exportExcel(list, "区域导入模版");
        return ret;
    }



    /**
     * 初始化查询条件，提供给导出和列表查询等前端条件查询
     *
     * @param area
     * @return com.baomidou.mybatisplus.core.conditions.query.QueryWrapper
     */
    private QueryWrapper<Area> initQueryWrapper(Area area) {
        //根据前端设置查询条件
        QueryWrapper<Area> queryWrapper = new QueryWrapper<>();

        if (area.getTypes() != null && !area.getTypes().isEmpty()) {
            queryWrapper.between("type", area.getTypes().get(0), area.getTypes().get(1));
        }
        if (StringUtils.isNotBlank(area.getParentId())) {
            queryWrapper.eq("parent_id", area.getParentId());
        }
        if (StringUtils.isNotBlank(area.getParentIds())) {
            queryWrapper.like("parent_ids", area.getParentIds());
        }
        if (StringUtils.isNotBlank(area.getName())) {
            queryWrapper.like("name", area.getName());
        }
        if (area.getDoSort() != null) {
            queryWrapper.eq("do_sort", area.getDoSort());
        }
        if (StringUtils.isNotBlank(area.getCode())) {
            queryWrapper.eq("code", area.getCode());
        }
        if (StringUtils.isNotBlank(area.getType())) {
            queryWrapper.eq("type", area.getType());
        }

        return queryWrapper;
    }
}
