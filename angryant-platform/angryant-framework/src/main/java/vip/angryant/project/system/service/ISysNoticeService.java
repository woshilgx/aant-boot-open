package vip.angryant.project.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import vip.angryant.project.system.entity .SysNotice;

import java.util.List;

/**
 * 公告 服务层
 *
  * @author lgx

 * @date 2020-04-30
 */
public interface ISysNoticeService extends IService<SysNotice> {
    /**
     * 查询公告信息
     *
     * @param noticeId 公告ID
     * @return 公告信息
     */
    public SysNotice selectNoticeById(String noticeId);

    /**
     * 查询公告列表
     *
     * @param notice 公告信息
     * @return 公告集合
     */
    public List<SysNotice> selectNoticeList(SysNotice notice);

    /**
     * 新增公告
     *
     * @param notice 公告信息
     * @return 结果
     */
    public int insertNotice(SysNotice notice);

    /**
     * 修改公告
     *
     * @param notice 公告信息
     * @return 结果
     */
    public int updateNotice(SysNotice notice);

    /**
     * 删除公告信息
     *
     * @param noticeId 公告ID
     * @return 结果
     */
    public int deleteNoticeById(String noticeId);

    /**
     * 批量删除公告信息
     *
     * @param noticeIds 需要删除的公告ID
     * @return 结果
     */
    public int deleteNoticeByIds(String[] noticeIds);

    /**
     * 发送站内消息
     *
     * @param notice 公告信息
     * @return 结果
     */
    public int sendNotice(SysNotice notice);

    /**
     * 查询用户的未读消息数量
     *
     * @param userId 用户ID
     * @return 未读消息数量
     */
    public int selectUnreadCountByUserId(String userId);
}
