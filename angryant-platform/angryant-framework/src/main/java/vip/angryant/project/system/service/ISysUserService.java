package vip.angryant.project.system.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import vip.angryant.framework.service.IBaseService;
import vip.angryant.project.system.dto.SetUserBusyDto;
import vip.angryant.project.system.entity.SysUser;

import java.util.List;

/**
 * 用户 业务层
 *
 * @author lgx
 * @date 2020-04-30
 */
public interface ISysUserService extends IBaseService<SysUser> {


    /**
     * 采用xml 分页
     * <br/>author: lgx
     * <br/>date: 2020/5/2
     *
     * @param page
     * @return com.baomidou.mybatisplus.core.metadata.IPage<vip.angryant.project.system.entity . SysUser>
     */
    public IPage<SysUser> selectUserPage(Page<SysUser> page, SysUser sysUser);

    /**
     * 根据条件分页查询用户列表
     *
     * @param user 用户信息
     * @return 用户信息集合信息
     */
    public List<SysUser> selectUserList(SysUser user);

    /**
     * 通过用户名查询用户
     *
     * @param userName 用户名
     * @return 用户对象信息
     */
    public SysUser selectUserByUserName(String userName);

    /**
     * 通过用户ID查询用户
     *
     * @param userId 用户ID
     * @return 用户对象信息
     */
    public SysUser selectUserById(String userId);

    /**
     * 根据用户ID查询用户所属角色组
     *
     * @param userName 用户名
     * @return 结果
     */
    public String selectUserRoleGroup(String userName);

    /**
     * 根据用户ID查询用户所属岗位组
     *
     * @param userName 用户名
     * @return 结果
     */
    public String selectUserPostGroup(String userName);

    /**
     * 校验用户名称是否唯一
     *
     * @param userName 用户名称
     * @return 结果
     */
    public String checkUserNameUnique(String userName);

    /**
     * 校验手机号码是否唯一
     *
     * @param user 用户信息
     * @return 结果
     */
    public String checkPhoneUnique(SysUser user);

    /**
     * 校验email是否唯一
     *
     * @param user 用户信息
     * @return 结果
     */
    public String checkEmailUnique(SysUser user);

    /**
     * 校验用户是否允许操作
     *
     * @param user 用户信息
     */
    public void checkUserAllowed(SysUser user);

    /**
     * 新增用户信息
     *
     * @param user 用户信息
     * @return 结果
     */
    public int insertUser(SysUser user);

    /**
     * 修改用户信息
     *
     * @param user 用户信息
     * @return 结果
     */
    public int updateUser(SysUser user);

    /**
     * 修改用户状态
     *
     * @param user 用户信息
     * @return 结果
     */
    public int updateUserStatus(SysUser user);

    /**
     * 修改用户基本信息
     *
     * @param user 用户信息
     * @return 结果
     */
    public int updateUserProfile(SysUser user);

    /**
     * 修改用户头像
     *
     * @param userName 用户名
     * @param avatar   头像地址
     * @return 结果
     */
    public boolean updateUserAvatar(String userName, String avatar);

    /**
     * 重置用户密码
     *
     * @param user 用户信息
     * @return 结果
     */
    public int resetPwd(SysUser user);

    /**
     * 重置用户密码
     *
     * @param userName 用户名
     * @param password 密码
     * @return 结果
     */
    public int resetUserPwd(String userName, String oldPass, String password);

    /**
     * 重置用户密码（内部方法，不依赖 SecurityUtils）
     * 用于密码过期等特殊场景，由调用方完成身份验证
     *
     * @param userName 用户名
     * @param newPassword 新密码
     * @return 结果
     */
    public int resetUserPwdInternal(String userName, String newPassword);

    /**
     * 通过用户ID删除用户
     *
     * @param userId 用户ID
     * @return 结果
     */
    public int deleteUserById(String userId);

    /**
     * 批量删除用户信息
     *
     * @param userIds 需要删除的用户ID
     * @return 结果
     */
    public int deleteUserByIds(String[] userIds);

    /**
     * 导入用户数据
     *
     * @param userList        用户数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName        操作用户
     * @return 结果
     */
    public String importUser(List<SysUser> userList, Boolean isUpdateSupport, String operName);

