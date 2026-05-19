package vip.angryant.project.ossV2.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.springframework.stereotype.Repository;
import vip.angryant.framework.aspectj.lang.annotation.CrudDataScope;
import vip.angryant.project.ossV2.entity.OssV2AccessLog;

/**
 * 访问日志Mapper接口
 *
 * @author lgx
 * @date 2025-01-25
 */
@Repository
@CrudDataScope(moduleName = "ossV2:accessLog", module = "访问日志")
public interface OssV2AccessLogMapper extends BaseMapper<OssV2AccessLog> {

}
