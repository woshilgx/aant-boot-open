package vip.angryant.common.utils;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

/**
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年09月06日 22:02:00
 */
@Data
public class BasePageQuery {

    @TableField(exist = false)
    private Integer pageNum;

    @TableField(exist = false)
    private Integer pageSize;

    // 排序方式 desc（descending）， asc（ascending）
    @TableField(exist = false)
    private String order;

    // 排序字段
    @TableField(exist = false)
    private String prop;
}
