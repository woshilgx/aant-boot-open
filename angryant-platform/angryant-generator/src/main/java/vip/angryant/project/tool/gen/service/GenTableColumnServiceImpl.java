package vip.angryant.project.tool.gen.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import vip.angryant.common.core.text.Convert;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.project.tool.gen.entity .GenTableColumn;
import vip.angryant.project.tool.gen.mapper.GenTableColumnMapper;

/**
 * 业务字段 服务层实现
 * 
  * @author lgx

 * @date 2020-04-30
 */
@Service
public class GenTableColumnServiceImpl implements IGenTableColumnService 
{
	@Autowired
	private GenTableColumnMapper genTableColumnMapper;

	/**
     * 查询业务字段列表
     * 
     * @param tableId 业务字段编号
     * @return 业务字段集合
     */
	@Override
	public List<GenTableColumn> selectGenTableColumnListByTableId(Long tableId){
		List<GenTableColumn> list = genTableColumnMapper.selectGenTableColumnListByTableId(tableId);
		for (GenTableColumn gtc : list){
			if(StringUtils.isBlank(gtc.getRowType())){
				gtc.setRowType("12");//8:一行3列，12:一行2列，24:一行一列
			}
		}
	    return list;
	}
	
    /**
     * 新增业务字段
     * 
     * @param genTableColumn 业务字段信息
     * @return 结果
     */
	@Override
	public int insertGenTableColumn(GenTableColumn genTableColumn)
	{
	    return genTableColumnMapper.insertGenTableColumn(genTableColumn);
	}
	
	/**
     * 修改业务字段
     * 
     * @param genTableColumn 业务字段信息
     * @return 结果
     */
	@Override
	public int updateGenTableColumn(GenTableColumn genTableColumn)
	{
	    return genTableColumnMapper.updateGenTableColumn(genTableColumn);
	}

	/**
     * 删除业务字段对象
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
	@Override
	public int deleteGenTableColumnByIds(String ids)
	{
		return genTableColumnMapper.deleteGenTableColumnByIds(Convert.toLongArray(ids));
	}
}