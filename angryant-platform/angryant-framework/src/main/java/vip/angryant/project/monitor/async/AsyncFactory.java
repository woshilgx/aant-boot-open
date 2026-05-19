package vip.angryant.project.monitor.async;

import eu.bitwalker.useragentutils.UserAgent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import vip.angryant.common.constant.Constants;
import vip.angryant.common.utils.LogUtils;
import vip.angryant.common.utils.ServletUtils;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.common.utils.ip.AddressUtils;
import vip.angryant.common.utils.ip.IpUtils;
import vip.angryant.common.utils.spring.SpringUtils;
import vip.angryant.framework.datasource.DynamicDataSourceContextHolder;
import vip.angryant.framework.security.LoginUser;
import vip.angryant.project.monitor.entity.SysLogininfor;
import vip.angryant.project.monitor.entity.SysOperLog;
import vip.angryant.project.monitor.service.ISysLogininforService;
import vip.angryant.project.monitor.service.ISysOperLogService;
import vip.angryant.project.system.entity.SysUser;
import vip.angryant.project.system.entity.SysOpenApiLog;
import vip.angryant.project.system.service.ISysUserService;
import vip.angryant.project.system.service.ISysOpenApiLogService;

import javax.servlet.http.HttpServletRequest;
import java.util.Date;
import java.util.TimerTask;

/**
 * 异步工厂（产生任务用）
 *
 * V1.1：新增智能识别登录方式和客户端类型
 * - 支持显式传入 loginType 和 clientType
 * - 支持智能识别（根据 User-Agent 和消息内容）
 * - 完全向后兼容，不影响现有代码
 *
 *  * @author lgx
 * @date 2020-04-30
 * @modified system 2024-03-21
 */
public class AsyncFactory
{
    private static final Logger sys_user_logger = LoggerFactory.getLogger("sys-user");

    /**
     * 智能识别登录方式
     *
     * @param message 登录消息
     * @return 登录方式: password/wechat/sms/validcode
     */
    private static String detectLoginType(String message) {
        if (StringUtils.isBlank(message)) {
            return "password";
        }
        String lowerMessage = message.toLowerCase();
        if (lowerMessage.contains("微信") || lowerMessage.contains("授权") || lowerMessage.contains("wechat")) {
            return "wechat";
        }
        if (lowerMessage.contains("短信") || lowerMessage.contains("验证码") || lowerMessage.contains("sms")) {
            return "sms";
        }
        return "password";
    }

    /**
     * 智能识别客户端类型
     *
     * @param userAgent User-Agent 对象
     * @param request HttpServletRequest
     * @return 客户端类型: pc/mobile/miniapp/h5
     */
    private static String detectClientType(UserAgent userAgent, HttpServletRequest request) {
        if (request == null) {
            return "pc";
        }

        String ua = request.getHeader("User-Agent");
        if (StringUtils.isNotBlank(ua)) {
            String lowerUa = ua.toLowerCase();
            // 优先检测小程序
            if (lowerUa.contains("miniprogram") || lowerUa.contains("miniprogram")) {
                return "miniapp";
            }
        }

        // 检测移动端
        if (userAgent != null && userAgent.getOperatingSystem() != null) {
            String osName = userAgent.getOperatingSystem().getName().toLowerCase();
            if (osName.contains("android") || osName.contains("ios") || osName.contains("iphone")) {
                return "mobile";
            }
        }

        return "pc";
    }

