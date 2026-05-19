package vip.angryant.project.ossV2.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.springframework.stereotype.Repository;
import vip.angryant.framework.aspectj.lang.annotation.CrudDataScope;
import vip.angryant.project.ossV2.entity.OssV2Folder;

import java.util.List;

/**
 * 文件夹Mapper接口
 *
 * @author lgx
 * @date 2025-01-25
 */
@Repository
@CrudDataScope(moduleName = "ossV2:folder", module = "文件夹")
public interface OssV2FolderMapper extends BaseMapper<OssV2Folder> {

    /**
     * 查询所有有文件的用户及其用户名（LEFT JOIN sys_user）
     * @return 用户文件夹列表（包含 userName）
     */
    List<OssV2Folder> selectUsersWithNames();
}
