package vip.angryant.framework.service.impl;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.ListUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import vip.angryant.common.exception.BaseException;
import vip.angryant.common.utils.RedisLockUtil;
import vip.angryant.common.utils.SecurityUtils;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.common.utils.poi.ExcelUtil;
import vip.angryant.framework.aspectj.lang.annotation.Excel;
import vip.angryant.framework.aspectj.lang.annotation.ExcelImportConfig;
import vip.angryant.framework.excel.ExcelImportMsgSendEvent;
import vip.angryant.framework.excel.IImportHandler;
import vip.angryant.framework.excel.ImportContext;
import vip.angryant.framework.exception.AngryantUniqueException;
import vip.angryant.framework.manager.ImportManager;
import vip.angryant.framework.mybatisplus.util.MoveUtil;
import vip.angryant.framework.redis.RedisCache;
import vip.angryant.framework.service.IBaseService;
import vip.angryant.framework.web.entity.AjaxResult;

import javax.servlet.http.HttpServletRequest;
import java.io.UnsupportedEncodingException;
import java.lang.reflect.Field;
import java.net.URLEncoder;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * service基类
 *
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年11月18日 10:33:00
 */
@Slf4j
public class BaseServiceImpl<M extends BaseMapper<T>, T> extends ServiceImpl<M, T> implements IBaseService<T> {

    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    private RedisTemplate redisTemplate;

    @Value("${angryant.name}")
    private String appName;

    @Autowired
    private ImportManager importManager;

    @Autowired
    private HttpServletRequest request;

    @Autowired
    private RedisCache redisCache;