    /**
     * 记录登陆信息（支持显式传入 loginType 和 clientType）
     *
     * 调用方式：
     * 1. recordLogininfor(username, status, message)
     *    - 自动识别 loginType 和 clientType
     * 2. recordLogininfor(username, status, message, loginType, clientType)
     *    - 显式指定 loginType 和 clientType（推荐）
     *
     * @param username 用户名
     * @param status 状态
     * @param message 消息
     * @param args 可选参数：args[0]=loginType, args[1]=clientType
     * @return 任务task
     */
    public static TimerTask recordLogininfor(final String username, final String status, final String message,
                                             final Object... args)
    {
        final UserAgent userAgent = UserAgent.parseUserAgentString(ServletUtils.getRequest().getHeader("User-Agent"));
        final HttpServletRequest request = ServletUtils.getRequest();
        final String ip = IpUtils.getIpAddr(request);

        // 解析参数
        final String loginType;
        final String clientType;
        if (args != null && args.length >= 2) {
            // 显式传入 loginType 和 clientType
            loginType = args[0] != null ? args[0].toString() : null;
            clientType = args[1] != null ? args[1].toString() : null;
        } else {
            // 智能识别（延迟到 run() 方法中执行）
            loginType = null;
            clientType = null;
        }

        return new TimerTask()
        {
            @Override
            public void run()
            {
                String address = AddressUtils.getRealAddressByIP(ip);
                StringBuilder s = new StringBuilder();
                s.append(LogUtils.getBlock(ip));
                s.append(address);
                s.append(LogUtils.getBlock(username));
                s.append(LogUtils.getBlock(status));
                s.append(LogUtils.getBlock(message));
                // 打印信息到日志
                sys_user_logger.info(s.toString(), args);
                // 获取客户端操作系统
                String os = userAgent.getOperatingSystem().getName();
                // 获取客户端浏览器
                String browser = userAgent.getBrowser().getName();

                // 智能识别或使用显式传入的值
                String finalLoginType = loginType;
                String finalClientType = clientType;

                if (StringUtils.isBlank(finalLoginType)) {
                    finalLoginType = detectLoginType(message);
                }
                if (StringUtils.isBlank(finalClientType)) {
                    finalClientType = detectClientType(userAgent, request);
                }

                // 封装对象
                SysLogininfor logininfor = new SysLogininfor();
                logininfor.setUserName(username);
                logininfor.setIpaddr(ip);
                logininfor.setLoginLocation(address);
                logininfor.setBrowser(browser);
                logininfor.setOs(os);
                logininfor.setMsg(message);
                logininfor.setLoginTime(new Date());
                // 设置新字段（V1.1 新增）
                logininfor.setLoginType(finalLoginType);
                logininfor.setClientType(finalClientType);

                // 日志状态
                if (Constants.LOGIN_SUCCESS.equals(status) || Constants.LOGOUT.equals(status))
                {
                    logininfor.setStatus(Constants.SUCCESS);
                }
                else if (Constants.LOGIN_FAIL.equals(status))
                {
                    logininfor.setStatus(Constants.FAIL);
                }
                // 插入数据
                logininfor.setOpenFill(false);
                SpringUtils.getBean(ISysLogininforService.class).insertLogininfor(logininfor);

            }
        };
    }

    /**
     * 操作日志记录
     *
     * @param operLog 操作日志信息
     * @return 任务task
     */
    public static TimerTask recordOper(final SysOperLog operLog) {
        return new TimerTask(){
            @Override
            public void run(){
                // 远程查询操作地点
                operLog.setOperLocation(AddressUtils.getRealAddressByIP(operLog.getOperIp()));
                SpringUtils.getBean(ISysOperLogService.class).insertOperlog(operLog);
            }
        };
    }

    /**
     * 操作日志记录
     *
     * @param operLog 操作日志信息
     * @return 任务task
     */
    public static TimerTask recordOper(final SysOperLog operLog,String tenant) {
        return new TimerTask(){
            @Override
            public void run(){
                try {
                    DynamicDataSourceContextHolder.setDataSourceType(tenant);
                    // 远程查询操作地点
                    operLog.setOperLocation(AddressUtils.getRealAddressByIP(operLog.getOperIp()));
                    SpringUtils.getBean(ISysOperLogService.class).insertOperlog(operLog);
                }finally {
                    DynamicDataSourceContextHolder.clearDataSourceType();
                }
            }
        };
    }


    /**
     * 更新用户信息
     *
     * @param loginUser 登录用户信息
     * @return 任务task
     */
    public static TimerTask updateUser(final LoginUser loginUser)
    {

        final String ip = IpUtils.getIpAddr(ServletUtils.getRequest());
        return new TimerTask()
        {
            @Override
            public void run()
            {
                SysUser user = loginUser.getUser();
                if(user == null){
                    return;
                }
                user.setLoginIp(ip);
                user.setLoginDate(new Date());
                user.setFailCount(0);
                SpringUtils.getBean(ISysUserService.class).saveOrUpdate(user);
            }
        };
    }

    /**
     * 记录OpenAPI调用日志
     *
     * @param openApiLog 开放接口调用日志
     * @return 任务task
     */
    public static TimerTask recordOpenApiLog(final SysOpenApiLog openApiLog) {
        return new TimerTask() {
            @Override
            public void run() {
                SpringUtils.getBean(ISysOpenApiLogService.class).saveSysOpenApiLog(openApiLog);
            }
        };
    }
}