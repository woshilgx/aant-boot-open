package vip.angryant.project.system.excel;

import lombok.Data;
import vip.angryant.framework.aspectj.lang.annotation.Excel;

import java.io.Serializable;

/**
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年11月23日 10:07:00
 */
@Data
public class AreaImportVo implements Serializable {

    @Excel(name = "编码")
    private String code;
    @Excel(name = "名称")
    private String name;
}
