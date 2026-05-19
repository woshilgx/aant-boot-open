package vip.angryant.framework.exception;

import lombok.Getter;
import org.springframework.security.core.AuthenticationException;
import vip.angryant.project.system.entity.SysUser;

/**
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2022年05月16日 18:10:00
 */
@Getter
public class SysUserLockedException extends AuthenticationException {
    private SysUser user;
    public SysUserLockedException(String msg, SysUser user) {
        super(msg);
        this.user = user;
    }
}
