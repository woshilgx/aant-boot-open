package vip.angryant.project.oss.entity;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import vip.angryant.framework.aspectj.lang.annotation.Excel;
import vip.angryant.framework.web.entity.BaseEntity;
import vip.angryant.project.oss.seriliaer.OssImgFullUrlJsonDeserializer;
import vip.angryant.project.oss.seriliaer.OssImgFullUrlJsonSerializer;

import java.util.List;

/**
 * 存储的对象对象 oss_object
 *
 * @author xhq
 * @date 2020-09-08
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("oss_object")
public class OssObject extends BaseEntity{
    private static final long serialVersionUID = 1L;

    /**  */
    @TableId(type = IdType.ASSIGN_UUID)
    private String id;
    /** 相册 */
    @Excel(name = "相册")
    private String albumId;
    /** 缩略图 */
    @Excel(name = "缩略图")
    private String logo;
    /** 文件类型 */
    @Excel(name = "文件类型")
    private String fileType;
    /** 文件链接 */
    private String fileUrl;
    /** 文件名称 */
    @Excel(name = "文件名称")
    private String fileName;
    /** 文件大小 */
    @Excel(name = "文件大小")
    private Long fileSize;
    /** 降序 */
    @Excel(name = "降序")
    private Long sort;
    /** 自己收藏标记 */
    @Excel(name = "自己收藏标记")
    private String star;
    /** 用户id */
    private String userId;
    /** 图片宽度 */
    @Excel(name = "图片宽度")
    private Integer imgWidth;
    /** 图片高度 */
    @Excel(name = "图片高度")
    private Integer imgHeight;
    /** 视频播放时长 */

    // 视频时长
    private Long mediaLen;

    /** 保存文件方式  local,ali_oss,tx_oss,qiniu */
    private String storeType;

    /**  物理地址 */
    private String physicsPath;

    /** 业务id */
    private String bizId;

    /** 业务表名 */
    private String bizTable;

    /** 业务类型  0 正常  1删除 */
    private String bizType;

    @TableField(exist = false)
    private List<String> tagList;
}
