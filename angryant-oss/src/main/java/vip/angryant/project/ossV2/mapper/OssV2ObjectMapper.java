package vip.angryant.project.ossV2.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;
import vip.angryant.framework.aspectj.lang.annotation.CrudDataScope;
import vip.angryant.project.ossV2.entity.OssV2Object;

/**
 * 文件对象Mapper接口
 *
 * @author lgx
 * @date 2025-01-25
 */
@Repository
@CrudDataScope(moduleName = "ossV2:object", module = "文件对象")
public interface OssV2ObjectMapper extends BaseMapper<OssV2Object> {

    /**
     * 自定义分页查询（支持复杂条件）
     *
     * @param page 分页对象
     * @param queryWrapper 查询条件
     * @return 分页结果
     */
    IPage<OssV2Object> selectOssV2ObjectListByWrapper(
        Page<OssV2Object> page,
        @Param(Constants.WRAPPER) QueryWrapper<OssV2Object> queryWrapper
    );

}
