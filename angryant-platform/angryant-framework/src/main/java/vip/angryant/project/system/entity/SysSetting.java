package vip.angryant.project.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.framework.aspectj.lang.annotation.Excel;
import vip.angryant.framework.web.entity.BaseEntity;

import javax.validation.constraints.NotBlank;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 系统设置对象 sys_setting
 *
 * @author xhq
 * @date 2020-10-02
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_setting")
@Accessors(chain = true)
public class SysSetting extends BaseEntity {
    private static final long serialVersionUID = 1L;

    public static final String INPUT = "INPUT";
    public static final String INPUT_NUMBER = "INPUT_NUMBER";
    public static final String RADIO = "RADIO";
    public static final String CHECK_BOX = "CHECK_BOX";
    public static final String SELECT = "SELECT";
    public static final String SWITCH = "SWITCH";
    public static final String TEXT_AREA = "TEXT_AREA";
    public static final String UPLOAD = "UPLOAD";

    public static final String FILE = "FILE";
    public static final String FILE1 = "FILE1";

    public static final String IMAGE = "IMAGE";

    // 富文本
    public static final String RICH_TEXT = "RICH_TEXT";

    public static final String JSON = "JSON";

    public static final String DICT = "DICT";


    // 时间范围 逗号隔开
    public static final String TIME_RANGE = "TIME_RANGE";

    // 部门选择
    public static final String DEPT = "DEPT";
    // 单选一个角色
    public static final String ROLE_SINGLE = "ROLE_SINGLE";
    // 多选角色
    public static final String ROLE_MULT= "ROLE_MULT";





    public SysSetting() {
    }

    public SysSetting(String settingName, String settingType, String settingKey, String settingValue, String inputType) {
        this.settingName = settingName;
        this.settingType = settingType;
        this.settingKey = settingKey;
        this.settingValue = settingValue;
        this.inputType = inputType;
    }

    public SysSetting(String groupName,String settingName, String settingType, String settingKey, String settingValue, String inputType) {
        this.groupName = groupName;
        this.settingName = settingName;
        this.settingType = settingType;
        this.settingKey = settingKey;
        this.settingValue = settingValue;
        this.inputType = inputType;
    }


    public SysSetting(String groupName,String settingName, String settingType, String settingKey, String settingValue, String inputType,String options) {
        this.groupName = groupName;
        this.settingName = settingName;
        this.settingType = settingType;
        this.settingKey = settingKey;
        this.settingValue = settingValue;
        this.inputType = inputType;

        this.options = new ArrayList<>();
        if (StringUtils.isNotBlank(options)){
            String [] strs = options.split(",");
            for (String str:strs){
                String[] os = str.split("\\|");
                if (os.length == 2){
                    Map<String,Object> option = new HashMap<>();
                    option.put("label",os[0]);
                    option.put("key",os[1]);
                    this.options.add(option);
                }
            }
        }
    }

    public SysSetting(String groupName,String settingName, String settingType, String settingKey, String settingValue, String inputType,String options,String componentName) {
        this(groupName,settingName,settingType,settingKey,settingValue,inputType,options);
        this.componentName = componentName;
    }

    public SysSetting(String groupName,String settingName, String settingType, String settingKey, String settingValue, String inputType,String options,String componentName,Class<?> jsonItemClass) {
        this(groupName,settingName,settingType,settingKey,settingValue,inputType,options);
        this.componentName = componentName;
        this.jsonItemClass = jsonItemClass;
    }

    public SysSetting(String groupName,String settingName, String settingType, String settingKey, String settingValue, String inputType,String options,String componentName,Class<?> jsonItemClass,String remark) {
        this(groupName,settingName,settingType,settingKey,settingValue,inputType,options);
        this.componentName = componentName;
        this.jsonItemClass = jsonItemClass;
        this.setRemark(remark);
    }

    /** $column.columnComment */
    @TableId(type = IdType.ASSIGN_UUID)
    private String id;
    /** 设置名称 */
    @Excel(name = "设置名称")
    @NotBlank(message = "设置名称不能为空")
    private String settingName;
    /** 设置类型 */
    @NotBlank(message = "设置类型不能为空")
    @Excel(name = "设置类型")
    private String settingType;
    /** 设置键 */
    @Excel(name = "设置键")

    private String settingKey;
    /** 设置值 */
    @Excel(name = "设置值")
    private String settingValue;

    @TableField(exist = false)
    private String inputType;


    @TableField(exist = false)
    private List<Map<String, Object>> options;

    @TableField(exist = false)
    private String groupName;

    // 组件名称
    @TableField(exist = false)
    private String componentName;


    // json的时候class
    @TableField(exist = false)
    private Class<?> jsonItemClass;

    @TableField(exist = false)
    private String desc;

    // 如果设置类型是dict 的时候指定dictype
    @TableField(exist = false)
    private String dictType;





}
