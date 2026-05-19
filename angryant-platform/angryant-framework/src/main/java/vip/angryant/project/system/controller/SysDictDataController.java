package vip.angryant.project.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vip.angryant.common.utils.SecurityUtils;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.common.utils.poi.ExcelUtil;
import vip.angryant.framework.aspectj.lang.annotation.Log;
import vip.angryant.framework.aspectj.lang.enums.BusinessType;
import vip.angryant.framework.mybatisplus.util.QueryUtil;
import vip.angryant.framework.web.controller.BaseController;
import vip.angryant.framework.web.entity.AjaxResult;
import vip.angryant.framework.web.page.TableDataInfo;
import vip.angryant.framework.web.page.TableSupport;
import vip.angryant.project.system.entity.SysDictData;
import vip.angryant.project.system.service.ISysDictDataService;

import java.util.List;

/**
 * 数据字典信息
 *
 * @author lgx
 * @date 2020-04-30
 */
@RestController
@RequestMapping("/system/dict/data")
public class SysDictDataController extends BaseController {
    @Autowired
    private ISysDictDataService dictDataService;

    @PreAuthorize("@ss.hasPermi('system:dict:list')")
    @GetMapping("/list")
    public TableDataInfo list(SysDictData dictData) {

        QueryWrapper<SysDictData> queryWrapper = QueryUtil.buildWrapper(dictData);

        Page<SysDictData> page = new Page<>();
        OrderItem orderItem = OrderItem.asc("dict_sort");
        page.getOrders().add(orderItem);
        TableSupport.initRequestPage(SysDictData.class, page);
        IPage<SysDictData> pages = dictDataService.selectSysDictDataPage(page, queryWrapper);

        return getDataTable(pages);
    }

    /**
     * 查询字典数据详细
     */
    @PreAuthorize("@ss.hasPermi('system:dict:list')")
    @GetMapping(value = "/{dictCode}")
    public AjaxResult getInfo(@PathVariable String dictCode) {
        return AjaxResult.success(dictDataService.selectDictDataById(dictCode));
    }

    /**
     * 根据字典类型查询字典数据信息
     */
    @GetMapping(value = "/dictType/{dictType}")
    public AjaxResult dictType(@PathVariable String dictType) {
        return AjaxResult.success(dictDataService.selectDictDataByType(dictType));
    }

    /**
     * 根据字典类型获取数据字典（存缓存）
     * <br/>author: lgx
     * <br/>date: 2021-04-22
     *
     * @param dictType 字典类型
     * @return vip.angryant.framework.web.entity.AjaxResult
     */
    @GetMapping(value = "/listDictByCache")
    public AjaxResult listDictByCache(String dictType) {
        if (StringUtils.isBlank(dictType)) {
            return AjaxResult.error("字典类型不能为空");
        }

        return AjaxResult.success(dictDataService.listDictByCache(dictType));
    }

    /**
     * 新增字典类型
     */
    @PreAuthorize("@ss.hasPermi('system:dict:add')")
    @Log(title = "字典数据", businessType = BusinessType.INSERT)
//    @PostMapping
    public AjaxResult add(@Validated @RequestBody SysDictData dict) {
//        dict.setCreateBy(StringUtils.isNotBlank(dict.getCreateBy())?dict.getCreateBy():SecurityUtils.getUserId());
        return toAjax(dictDataService.insertDictData(dict));
    }

    /**
     * 修改保存字典类型
     */
    @PreAuthorize("@ss.hasPermi('system:dict:edit')")
    @Log(title = "字典数据", businessType = BusinessType.UPDATE)
    @RequestMapping(method = {RequestMethod.POST, RequestMethod.PUT})
    public AjaxResult edit(@Validated @RequestBody SysDictData dict) {
        if (StringUtils.isBlank(dict.getDictCode())) {
            return this.add(dict);
        }
        dict.setUpdateBy(SecurityUtils.getUsername());
        return toAjax(dictDataService.updateDictData(dict));
    }

    /**
     * 删除字典类型
     */
    @PreAuthorize("@ss.hasPermi('system:dict:remove')")
    @Log(title = "字典类型", businessType = BusinessType.DELETE)
    @RequestMapping(value = "/{dictCodes}", method = {RequestMethod.POST, RequestMethod.DELETE})
    public AjaxResult remove(@PathVariable String[] dictCodes) {
        return toAjax(dictDataService.deleteDictDataByIds(dictCodes));
    }

    @Log(title = "字典数据", businessType = BusinessType.EXPORT)
    @PreAuthorize("@ss.hasPermi('system:dict:export')")
    @GetMapping("/export")
    public AjaxResult export(SysDictData dictData) {
        List<SysDictData> list = dictDataService.selectDictDataList(dictData);
        ExcelUtil<SysDictData> util = new ExcelUtil<SysDictData>(SysDictData.class);
        return util.exportExcel(list, "字典数据");
    }


}
