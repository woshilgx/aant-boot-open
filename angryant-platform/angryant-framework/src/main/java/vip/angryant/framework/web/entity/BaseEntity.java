package vip.angryant.framework.web.entity;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import vip.angryant.common.utils.BasePageQuery;
import vip.angryant.framework.mybatisplus.annotation.Eq;

import java.io.Serializable;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * Entity基类
 *
 * @author lgx
 * @date 2020-04-30
 */
public class BaseEntity extends BasePageQuery implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 用于列表异步操作时打开loading
     */
    @TableField(exist = false)
    private boolean rowLoading;


    /**
     * 搜索值
     */
    @TableField(exist = false)
    @JsonIgnore
    @JSONField(serialize = false)
    private String searchValue;

    /**
     * 是否开启默认字段填充
     */
    @TableField(exist = false)
    @JSONField(serialize = false)
    @JsonIgnore
    private Boolean openFill = true;

    /**
     * 创建者
     */
    @TableField(fill = FieldFill.INSERT)
    @Eq
    private String createBy;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;

    /**
     * 更新者
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private String updateBy;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

    /**
     * 备注
     */
    private String remark;

    /**
     * 删除标志（0代表存在 1代表删除）
     */
    @TableLogic
    @JSONField(serialize = false)
    @JsonIgnore
    private String delFlag = "0";

    /**
     * 数据权限
     */
    @TableField(exist = false)
    @JSONField(serialize = false)
    @JsonIgnore
    private String dataScope;

    /**
     * 开始时间
     */
    @JsonIgnore
    @TableField(exist = false)
    @JSONField(serialize = false)
    private String beginTime;

    /**
     * 结束时间
     */
    @JsonIgnore
    @TableField(exist = false)
    @JSONField(serialize = false)
    private String endTime;

    /**
     * 请求参数
     */
    @TableField(exist = false)
    private Map<String, Object> params;

    public String getSearchValue() {
        return searchValue;
    }

    public void setSearchValue(String searchValue) {
        this.searchValue = searchValue;
    }

    public String getCreateBy() {
        return createBy;
    }

    public void setCreateBy(String createBy) {
        this.createBy = createBy;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public String getUpdateBy() {
        return updateBy;
    }

    public void setUpdateBy(String updateBy) {
        this.updateBy = updateBy;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getDataScope() {
        return dataScope;
    }

    public void setDataScope(String dataScope) {
        this.dataScope = dataScope;
    }

    public String getBeginTime() {
        return beginTime;
    }

    public void setBeginTime(String beginTime) {
        this.beginTime = beginTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public String getDelFlag() {
        return delFlag;
    }

    public void setDelFlag(String delFlag) {
        this.delFlag = delFlag;
    }

    @JsonIgnore
    @JSONField(serialize = false)
    public Map<String, Object> getParams() {
        if (params == null) {
            params = new HashMap<>();
        }
        return params;
    }

    public void setParams(Map<String, Object> params) {
        this.params = params;
    }

    public Boolean isOpenFill() {
        return openFill;
    }

    public void setOpenFill(Boolean openFill) {
        this.openFill = openFill;
    }

    public boolean isRowLoading() {
        return rowLoading;
    }

    public void setRowLoading(boolean rowLoading) {
        this.rowLoading = rowLoading;
    }

}
