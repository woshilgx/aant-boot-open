package vip.angryant.framework.excel;

import lombok.Data;
import vip.angryant.common.utils.StringUtils;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 导入上下文
 *
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年11月18日 11:31:00
 */
@Data
public class ImportContext<T> {

    /**
     * 导入数据
     */
    private List<T> list;

    /**
     * 失败数据
     */
    private List<T> errList;

    /**
     * 失败后的原因
     */
    private List<String> errMsg;

    /***成功个数*/
    private int successCount;

    /**
     * 失败个数
     */
    private int failCount;

    /**
     * 是否导入完成后发送系统消息
     */
    private boolean sendMsg;
    /**
     * 是的发送错误详情下载链接
     */
    private boolean sendDetail;


    // 取值 user ， customer
    private String userType;

    // userType=user  userId 为SysUser的userId
    // userType=customer userId 为 CustomerInfo的id
    private String userId;

    private Map<String, Object> params;

    private HttpServletRequest request;

    // 是否批量
    private boolean batchImport;
    // 一次数量
    private int batchCount;

    public static void main(String[] args) {
        ImportContext<String> xx = new ImportContext<String>();
        List<String> str = xx.getParam("ss");
    }

    // 是否是系统用户
    public boolean isSysUser() {
        if (StringUtils.isBlank(this.userType)) {
            return false;
        }
        return this.userType.equals("user");
    }

    // 是否是customer用户
    public boolean isCustomer() {
        if (StringUtils.isBlank(this.userType)) {
            return false;
        }
        return this.userType.equals("customer");
    }

    public void addErrMsg(String msg) {
        if (errMsg == null) {
            errMsg = new ArrayList<>();
        }

        errMsg.add(msg);
    }

    public void addSuccess(int count ) {
        this.successCount+=count;
    }

    public void addFail(int count) {
        this.failCount+= count;
    }

    public void addParam(String key, Object value) {
        if (this.params == null) {
            this.params = new HashMap<>();
        }
        this.params.put(key, value);
    }

    public <V> V getParam(String key) {
        if (this.params == null) {
            return null;
        }
        return (V) this.params.get(key);
    }

    public void addToErrList(T t) {
        if (this.errList == null) {
            this.errList = new ArrayList<>();
        }

        this.errList.add(t);
    }

    public void addToErrList(List<T> t, String errMsg) {
        if (this.errList == null) {
            this.errList = new ArrayList<>();
        }

        for (T entity : t) {
            this.addErrMsg(errMsg);
        }

        this.errList.addAll(t);
    }

}
