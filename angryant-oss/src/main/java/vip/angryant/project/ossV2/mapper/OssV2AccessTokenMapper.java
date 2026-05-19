package vip.angryant.project.ossV2.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.springframework.stereotype.Repository;
import vip.angryant.framework.aspectj.lang.annotation.CrudDataScope;
import vip.angryant.project.ossV2.entity.OssV2AccessToken;

/**
 * 访问令牌Mapper接口
 *
 * @author lgx
 * @date 2025-01-25
 */
@Repository
@CrudDataScope(moduleName = "ossV2:accessToken", module = "访问令牌")
public interface OssV2AccessTokenMapper extends BaseMapper<OssV2AccessToken> {

}
