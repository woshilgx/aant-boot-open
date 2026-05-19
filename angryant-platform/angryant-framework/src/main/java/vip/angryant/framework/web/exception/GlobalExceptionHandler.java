package vip.angryant.framework.web.exception;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.apache.ibatis.exceptions.PersistenceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AccountExpiredException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.NoHandlerFoundException;
import vip.angryant.common.constant.HttpStatus;
import vip.angryant.common.exception.BaseException;
import vip.angryant.common.exception.CustomException;
import vip.angryant.common.exception.DemoModeException;
import vip.angryant.common.exception.TokenException;
import vip.angryant.common.exception.user.CaptchaException;
import vip.angryant.common.utils.ServletUtils;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.framework.exception.AngryantUniqueException;
import vip.angryant.framework.exception.PasswordTimeoutException;
import vip.angryant.framework.exception.RedisLockFailException;
import vip.angryant.framework.mybatisplus.exception.OptimisticLockgException;
import vip.angryant.framework.web.entity.AjaxResult;

import javax.servlet.http.HttpServletRequest;

/**
 * 全局异常处理器
 *
 * @author lgx
 * @date 2020-04-30
 */
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * 基础异常
     */
    @ExceptionHandler(BaseException.class)
    public AjaxResult baseException(BaseException e) {
        log.error(e.getMessage(), e);
        return AjaxResult.error(e.getMessage());
    }

    /**
     * 业务异常
     */
    @ExceptionHandler(CustomException.class)
    public AjaxResult businessException(CustomException e) {
        log.error(e.getMessage(), e);
        if (StringUtils.isNull(e.getCode())) {
            return AjaxResult.error(e.getMessage());
        }
        return AjaxResult.error(e.getCode(), e.getMessage());
    }

    @ExceptionHandler(NoHandlerFoundException.class)
    public AjaxResult handlerNoFoundException(Exception e) {
        log.error(e.getMessage(), e);
        return AjaxResult.error(HttpStatus.NOT_FOUND, "路径不存在，请检查路径是否正确");
    }

    @ExceptionHandler(CaptchaException.class)
    public AjaxResult handlerCaptchaException(Exception e) {
        log.error(e.getMessage(), e);
        return AjaxResult.error(HttpStatus.ERROR, "验证码错误");
    }

    @ExceptionHandler(AccessDeniedException.class)
    public AjaxResult handleAuthorizationException(AccessDeniedException e) {
        log.error(e.getMessage());
        HttpServletRequest request = ServletUtils.getRequest();
        String missingPerm = (String) request.getAttribute("MISSING_PERMISSION");
        String message = (missingPerm != null) ? "操作被拒绝，所需权限: " + missingPerm : "访问权限不足";
        return AjaxResult.error(HttpStatus.FORBIDDEN, message);
    }

    @ExceptionHandler(AccountExpiredException.class)
    public AjaxResult handleAccountExpiredException(AccountExpiredException e) {
        log.error(e.getMessage(), e);
        return AjaxResult.error(e.getMessage());
    }

    @ExceptionHandler(UsernameNotFoundException.class)
    public AjaxResult handleUsernameNotFoundException(UsernameNotFoundException e) {
        log.error(e.getMessage(), e);
        return AjaxResult.error(e.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public AjaxResult handleException(Exception e) {
        log.error(e.getMessage(), e);
        if (e.getCause() instanceof PersistenceException) {
            PersistenceException e1 = (PersistenceException) e.getCause();
            if (e1.getCause() instanceof DemoModeException) {
                return AjaxResult.error("演示环境，不允许操作");
            } else if (e1.getCause() instanceof AngryantUniqueException) {
                return this.handleAngryantUniqueException((AngryantUniqueException) e1.getCause());
            } else if (e1.getCause() instanceof OptimisticLockgException) {
                return AjaxResult.error(1000, "数据发生变化，请刷新再试");
            }
        }
        return AjaxResult.error(e.getMessage());
    }

    @ExceptionHandler(PersistenceException.class)
    public AjaxResult handleException(PersistenceException e) {
        log.error(e.getMessage(), e);

        Throwable exception = ExceptionUtils.getThrowableList(e).stream().filter(i -> i instanceof DemoModeException).findFirst().orElse(null);
        if (exception != null) {
            return AjaxResult.error("演示环境，不允许操作");
        }

        exception = ExceptionUtils.getThrowableList(e).stream().filter(i -> i instanceof AngryantUniqueException).findFirst().orElse(null);
        if (exception != null) {
            return AjaxResult.error(exception.getMessage());
        }

        exception = ExceptionUtils.getThrowableList(e).stream().filter(i -> i instanceof OptimisticLockgException).findFirst().orElse(null);

        if (exception != null) {
            return AjaxResult.error(1000, "数据发生变化，请再试一次");
        }


        return AjaxResult.error(e.getMessage());
    }

    /**
     * token被踢出异常，token验证异常
     *
     * @param e
     * @return vip.angryant.framework.web.entity.AjaxResult
     * @author hqingx@qq.com
     * @date 2022-11-05 12:29
     **/
    @ExceptionHandler(TokenException.class)
    public AjaxResult handleException(TokenException e) {
        log.error(e.getMessage(), e);
        return AjaxResult.error(402, "数据发生变化，请再试一次");
    }

    /**
     * 自定义验证异常
     */
    @ExceptionHandler(BindException.class)
    public AjaxResult validatedBindException(BindException e) {
        log.error(e.getMessage(), e);
        String message = e.getAllErrors().get(0).getDefaultMessage();
        return AjaxResult.error(message);
    }

    /**
     * 自定义验证异常
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Object validExceptionHandler(MethodArgumentNotValidException e) {
        log.error(e.getMessage(), e);
        String message = e.getBindingResult().getFieldError().getDefaultMessage();
        return AjaxResult.error(message);
    }

    /**
     * 演示模式异常
     */
    @ExceptionHandler(DemoModeException.class)
    public AjaxResult demoModeException(DemoModeException e) {
        return AjaxResult.error("演示模式，不允许操作");
    }

    @ExceptionHandler(RedisLockFailException.class)
    public AjaxResult validatedBindException(RedisLockFailException e) {
        log.error(e.getMessage(), e);
        return AjaxResult.error(e.getMessage());
    }

    /**
     * 唯一索引异常
     */
    @ExceptionHandler(AngryantUniqueException.class)
    public AjaxResult handleAngryantUniqueException(AngryantUniqueException e) {
        log.error(e.getMessage() + ":" + e.getUnique() + ":" + e.getKey(), e);
        return AjaxResult.error(e.getMessage());
    }

    /**
     * 密码过期异常
     *
     * @param e
     * @return vip.angryant.framework.web.entity.AjaxResult
     * @author hqingx@qq.com
     * @date 2022-05-15 14:10
     **/
    @ExceptionHandler(PasswordTimeoutException.class)
    public AjaxResult handlerPasswoerException(PasswordTimeoutException e) {
        log.error(e.getMessage(), e);
        return AjaxResult.error(-9000, e.getMessage());
    }


    @ExceptionHandler(NullPointerException.class)
    public AjaxResult handlerPasswoerException(NullPointerException e) {
        log.error(e.getMessage(), e);
        return AjaxResult.error(500, e.getMessage());
    }
}
