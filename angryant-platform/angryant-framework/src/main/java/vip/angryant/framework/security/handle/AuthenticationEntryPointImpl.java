package vip.angryant.framework.security.handle;

import cn.hutool.core.exceptions.ExceptionUtil;
import com.alibaba.fastjson.JSON;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import vip.angryant.common.constant.HttpStatus;
import vip.angryant.common.exception.TokenException;
import vip.angryant.common.utils.ServletUtils;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.framework.exception.PasswordTimeoutException;
import vip.angryant.framework.exception.SecondValidException;
import vip.angryant.framework.web.entity.AjaxResult;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.Serializable;

/**
 * 认证失败处理类 返回未授权
 *
  * @author lgx

 * @date 2020-04-30
 */
@Component
public class AuthenticationEntryPointImpl implements AuthenticationEntryPoint, Serializable
{
    private static final long serialVersionUID = -8970718410437077606L;

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException e)
            throws IOException{

        Throwable exception = ExceptionUtil.getCausedBy(e, PasswordTimeoutException.class);
        if(exception != null){
            ServletUtils.renderString(response, JSON.toJSONString(AjaxResult.error(408, "密码过期")));
             return;
        }

        exception = ExceptionUtil.getCausedBy(e, SecondValidException.class);
        if(exception != null){
            ServletUtils.renderString(response, JSON.toJSONString(AjaxResult.error(4081, "需要二次验证")));
            return;
        }

        exception = ExceptionUtil.getCausedBy(e, TokenException.class);
        if(exception != null){
            ServletUtils.renderString(response, JSON.toJSONString(AjaxResult.error(402, exception.getMessage())));
            return;
        }

        String msg = StringUtils.format("请求访问：{}，认证失败，无法访问系统资源", request.getRequestURI());
        ServletUtils.renderString(HttpStatus.UNAUTHORIZED,response, JSON.toJSONString(AjaxResult.error(HttpStatus.UNAUTHORIZED, msg)));
    }
}
