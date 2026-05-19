package vip.angryant.project.ossV2.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.springframework.stereotype.Repository;
import vip.angryant.framework.aspectj.lang.annotation.CrudDataScope;
import vip.angryant.project.ossV2.entity.OssV2ObjectReference;

/**
 * 文件引用关系Mapper接口
 *
 * @author lgx
 * @date 2025-01-25
 */
@Repository
@CrudDataScope(moduleName = "ossV2:reference", module = "引用关系")
public interface OssV2ObjectReferenceMapper extends BaseMapper<OssV2ObjectReference> {

}
