package vip.angryant.project.oss.entity;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import vip.angryant.framework.aspectj.lang.annotation.Excel;
import vip.angryant.framework.web.entity.BaseEntity;
import vip.angryant.project.oss.seriliaer.OssImgFullUrlJsonDeserializer;
import vip.angryant.project.oss.seriliaer.OssImgFullUrlJsonSerializer;

/**
 * 存储的对象对象 oss_object
 *
 * @author xhq
 * @date 2020-09-08
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("oss_object_tag")
public class OssObjectTag extends BaseEntity{
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_UUID)
    private String id;
    private String objId;

    private String userId;

    private String tagName;

}
