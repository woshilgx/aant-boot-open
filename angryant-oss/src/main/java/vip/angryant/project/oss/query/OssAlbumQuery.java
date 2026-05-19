package vip.angryant.project.oss.query;

import lombok.Data;
import vip.angryant.common.utils.BasePageQuery;
import vip.angryant.framework.mybatisplus.annotation.Eq;
import vip.angryant.framework.mybatisplus.annotation.In;
import vip.angryant.framework.mybatisplus.annotation.Like;

import java.util.List;

/**
 * @author hqingx@qq.com
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年10月12日 23:08:00
 */
@Data
public class OssAlbumQuery extends BasePageQuery {
    @Like
    private String albumName;

    private String self = "1";

    @Eq
    private String createBy;

    @In(propName = "role_code")
    private String[] roleCodes;
}
