package vip.angryant.project.system.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import vip.angryant.project.system.dto.DictDataVo;
import vip.angryant.project.system.entity.SysDictData;

import java.util.List;

/**
 * 字典 业务层
 *
 * @author lgx
 * @date 2020-04-30
 */
public interface ISysDictDataService extends IService<SysDictData> {
    /**
     * 根据条件分页查询字典数据
     *
     * @param dictData 字典数据信息
     * @return 字典数据集合信息
     */
    public List<SysDictData> selectDictDataList(SysDictData dictData);

    /**
     * 根据字典类型查询字典数据
     *
     * @param dictType 字典类型
     * @return 字典数据集合信息
     */
    public List<SysDictData> selectDictDataByType(String dictType);

    /**
     * 根据字典类型和字典键值查询字典数据信息
     *
     * @param dictType  字典类型
     * @param dictValue 字典键值
     * @return 字典标签
     */
    public String selectDictLabel(String dictType, String dictValue);

    /**
     * 根据字典数据ID查询信息
     *
     * @param dictCode 字典数据ID
     * @return 字典数据
     */
    public SysDictData selectDictDataById(String dictCode);

    /**
     * 通过字典ID删除字典数据信息
     *
     * @param dictCode 字典数据ID
     * @return 结果
     */
    public int deleteDictDataById(String dictCode);

    /**
     * 批量删除字典数据信息
     *
     * @param dictCodes 需要删除的字典数据ID
     * @return 结果
     */
    public int deleteDictDataByIds(String[] dictCodes);

    /**
     * 新增保存字典数据信息
     *
     * @param dictData 字典数据信息
     * @return 结果
     */
    public int insertDictData(SysDictData dictData);

    /**
     * 修改保存字典数据信息
     *
     * @param dictData 字典数据信息
     * @return 结果
     */
    public int updateDictData(SysDictData dictData);

    /**
     * 根据字典类型获取数据字典（存缓存）
     * <br/>author: lgx
     * <br/>date: 2021-04-22
     *
     * @param dictType 字典类型-不允许为空
     * @return java.util.List<vip.angryant.project.system.entity.SysDictData>
     */
    public List<SysDictData> listDictByCache(String dictType);

    List<DictDataVo> listDictVoByCache(String dictType);

    /**
     * 分页查询
     * <br/>author: lgx
     * <br/>date: 2021-04-23
     *
     * @param page
     * @param queryWrapper
     * @return com.baomidou.mybatisplus.core.metadata.IPage<vip.angryant.project.system.entity.SysDictData>
     */
    public IPage<SysDictData> selectSysDictDataPage(Page<SysDictData> page, QueryWrapper<SysDictData> queryWrapper);

    /**
     * 根据dictValue值，显示dictLabel
     * @param dictType
     * @param dictValueList
     * @return
     */
    public List<String> initDictLabel(String dictType, List<String> dictValueList);
}
