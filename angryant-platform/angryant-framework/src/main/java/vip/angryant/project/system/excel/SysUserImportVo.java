package vip.angryant.project.system.excel;

import lombok.Data;
import vip.angryant.framework.aspectj.lang.annotation.Excel;
import vip.angryant.framework.aspectj.lang.annotation.ExcelImportConfig;
import vip.angryant.project.system.excel.handler.SysUserImportHandler;

@Data
@ExcelImportConfig(handlerClass = SysUserImportHandler.class)
public class SysUserImportVo {

    @Excel(name = "用户姓名")
    private String userName;

    @Excel(name = "部门")
    private String deptName;


    @Excel(name = "登录账号")
    private String zhanghao;


    @Excel(name = "角色")
    private String roleName;

    @Excel(name = "手机")
    private String phone;

    @Excel(name = "密码")
    private String pass;

}
