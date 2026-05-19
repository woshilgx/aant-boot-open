package vip.angryant.project.ossV2.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.angryant.common.exception.CustomException;
import vip.angryant.common.utils.IdUtils;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.project.ossV2.entity.OssV2Object;
import vip.angryant.project.ossV2.entity.OssV2ObjectReference;
import vip.angryant.project.ossV2.mapper.OssV2ObjectMapper;
import vip.angryant.project.ossV2.mapper.OssV2ObjectReferenceMapper;
import vip.angryant.project.ossV2.service.IOssV2ObjectReferenceService;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 文件引用关系服务实现
 *
 * @author lgx
 * @date 2025-01-25
 */
@Slf4j
@Service
public class OssV2ObjectReferenceServiceImpl
    extends ServiceImpl<OssV2ObjectReferenceMapper, OssV2ObjectReference>
    implements IOssV2ObjectReferenceService {

    @Autowired
    private OssV2ObjectReferenceMapper referenceMapper;

    @Autowired
    private OssV2ObjectMapper objectMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createReference(String objectId, String bizTable, String bizId,
                               String bizField, String refType) {
        try {
            // 1. 检查是否已存在（防止重复引用）
            QueryWrapper<OssV2ObjectReference> checkWrapper = new QueryWrapper<>();
            checkWrapper.eq("object_id", objectId)
                      .eq("biz_table", bizTable)
                      .eq("biz_id", bizId);
            if (StringUtils.isNotBlank(bizField)) {
                checkWrapper.eq("biz_field", bizField);
            }

            long count = referenceMapper.selectCount(checkWrapper);
            if (count > 0) {
                log.debug("引用关系已存在，跳过: objectId={}, bizTable={}, bizId={}",
                    objectId, bizTable, bizId);
                return; // 已存在，不重复创建
            }

            // 2. 创建引用记录
            OssV2ObjectReference reference = new OssV2ObjectReference();
            reference.setId(IdUtils.fastUUID());
            reference.setObjectId(objectId);
            reference.setBizTable(bizTable);
            reference.setBizId(bizId);
            reference.setBizField(bizField);
            reference.setRefType(refType);
            reference.setCreateTime(new java.util.Date());

            referenceMapper.insert(reference);

            // 3. 更新文件引用计数
            updateRefCount(objectId, 1);

            log.info("引用关系创建成功: objectId={}, bizTable={}, bizId={}",
                objectId, bizTable, bizId);

        } catch (Exception e) {
            log.error("创建引用关系失败: objectId={}, bizTable={}, bizId={}",
                objectId, bizTable, bizId, e);
            throw new CustomException("创建引用关系失败");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchCreateReferences(List<String> objectIds, String bizTable, String bizId,
                                   String bizField, String refType) {
        try {
            for (String objectId : objectIds) {
                createReference(objectId, bizTable, bizId, bizField, refType);
            }

            log.info("批量创建引用关系成功: count={}, bizTable={}, bizId={}",
                objectIds.size(), bizTable, bizId);

        } catch (Exception e) {
            log.error("批量创建引用关系失败", e);
            throw new CustomException("批量创建引用关系失败");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<String> removeReferences(String bizTable, String bizId) {
        try {
            // 1. 查询所有引用
            QueryWrapper<OssV2ObjectReference> wrapper = new QueryWrapper<>();
            wrapper.eq("biz_table", bizTable)
                   .eq("biz_id", bizId);

            List<OssV2ObjectReference> references = referenceMapper.selectList(wrapper);

            if (references.isEmpty()) {
                return new ArrayList<>();
            }

            // 2. 提取所有文件ID（去重）
            List<String> objectIds = references.stream()
                .map(OssV2ObjectReference::getObjectId)
                .distinct()
                .collect(Collectors.toList());

            // 3. 删除引用记录
            referenceMapper.delete(wrapper);

            // 4. 更新文件引用计数
            List<String> canDeleteIds = new ArrayList<>();
            for (String objectId : objectIds) {
                // 统计剩余引用数
                QueryWrapper<OssV2ObjectReference> countWrapper = new QueryWrapper<>();
                countWrapper.eq("object_id", objectId);
                long remainingCount = referenceMapper.selectCount(countWrapper);

                if (remainingCount == 0) {
                    // 无引用了，可以删除
                    canDeleteIds.add(objectId);
                    // 更新owner_can_delete = 1
                    OssV2Object ossObject = objectMapper.selectById(objectId);
                    if (ossObject != null) {
                        ossObject.setOwnerCanDelete(1);
                        ossObject.setRefCount(0);
                        objectMapper.updateById(ossObject);
                    }
                } else {
                    // 还有引用，更新计数
                    OssV2Object ossObject = objectMapper.selectById(objectId);
                    if (ossObject != null) {
                        ossObject.setRefCount((int) remainingCount);
                        objectMapper.updateById(ossObject);
                    }
                }
            }

            log.info("删除引用关系成功: bizTable={}, bizId={}, 可物理删除的文件数={}",
                bizTable, bizId, canDeleteIds.size());

            return canDeleteIds;

        } catch (Exception e) {
            log.error("删除引用关系失败: bizTable={}, bizId={}", bizTable, bizId, e);
            throw new CustomException("删除引用关系失败");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeReference(String objectId, String bizTable, String bizId) {
        try {
            // 1. 删除引用记录
            QueryWrapper<OssV2ObjectReference> wrapper = new QueryWrapper<>();
            wrapper.eq("object_id", objectId)
                   .eq("biz_table", bizTable)
                   .eq("biz_id", bizId);

            referenceMapper.delete(wrapper);

            // 2. 更新引用计数
            QueryWrapper<OssV2ObjectReference> countWrapper = new QueryWrapper<>();
            countWrapper.eq("object_id", objectId);
            long remainingCount = referenceMapper.selectCount(countWrapper);

            if (remainingCount == 0) {
                // 无引用了
                OssV2Object ossObject = objectMapper.selectById(objectId);
                if (ossObject != null) {
                    ossObject.setOwnerCanDelete(1);
                    ossObject.setRefCount(0);
                    objectMapper.updateById(ossObject);
                }
            } else {
                // 还有引用
                OssV2Object ossObject = objectMapper.selectById(objectId);
                if (ossObject != null) {
                    ossObject.setRefCount((int) remainingCount);
                    objectMapper.updateById(ossObject);
                }
            }

            log.info("删除引用关系成功: objectId={}, bizTable={}, bizId={}",
                objectId, bizTable, bizId);

        } catch (Exception e) {
            log.error("删除引用关系失败: objectId={}, bizTable={}, bizId={}",
                objectId, bizTable, bizId, e);
            throw new CustomException("删除引用关系失败");
        }
    }

    @Override
    public boolean canOwnerDelete(String objectId) {
        try {
            OssV2Object ossObject = objectMapper.selectById(objectId);
            if (ossObject == null) {
                return false;
            }

            // 检查owner_can_delete字段
            return ossObject.getOwnerCanDelete() != null &&
                   ossObject.getOwnerCanDelete() == 1;

        } catch (Exception e) {
            log.error("检查是否可删除失败: objectId={}", objectId, e);
            return false;
        }
    }

    @Override
    public List<OssV2ObjectReference> getReferences(String objectId) {
        try {
            QueryWrapper<OssV2ObjectReference> wrapper = new QueryWrapper<>();
            wrapper.eq("object_id", objectId)
                   .orderByDesc("create_time");

            return referenceMapper.selectList(wrapper);

        } catch (Exception e) {
            log.error("获取引用列表失败: objectId={}", objectId, e);
            return new ArrayList<>();
        }
    }

    @Override
    public boolean checkExists(String objectId, String bizTable, String bizId) {
        try {
            QueryWrapper<OssV2ObjectReference> wrapper = new QueryWrapper<>();
            wrapper.eq("object_id", objectId);

            if (StringUtils.isNotBlank(bizTable)) {
                wrapper.eq("biz_table", bizTable);
            }
            if (StringUtils.isNotBlank(bizId)) {
                wrapper.eq("biz_id", bizId);
            }

            return referenceMapper.selectCount(wrapper) > 0;

        } catch (Exception e) {
            log.error("检查引用是否存在失败: objectId={}, bizTable={}, bizId={}",
                objectId, bizTable, bizId, e);
            return false;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRefCount(String objectId, int delta) {
        try {
            OssV2Object ossObject = objectMapper.selectById(objectId);
            if (ossObject == null) {
                return;
            }

            int currentCount = ossObject.getRefCount() != null ? ossObject.getRefCount() : 0;
            int newCount = currentCount + delta;

            ossObject.setRefCount(newCount);

            // 更新owner_can_delete
            if (newCount > 0) {
                ossObject.setOwnerCanDelete(0); // 有引用，禁止所有者删除
            } else {
                ossObject.setOwnerCanDelete(1); // 无引用，允许所有者删除
            }

            objectMapper.updateById(ossObject);

            log.debug("更新引用计数成功: objectId={}, delta={}, newCount={}",
                objectId, delta, newCount);

        } catch (Exception e) {
            log.error("更新引用计数失败: objectId={}, delta={}", objectId, delta, e);
            throw new CustomException("更新引用计数失败");
        }
    }

    @Override
    public List<OssV2ObjectReference> queryReferencesByBiz(String bizTable, String bizId) {
        try {
            // 1. 查询引用关系
            QueryWrapper<OssV2ObjectReference> wrapper = new QueryWrapper<>();
            wrapper.eq("biz_table", bizTable)
                   .eq("biz_id", bizId)
                   .orderByDesc("create_time");

            List<OssV2ObjectReference> references = referenceMapper.selectList(wrapper);

            if (references.isEmpty()) {
                return references;
            }

            // 2. 为每个引用关系填充文件信息
            for (OssV2ObjectReference reference : references) {
                if (StringUtils.isNotBlank(reference.getObjectId())) {
                    OssV2Object ossObject = objectMapper.selectById(reference.getObjectId());
                    if (ossObject != null) {
                        // 将文件信息设置到引用对象中（通过扩展字段）
                        reference.setFileName(ossObject.getFileName());
                        reference.setFileType(ossObject.getFileType());
                        reference.setFileSize(ossObject.getFileSize());
                    }
                }
            }

            log.info("查询业务引用关系成功: bizTable={}, bizId={}, count={}",
                bizTable, bizId, references.size());

            return references;

        } catch (Exception e) {
            log.error("查询业务引用关系失败: bizTable={}, bizId={}", bizTable, bizId, e);
            throw new CustomException("查询业务引用关系失败");
        }
    }
}