    /**
     * 导入数据方法
     *
     * @param list
     * @param eventTitle
     * @param eventCat
     * @return java.lang.Object
     * @author xhq
     * @date 2021-11-18 10:42
     **/
    public Object importData(List list, String eventTitle, String eventCat, String userType, String userId) throws Throwable {
        if (list == null || list.isEmpty()) {
            throw new BaseException("导入数据为空");
        }

        if (list.get(0) == null) {
            throw new BaseException("导入模版错误，请重新下载导入模版");
        }
        Class<?> entityClass = list.get(0).getClass();
        ExcelImportConfig config = entityClass.getAnnotation(ExcelImportConfig.class);

        if (config == null) {
            throw new BaseException("导入失败，导入配置出错，请在实体类中添加注解：@ExcelImportConfig");
        }

        String bt = request.getParameter("batchImport");
        String bc = request.getParameter("batchCount");

        boolean batchImport = StringUtils.isBlank(bt) ? config.batchImport() : "1".equals(bt);
        int batchCount = StringUtils.isBlank(bc) ? config.batchCount() : Integer.valueOf(bc);

        IImportHandler handler = applicationContext.getBean(config.handlerClass());

        ImportContext context = new ImportContext();
        context.setUserType(userType);
        context.setUserId(userId);
        String lockKey = appName + "lock_import_data_" + list.get(0).getClass().getTypeName() + handler.getLockStr(context);
        String runningKeyFlag = lockKey + "_running";

        int timeOut = 3600000;
        boolean sendMsg = config.sendMsg();
        boolean sendDetail = config.sendDetail();
        context.setList(list);
        context.setSendDetail(sendDetail);
        context.setSendMsg(sendMsg);
        String msgTem = config.messageTemplate();
        context.setRequest(request);

        context.setBatchCount(batchCount);
        context.setBatchImport(batchImport);
        if (handler != null) {
            handler.preHandler(context);
        }
        importManager.addProcess(lockKey, context.getList().size(), eventTitle, timeOut);
        long t = 0;//System.currentTimeMillis();
        int index = 1;
        redisCache.setCacheObject(runningKeyFlag, true, timeOut, TimeUnit.SECONDS);

        long time = System.currentTimeMillis();

        try {
            boolean lock = RedisLockUtil.tryLock(redisCache, appName, lockKey, timeOut, TimeUnit.SECONDS);
            // 获取锁失败了
            if (lock == false) {
                throw new RuntimeException("正在导入");
            }

            // 批量导入
            if (batchImport) {
                List<List<Object>> partitions = ListUtils.partition(context.getList(), batchCount);
                index = batchCount;
                for (List partition : partitions) {
                    try {
                        // 是否继续执行
                        if (!redisCache.hasKey(runningKeyFlag)) {
                            break;
                        }
                        long t1 = System.currentTimeMillis();
                        if (t1 > t) {
                            importManager.updateProcess(lockKey, index);
                            t = t1 + 1000;
                        }

                        index += batchCount;

                        // 处理导入
                        handler.batchImportData(partition, context, this.baseMapper);
                        // 处理成功个数量 +1
                        context.addSuccess(partition.size());
                    } catch (Throwable e) {
                        e.printStackTrace();
                        // 处理失败数量 +1
                        context.addFail(partition.size());
                        // 导入异常处理
                        handler.doError(partition, context, e);
                        // 添加异常信息
                        Throwable exception = ExceptionUtils.getThrowableList(e).stream().filter(i -> i instanceof AngryantUniqueException).findFirst().orElse(null);
                        if (exception != null) {
                            context.addToErrList(partition, exception.getMessage());
                        } else {
                            context.addToErrList(partition, e.getMessage());
                        }

                    }
                }
            } else {
                if (config.atom()) {
                    handler.atomImportData(context);
                } else {
                    for (Object o : context.getList()) {
                        try {
                            // 是否继续执行
                            if (!redisCache.hasKey(runningKeyFlag)) {
                                break;
                            }
                            long t1 = System.currentTimeMillis();
                            if (t1 > t) {
                                importManager.updateProcess(lockKey, index);
                                t = t1 + 1000;
                            }

                            index++;
                            log.debug("======导入数据=======");
                            // 处理导入
                            handler.importData(o, context, this.baseMapper);
                            log.debug("======导入成功=======");
                            // 处理成功个数量 +1
                            context.addSuccess(1);
                        } catch (Throwable e) {
                            log.error("导入失败", e);
                            e.printStackTrace();
                            // 处理失败数量 +1
                            context.addFail(1);
                            // 导入异常处理
                            handler.doError(o, context, e);
                            // 添加异常信息
                            Throwable exception = ExceptionUtils.getThrowableList(e).stream().filter(i -> i instanceof AngryantUniqueException).findFirst().orElse(null);
                            if (exception != null) {
                                context.addErrMsg(exception.getMessage());
                            } else {
                                context.addErrMsg(e.getMessage());
                            }

                            context.addToErrList(o);
                        }
                    }
                }

            }


            // 是否需要发送消息
            if (sendMsg) {

                long ms = System.currentTimeMillis() - time;
                String url = "${downLoadBaseUrl}/common/download?fileName=%s";

                ExcelUtil util = null;
                if (config.isTree()) {
                    util = new ExcelUtil(list.get(0).getClass(), config.isTree(), config.treeHeaderRowNum());
                } else {
                    util = new ExcelUtil(list.get(0).getClass(), config.headerRowIndex());
                }
                if (context.getErrList() != null) {
                    AjaxResult ret = util.exportExcel(context.getErrList(), context.getErrMsg(), eventTitle + "错误信息");
                    try {
                        url = String.format(url, URLEncoder.encode((String) ret.get("msg"), "utf-8"));
                        msgTem = msgTem.replace("{DOWNLOADURL}", url);
                        msgTem = msgTem.replace("{DOWNLOADURL_LINKNAME}", "下载错误信息");
                    } catch (UnsupportedEncodingException e) {
                        e.printStackTrace();
                    }
                } else {
                    msgTem = msgTem.replace("{DOWNLOADURL}", "");
                    msgTem = msgTem.replace("{DOWNLOADURL_LINKNAME}", "");
                }
                msgTem = msgTem.replace("{TOTAL}", String.valueOf(context.getSuccessCount() + context.getFailCount()));
                msgTem = msgTem.replace("{SUCCESS}", String.valueOf(context.getSuccessCount()));
                msgTem = msgTem.replace("{FAIL}", String.valueOf(context.getFailCount()));
                msgTem = msgTem.replace("{TIME}", String.valueOf(ms / 1000) + "秒");

                applicationContext.publishEvent(new ExcelImportMsgSendEvent(this, userType, userId, eventTitle, eventCat, msgTem));
            }
            handler.complete(context);

            Map<String, Object> ret = Maps.newHashMap();
            ret.put("successCount", context.getSuccessCount());
            ret.put("failCount", context.getFailCount());
            ret.put("allCount", list.size());
            return ret;
        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        } finally {
            this.importManager.removeProcess(lockKey);
            RedisLockUtil.unLock(redisCache, appName, lockKey);
        }
    }