    /**
     * 插入新的系统用户
     * @param id 用户ID
     * @param userName 用户名
     * @param nickName 昵称
     * @param password 密码
     * @param roleCode 角色编码
     * @param roleName 角色名称
     * @return 插入结果，1表示成功，0表示失败
     */
    public int insertNewSysUser(String id, String userName, String nickName, String password, String roleCode, String roleName);

    /**
     * 更新系统用户信息
     * @param id 用户ID
     * @param userName 用户名
     * @param nickName 昵称
     * @param password 密码
     * @param roleCode 角色编码
     * @param roleName 角色名称
     * @return 更新结果，1表示成功，0表示失败
     */
    int updateSysUser(String id, String userName, String nickName, String password, String roleCode, String roleName);

    /**
     * 根据部门ID列表查询用户列表
     * @param deptIds 部门ID列表
     * @return 符合条件的用户列表
     */
    public List<SysUser> findByDeptIds(List<String> deptIds);

    /**
     * 检查用户是否忙碌
     * @param userId 用户ID
     * @return 忙碌状态标识
     */
    String isBusy(String userId);

    /**
     * 获取忙碌信息
     * @return 忙碌信息描述
     */
    String busyInfo();

    /**
     * 设置用户忙碌状态
     * @param userId 用户ID
     * @param busy 忙碌状态值
     */
    void setBusy(String userId, String busy);

    /**
     * 根据用户ID集合设置用户忙碌状态
     * @param data 包含用户ID集合和忙碌状态的DTO对象
     */
    void setBusyByIds(SetUserBusyDto data);

    /**
     * 更新用户状态
     * @param userId 用户ID
     * @param status 用户状态
     */
    void updateUserStatus(String userId, String status);

    /**
     * 根据手机号获取用户信息
     * @param phone 手机号
     * @return 系统用户对象
     */
    SysUser getByPhone(String phone);

    /**
     * 根据用户ID重置密码
     * @param user 包含用户信息的系统用户对象
     * @return 重置结果，1表示成功，0表示失败
     */
    int resetPwdById(SysUser user);

    /**
     * 注册新用户
     * @param sysUser 系统用户对象
     * @return 注册结果，1表示成功，0表示失败
     */
    int registerUser(SysUser sysUser);

    /**
     * 插入用户角色关联信息
     * @param sysUser 系统用户对象
     */
    void insertUserRole(SysUser sysUser);

    /**
     * 根据部门ID获取所有部门领导
     * @param deptId 部门ID
     * @return 部门领导用户列表
     */
    List<SysUser> getAllDeptLeaderByDeptId(String deptId);

    /**
     * 根据手机号获取用户信息（重复方法）
     * @param phone 手机号
     * @return 系统用户对象
     */
    SysUser getUserByPhone(String phone);

    /**
     * 分页查询用户列表（弹框选择）
     * @param page 分页对象
     * @param queryWrapper 查询条件包装器
     * @return 分页用户列表结果
     */
    IPage<SysUser> selectUsers(Page<SysUser> page, QueryWrapper<SysUser> queryWrapper);

    /**
     * 根据角色ID列表查询用户ID列表
     * @param roleIds 角色ID数组
     * @return 用户ID列表
     */
    List<String> selectUserIdsByRoleIds(String[] roleIds);

    /**
     * 根据部门ID列表查询用户列表（包括子部门）
     * @param deptIds 部门ID列表
     * @return 用户列表
     */
    List<SysUser> selectUsersByDeptIds(List<String> deptIds);

    /**
     * 根据用户ID列表查询用户列表（用于显示接收对象）
     * @param userIds 用户ID列表
     * @return 用户列表
     */
    List<SysUser> selectUsersByIds(List<String> userIds);

    /**
     * 更新用户基本信息（昵称、手机号、密码）
     * 密码支持 RSA 解密，由 Service 层统一处理加密逻辑
     *
     * @param userId   用户ID
     * @param nickName 昵称
     * @param phone    手机号
     * @param password 密码（RSA加密密文，为空则不修改密码）
     * @return SysUser 更新后的用户信息
     */
    SysUser updateCustomerUserInfo(String userId, String nickName, String phone, String password);
}

