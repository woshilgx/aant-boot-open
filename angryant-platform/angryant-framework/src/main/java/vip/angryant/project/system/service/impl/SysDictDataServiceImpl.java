package vip.angryant.project.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.assertj.core.util.Lists;
import vip.angryant.common.exception.CustomException;
import vip.angryant.common.utils.IdUtils;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.framework.redis.RedisCache;
import vip.angryant.project.system.dto.DictDataVo;
import vip.angryant.project.system.entity.SysDictData;
import vip.angryant.project.system.mapper.SysDictDataMapper;
import vip.angryant.project.system.service.ISysDictDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 字典 业务层处理
 *
 * @author lgx
 * @date 2020-04-30
 */
@Service
public class SysDictDataServiceImpl extends ServiceImpl<SysDictDataMapper, SysDictData> implements ISysDictDataService {

    @Autowired
    private SysDictDataMapper dictDataMapper;

    @Autowired
    private RedisCache redisCache;



    private Map<String,List<SysDictData>> localCache = new ConcurrentHashMap<>();
    private Long localCacheTimeOut = 0l;

    /**
     * 根据条件分页查询字典数据
     *
     * @param dictData 字典数据信息
     * @return 字典数据集合信息
     */
    @Override
    public List<SysDictData> selectDictDataList(SysDictData dictData) {
        return dictDataMapper.selectDictDataList(dictData);
    }

    /**
     * 根据字典类型查询字典数据
     *
     * @param dictType 字典类型
     * @return 字典数据集合信息
     */
    @Override
    public List<SysDictData> selectDictDataByType(String dictType) {
        return dictDataMapper.selectDictDataByType(dictType);
    }

    /**
     * 根据字典类型和字典键值查询字典数据信息
     *
     * @param dictType  字典类型
     * @param dictValue 字典键值
     * @return 字典标签
     */
    @Override
    public String selectDictLabel(String dictType, String dictValue) {
        return dictDataMapper.selectDictLabel(dictType, dictValue);
    }

    /**
     * 根据字典数据ID查询信息
     *
     * @param dictCode 字典数据ID
     * @return 字典数据
     */
    @Override
    public SysDictData selectDictDataById(String dictCode) {
        return dictDataMapper.selectDictDataById(dictCode);
    }

    /**
     * 通过字典ID删除字典数据信息
     *
     * @param dictCode 字典数据ID
     * @return 结果
     */
    @Override
    public int deleteDictDataById(String dictCode) {
        SysDictData sysDictData = baseMapper.selectDictDataById(dictCode);
        if(sysDictData != null){
            redisCache.deleteObject(sysDictData.getDictType());
        }
        return dictDataMapper.deleteDictDataById(dictCode);
    }

    /**
     * 批量删除字典数据信息
     *
     * @param dictCodes 需要删除的字典数据ID
     * @return 结果
     */
    public int deleteDictDataByIds(String[] dictCodes) {
        for (String dictCode: dictCodes) {
            SysDictData sysDictData = baseMapper.selectDictDataById(dictCode);
            if(sysDictData != null){
                redisCache.deleteObject(sysDictData.getDictType());
            }
        }
        return dictDataMapper.deleteDictDataByIds(dictCodes);
    }

    /**
     * 新增保存字典数据信息
     *
     * @param dictData 字典数据信息
     * @return 结果
     */
    @Override
    public int insertDictData(SysDictData dictData) {
        redisCache.deleteObject(dictData.getDictType());
        dictData.setOpenFill(false);
        dictData.setCreateTime(new Date());
        dictData.setDictCode(IdUtils.simpleUUID());
        return dictDataMapper.insertDictData(dictData);
    }

    /**
     * 修改保存字典数据信息
     *
     * @param dictData 字典数据信息
     * @return 结果
     */
    @Override
    public int updateDictData(SysDictData dictData) {
        redisCache.deleteObject(dictData.getDictType());
        return dictDataMapper.updateDictData(dictData);
    }

    /**
     * 根据字典类型获取数据字典（存缓存）
     * <br/>author: lgx
     * <br/>date: 2021-04-22
     *
     * @param dictType 字典类型-不允许为空
     * @return java.util.List<vip.angryant.project.system.entity.SysDictData>
     */
    @Override
    public List<SysDictData> listDictByCache(String dictType) {

        // 优化 - 缓存十秒  防止短时间频繁调用造成redis的压力 add by xhq  2022-07-23
        if(localCache.containsKey(dictType) && localCacheTimeOut > System.currentTimeMillis()){
            return localCache.get(dictType);
        }

        if (StringUtils.isBlank(dictType)) {
            throw new CustomException("字典类型-不允许为空");
        }
        List<SysDictData>  list = redisCache.getCacheList(dictType);

        localCacheTimeOut = System.currentTimeMillis() + 10000;
        if(list != null && list.size() > 0){
            localCache.put(dictType,list);
            return list;
        }else{
            QueryWrapper<SysDictData> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("dict_type", dictType);
            queryWrapper.eq("del_flag", "0");
            queryWrapper.eq("status", "0");
            queryWrapper.orderByAsc("dict_sort");
            list = baseMapper.selectList(queryWrapper);
            if(list != null && list.size() > 0)
                 redisCache.setCacheList(dictType,list);

            localCache.put(dictType,list);
            return list;
        }
    }

    @Override
    public List<DictDataVo> listDictVoByCache(String dictType) {
        List<SysDictData> list =this.listDictByCache(dictType);
        return DictDataVo.valueOf(list);
    }

    @Override
    public IPage<SysDictData> selectSysDictDataPage(Page<SysDictData> page, QueryWrapper<SysDictData> queryWrapper) {
        return super.page(page,queryWrapper);
    }

    @Override
    public List<String> initDictLabel(String dictType, List<String> dictValueList) {
        if(StringUtils.isBlank(dictType)){
             return  null;
        }
        List<String>  dictLabelList = Lists.newArrayList();

        QueryWrapper<SysDictData> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("dict_type", dictType);
        queryWrapper.eq("del_flag", "0");
        queryWrapper.eq("status", "0");
        List<SysDictData> list = baseMapper.selectList(queryWrapper);
        if(!list.isEmpty()){
            //获取两个list交集
            for (SysDictData sysDictData : list){
                  for (String  dictValue : dictValueList){
                      if (dictValue.equals(sysDictData.getDictValue())){
                          dictLabelList.add(sysDictData.getDictLabel());
                      }
                  }
            }
        }

        return dictLabelList;
    }
}