    @Override
    public Object importData(MultipartFile file, Class<?> entityClass, HttpServletRequest request, String eventCat) throws Throwable {
        ExcelImportConfig config = entityClass.getAnnotation(ExcelImportConfig.class);

        if (request.getMethod().equalsIgnoreCase("get")) {
            String isTem = request.getParameter("template");
            isTem = StringUtils.isBlank(isTem) ? "0" : isTem;

            if ("1".equalsIgnoreCase(isTem)) {
                ExcelUtil util = null;
                if (config.isTree()) {
                    util = new ExcelUtil(entityClass, config.isTree(), config.treeHeaderRowNum());
                } else {
                    util = new ExcelUtil(entityClass, config.headerRowIndex());
                }

                List list = new ArrayList();
                return util.exportExcel(list, config.title());
            }

            ImportContext context = new ImportContext();
            context.setUserType("user");
            context.setUserId(SecurityUtils.getUserId());

            IImportHandler handler = applicationContext.getBean(config.handlerClass());
            String lockKey = appName + "lock_import_data_" + entityClass.getTypeName() + handler.getLockStr(context);

            // 是否停止导入
            String stop = request.getParameter("stop");
            stop = StringUtils.isBlank(stop) ? "0" : "1";
            String runningKeyFlag = lockKey + "_running";
            if ("1".equalsIgnoreCase(stop)) {
                redisCache.deleteObject(runningKeyFlag);
                this.importManager.removeProcess(lockKey);
                return "";
            }

            return importManager.importProcess(lockKey);
        }

        //计算读取性能
        System.out.println(">>>开始读取Excel>>");
        Date d1 = new Date();
        ExcelUtil util = null;
        if (config.isTree()) {
            util = new ExcelUtil(entityClass, config.isTree(), config.treeHeaderRowNum());
        } else {
            util = new ExcelUtil(entityClass, config.headerRowIndex());
        }
        List<?> importList = util.importExcel(file.getInputStream());

        if (importList == null || importList.isEmpty()) {
            throw new RuntimeException("导入数据为空");
        }
        Date d2 = new Date();
        long diff = (d1.getTime() - d2.getTime()) / 1000;
        System.out.println(">>>读取Excel>>>" + importList.size() + "耗时:" + diff + "s");

        return this.importData(importList, "【" + file.getOriginalFilename() + "】", eventCat, "user", SecurityUtils.getUserId());
    }

    @Override
    public Object importData(MultipartFile file, Class<?> entityClass, HttpServletRequest request, String eventCat, String customerId) throws Throwable {
        ExcelImportConfig config = entityClass.getAnnotation(ExcelImportConfig.class);

        if (request.getMethod().equalsIgnoreCase("get")) {
            String isTem = request.getParameter("template");
            isTem = StringUtils.isBlank(isTem) ? "0" : isTem;
            if ("1".equalsIgnoreCase(isTem)) {
                ExcelUtil util = null;
                if (config.isTree()) {
                    util = new ExcelUtil(entityClass, config.isTree(), config.treeHeaderRowNum());
                } else {
                    util = new ExcelUtil(entityClass, config.headerRowIndex());
                }

                String title = config == null ? "数据导入模版" : (config.title() + "导入模版");
                return util.importTemplateExcel(StringUtils.isBlank(title) ? "导入模版" : title);
            }

            ImportContext context = new ImportContext();
            context.setUserType("customer");
            context.setUserId(customerId);

            IImportHandler handler = applicationContext.getBean(config.handlerClass());
            String lockKey = appName + "lock_import_data_" + entityClass.getTypeName() + handler.getLockStr(context);

            // 是否停止导入
            String stop = request.getParameter("stop");
            stop = StringUtils.isBlank(stop) ? "0" : "1";
            String runningKeyFlag = lockKey + "_running";
            if ("1".equalsIgnoreCase(stop)) {
                redisCache.deleteObject(runningKeyFlag);
                this.importManager.removeProcess(lockKey);
                return "";
            }

            return importManager.importProcess(lockKey);
        }

        ExcelUtil util = null;
        if (config.isTree()) {
            util = new ExcelUtil(entityClass, config.isTree(), config.treeHeaderRowNum());
        } else {
            util = new ExcelUtil(entityClass, config.headerRowIndex());
        }
        List<?> dataList = util.importExcel(file.getInputStream());
        return this.importData(dataList, "【" + file.getOriginalFilename() + "】", eventCat, "customer", customerId);
    }


    /**
     * 排序移动，升序排序
     *
     * @param id   需要移动的实体id
     * @param step 移动的步数  负数为向上移动 正数为向下移动
     * @return boolean
     * @author xhq
     * @date 2021-11-18 11:22
     **/
    @Override
    public boolean move(String id, int step) throws NoSuchFieldException, IllegalAccessException {
        return MoveUtil.move(id, step, this.baseMapper);
    }
}
