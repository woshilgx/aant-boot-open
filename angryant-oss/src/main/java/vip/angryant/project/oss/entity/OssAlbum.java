package vip.angryant.project.oss.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import vip.angryant.framework.aspectj.lang.annotation.Excel;
import vip.angryant.framework.web.entity.BaseTreeEntity;

/**
 * 相册对象 oss_album
 *
 * @author xhq
 * @date 2020-09-08
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("oss_album")
public class OssAlbum extends BaseTreeEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 相册名称
     */
    @Excel(name = "相册名称")
    private String albumName;
    /**
     * 所属用户
     */
    private String userId;
    /**
     * 封面
     */
    @Excel(name = "封面")
    private String logo;

    /**
     * 是否模式：1-默认相册
     */
    private String isDefault;

    /**
     * 相册编码
     */
    private String albumCode;

    /**
     * 角色编码
     */
    private String roleCode;


}
