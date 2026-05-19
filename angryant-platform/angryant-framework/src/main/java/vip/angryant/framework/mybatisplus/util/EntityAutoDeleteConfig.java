package vip.angryant.framework.mybatisplus.util;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import lombok.Data;

/**
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年11月11日 17:48:00
 */
@Data
public class EntityAutoDeleteConfig {

    private String foreignKey;

    private BaseMapper baseMapper;

}
