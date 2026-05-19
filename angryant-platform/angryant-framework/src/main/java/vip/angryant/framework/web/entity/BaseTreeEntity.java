package vip.angryant.framework.web.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

/**
 * @author xhq
 * @version 1.0.0
 * @Description TODO 树接口基类
 * @createTime 2021年05月11日 15:13:00
 */
@Data
public class BaseTreeEntity extends BaseEntity {

    @TableId(type = IdType.ASSIGN_UUID)
    private String id;

    /**    父id    */
    private String parentId;

    /**    父id  用“,”隔开   */
    private String parentIds;

    /** 倒序排序 自增 */
    private Integer sort;

    /** 树结构层级 */
    private Integer deep;
}
