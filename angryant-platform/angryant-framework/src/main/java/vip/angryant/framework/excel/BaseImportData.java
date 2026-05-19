package vip.angryant.framework.excel;

import lombok.Data;
import vip.angryant.framework.aspectj.lang.annotation.Excel;

/**
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年11月26日 17:16:00
 */
@Data
public class BaseImportData {

    @Excel(name = "错误信息", type = Excel.Type.EXPORT)
    private String errMsg;
}
