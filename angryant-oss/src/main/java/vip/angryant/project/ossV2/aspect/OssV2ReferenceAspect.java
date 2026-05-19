package vip.angryant.project.ossV2.aspect;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import vip.angryant.project.ossV2.annotation.OssV2FileRef;
import vip.angryant.project.ossV2.service.IOssV2ObjectReferenceService;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.*;

/**
 * OSS V2 自动引用关系管理 AOP 切面
 * <p>
 * 自动拦截 Service 的 save/update/remove 方法，通过反射扫描 @OssV2FileRef 注解，
 * 自动创建、更新、删除文件引用关系。
 * <p>
 * 拦截规则：
 * <ul>
 *   <li>save() / saveBatch() - 自动创建引用</li>
 *   <li>updateById() - 自动更新引用（先删后建）</li>
 *   <li>removeById() / removeByIds() - 自动删除引用</li>
 * </ul>
 * <p>
 * 设计原则：
 * <ul>
 *   <li>不破坏现有继承体系 - 可继续使用 BaseServiceImpl</li>
 *   <li>对业务代码零侵入 - AOP 自动拦截处理</li>
 *   <li>注解完全生效 - 通过反射读取 @OssV2FileRef</li>
 *   <li>支持命名约定 - 字段名以 FileId/FileIds 结尾自动识别</li>
 * </ul>
 *
 * @author lgx
 * @date 2025-03-01
 */
@Slf4j
@Aspect
@Component
@Order(5)  // 确保在事务之后执行
public class OssV2ReferenceAspect {

    @Autowired
    private IOssV2ObjectReferenceService referenceService;

    /**
     * 拦截 save 方法
     * <p>
     * 拦截所有继承 ServiceImpl 的 save 方法
     */
    @Around("execution(* com.baomidou.mybatisplus.extension.service.impl.ServiceImpl+.save*(..))")
    public Object aroundSave(ProceedingJoinPoint joinPoint) throws Throwable {
        // 1. 执行原方法
        Object result = joinPoint.proceed();

        // 2. 处理引用关系
        try {
            Object[] args = joinPoint.getArgs();
            if (args == null || args.length == 0) {
                return result;
            }

            Object firstArg = args[0];

            // 判断是否为批量操作
            if (firstArg instanceof Collection) {
                // 批量保存
                Collection<?> entities = (Collection<?>) firstArg;
                for (Object entity : entities) {
                    processSaveEntity(entity);
                }
            } else {
                // 单个保存
                processSaveEntity(firstArg);
            }
        } catch (Exception e) {
            log.error("AOP自动创建引用关系失败", e);
            // 不抛出异常，避免影响主流程
        }

        return result;
    }

    /**
     * 拦截 updateById 方法
     */
    @Around("execution(* com.baomidou.mybatisplus.extension.service.impl.ServiceImpl+.updateById(..))")
    public Object aroundUpdate(ProceedingJoinPoint joinPoint) throws Throwable {
        // 1. 执行原方法
        Object result = joinPoint.proceed();

        // 2. 处理引用关系
        try {
            Object[] args = joinPoint.getArgs();
            if (args == null || args.length == 0) {
                return result;
            }

            Object entity = args[0];
            processUpdateEntity(entity);
        } catch (Exception e) {
            log.error("AOP自动更新引用关系失败", e);
        }

        return result;
    }

    /**
     * 拦截 removeById 方法
     */
    @Around("execution(* com.baomidou.mybatisplus.extension.service.impl.ServiceImpl+.removeById*(..))")
    public Object aroundRemove(ProceedingJoinPoint joinPoint) throws Throwable {
        // 1. 获取参数
        Object[] args = joinPoint.getArgs();
        if (args == null || args.length == 0) {
            return joinPoint.proceed();
        }

        Object firstArg = args[0];

        // 2. 查询实体（在删除前）
        List<Object> entities = new ArrayList<>();

        if (firstArg instanceof Collection) {
            // 批量删除
            Collection<?> ids = (Collection<?>) firstArg;
            for (Object id : ids) {
                Object entity = getEntityBeforeDelete(joinPoint, id);
                if (entity != null) {
                    entities.add(entity);
                }
            }
        } else {
            // 单个删除
            Object entity = getEntityBeforeDelete(joinPoint, firstArg);
            if (entity != null) {
                entities.add(entity);
            }
        }

        // 3. 执行原删除方法
        Object result = joinPoint.proceed();

        // 4. 删除引用关系
        try {
            for (Object entity : entities) {
                processRemoveEntity(entity);
            }
        } catch (Exception e) {
            log.error("AOP自动删除引用关系失败", e);
        }

        return result;
    }

