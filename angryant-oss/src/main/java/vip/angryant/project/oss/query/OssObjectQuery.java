package vip.angryant.project.oss.query;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import vip.angryant.common.utils.BasePageQuery;
import vip.angryant.framework.aspectj.lang.annotation.Excel;
import vip.angryant.framework.mybatisplus.annotation.Eq;
import vip.angryant.framework.mybatisplus.annotation.In;
import vip.angryant.framework.mybatisplus.annotation.Like;
import vip.angryant.framework.web.entity.BaseEntity;

import java.util.List;

/**
 * 存储的对象对象 oss_object
 *
 * @author xhq
 * @date 2020-09-08
 */
@Data
public class OssObjectQuery extends BasePageQuery {

    /** 相册 */
    @Eq
    private String albumId;
    /** 缩略图 */

    /** 文件类型 */
    @Eq
    private String fileType;


    @In(propName = "file_type")
    private List<String> fileTypes;

    /** 文件名称 */
    @Like
    private String fileName;
    /** 文件大小 */
    private Long fileSize;
    /** 降序 */

    /** 自己收藏标记 */
    private String star;
    /** 用户id */
    @Eq(propName = "create_by")
    private String userId;
    /** 图片宽度 */
    private Integer imgWidth;
    /** 图片高度 */
    private Integer imgHeight;
    /** 视频播放时长 */

    // 视频时长
    private Long mediaLen;

    /** 保存文件方式  local,ali_oss,tx_oss,qiniu */
    private String storeType;

}