    /**
     * 处理保存实体的引用关系
     */
    private void processSaveEntity(Object entity) {
        if (entity == null) {
            return;
        }

        String tableName = getTableName(entity);
        String bizId = getEntityId(entity);

        if (tableName == null || bizId == null) {
            log.debug("无法获取表名或ID，跳过引用创建: entity={}", entity.getClass().getSimpleName());
            return;
        }

        // 扫描注解并创建引用
        List<ReferenceInfo> refs = scanOssV2FileRefAnnotations(entity);

        if (refs.isEmpty()) {
            return;
        }

        // 批量创建引用关系
        for (ReferenceInfo ref : refs) {
            try {
                referenceService.createReference(
                    ref.objectId,
                    tableName,
                    bizId,
                    ref.field,
                    ref.refType
                );
                log.debug("AOP自动创建引用: table={}, bizId={}, field={}, objectId={}",
                    tableName, bizId, ref.field, ref.objectId);
            } catch (Exception e) {
                log.error("创建引用关系失败: objectId={}, table={}, bizId={}",
                    ref.objectId, tableName, bizId, e);
            }
        }
    }

    /**
     * 处理更新实体的引用关系
     */
    private void processUpdateEntity(Object entity) {
        if (entity == null) {
            return;
        }

        String tableName = getTableName(entity);
        String bizId = getEntityId(entity);

        if (tableName == null || bizId == null) {
            return;
        }

        try {
            // 先删除旧引用
            referenceService.removeReferences(tableName, bizId);

            // 扫描注解并创建新引用
            List<ReferenceInfo> refs = scanOssV2FileRefAnnotations(entity);

            for (ReferenceInfo ref : refs) {
                try {
                    referenceService.createReference(
                        ref.objectId,
                        tableName,
                        bizId,
                        ref.field,
                        ref.refType
                    );
                    log.debug("AOP自动更新引用: table={}, bizId={}, field={}, objectId={}",
                        tableName, bizId, ref.field, ref.objectId);
                } catch (Exception e) {
                    log.error("创建引用关系失败: objectId={}, table={}, bizId={}",
                        ref.objectId, tableName, bizId, e);
                }
            }
        } catch (Exception e) {
            log.error("更新引用关系失败: table={}, bizId={}", tableName, bizId, e);
        }
    }

    /**
     * 处理删除实体的引用关系
     */
    private void processRemoveEntity(Object entity) {
        if (entity == null) {
            return;
        }

        String tableName = getTableName(entity);
        String bizId = getEntityId(entity);

        if (tableName == null || bizId == null) {
            return;
        }

        try {
            List<String> orphanFileIds = referenceService.removeReferences(tableName, bizId);
            log.debug("AOP自动删除引用: table={}, bizId={}, 无引用文件数={}",
                tableName, bizId, orphanFileIds.size());
        } catch (Exception e) {
            log.error("删除引用关系失败: table={}, bizId={}", tableName, bizId, e);
        }
    }

    /**
     * ⭐ 扫描 @OssV2FileRef 注解（核心方法）✅
     * <p>
     * 通过反射读取Entity的所有字段，检查是否有 @OssV2FileRef 注解
     * 或符合命名约定（FileId/FileIds 结尾）
     */
    private List<ReferenceInfo> scanOssV2FileRefAnnotations(Object entity) {
        List<ReferenceInfo> references = new ArrayList<>();

        if (entity == null) {
            return references;
        }

        Class<?> entityClass = entity.getClass();
        Field[] fields = entityClass.getDeclaredFields();

        for (Field field : fields) {
            // 跳过静态字段
            if (java.lang.reflect.Modifier.isStatic(field.getModifiers())) {
                continue;
            }

            OssV2FileRef fileRef = null;
            String fieldName = field.getName();

            // 方式1：读取 @OssV2FileRef 注解
            fileRef = field.getAnnotation(OssV2FileRef.class);

            // 方式2：命名约定自动识别
            if (fileRef == null) {
                if (fieldName.endsWith("FileId") || fieldName.endsWith("FileIds")) {
                    fileRef = createVirtualAnnotation(fieldName);
                }
            }

            if (fileRef != null) {
                // 读取字段值
                field.setAccessible(true);
                try {
                    Object value = field.get(entity);
                    if (value != null) {
                        String bizField = fileRef.field().isEmpty() ?
                            extractFieldName(fieldName) : fileRef.field();
                        String refType = fileRef.refType();

                        // 处理单个文件
                        if (value instanceof String) {
                            String fileId = (String) value;
                            if (!fileId.isEmpty()) {
                                references.add(new ReferenceInfo(fileId, bizField, refType));
                            }
                        }
                        // 处理多个文件（数组）
                        else if (value instanceof String[]) {
                            String[] fileIds = (String[]) value;
                            for (String fileId : fileIds) {
                                if (fileId != null && !fileId.isEmpty()) {
                                    references.add(new ReferenceInfo(fileId, bizField, refType));
                                }
                            }
                        }
                        // 处理多个文件（List）
                        else if (value instanceof List) {
                            List<?> fileIds = (List<?>) value;
                            for (Object fileId : fileIds) {
                                if (fileId != null) {
                                    references.add(new ReferenceInfo(fileId.toString(), bizField, refType));
                                }
                            }
                        }
                    }
                } catch (IllegalAccessException e) {
                    log.error("读取文件字段失败: field={}", field.getName(), e);
                }
            }
        }

        return references;
    }

    /**
     * 获取表名
     */
    private String getTableName(Object entity) {
        try {
            TableName tableName = entity.getClass().getAnnotation(TableName.class);
            if (tableName != null) {
                return tableName.value();
            }
            return entity.getClass().getSimpleName().toLowerCase();
        } catch (Exception e) {
            log.error("获取表名失败: entity={}", entity.getClass().getSimpleName(), e);
            return null;
        }
    }

    /**
     * 获取实体ID
     */
    private String getEntityId(Object entity) {
        try {
            // 查找 @TableId 字段
            for (Field field : entity.getClass().getDeclaredFields()) {
                if (field.getAnnotation(TableId.class) != null) {
                    field.setAccessible(true);
                    Object id = field.get(entity);
                    if (id != null) {
                        return id.toString();
                    }
                }
            }
            // 默认查找 "id" 字段
            try {
                Field idField = entity.getClass().getDeclaredField("id");
                idField.setAccessible(true);
                Object id = idField.get(entity);
                if (id != null) {
                    return id.toString();
                }
            } catch (NoSuchFieldException e) {
                // ignore
            }
        } catch (Exception e) {
            log.error("获取实体ID失败", e);
        }
        return null;
    }

    /**
     * 删除前查询实体
     */
    private Object getEntityBeforeDelete(ProceedingJoinPoint joinPoint, Object id) {
        try {
            Object service = joinPoint.getTarget();
            Method getByIdMethod = service.getClass().getMethod("getById", Object.class);
            return getByIdMethod.invoke(service, id);
        } catch (Exception e) {
            log.warn("查询实体失败，跳过引用删除: id={}", id, e);
            return null;
        }
    }

    /**
     * 提取业务字段名
     */
    private String extractFieldName(String fieldName) {
        if (fieldName.endsWith("FileIds")) {
            String name = fieldName.substring(0, fieldName.length() - 7);
            return name + "s"; // 复数形式
        } else if (fieldName.endsWith("FileId")) {
            return fieldName.substring(0, fieldName.length() - 6);
        }
        return fieldName;
    }

    /**
     * 为命名约定创建虚拟注解
     */
    private OssV2FileRef createVirtualAnnotation(String fieldName) {
        return new OssV2FileRef() {
            @Override
            public String field() {
                return ""; // 使用extractFieldName提取
            }

            @Override
            public String refType() {
                return "FORMAL";
            }

            @Override
            public Class<? extends Annotation> annotationType() {
                return OssV2FileRef.class;
            }
        };
    }

    /**
     * 引用信息内部类
     */
    private static class ReferenceInfo {
        String objectId;
        String field;
        String refType;

        ReferenceInfo(String objectId, String field, String refType) {
            this.objectId = objectId;
            this.field = field;
            this.refType = refType;
        }
    }
}
