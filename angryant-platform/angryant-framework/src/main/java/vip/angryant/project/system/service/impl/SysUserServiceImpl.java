package vip.angryant.project.system.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.angryant.common.constant.UserConstants;
import vip.angryant.common.exception.BaseException;
import vip.angryant.common.exception.CustomException;
import vip.angryant.common.utils.*;
import vip.angryant.framework.aspectj.lang.annotation.DataScope;
import vip.angryant.framework.redis.RedisCache;
import vip.angryant.framework.security.service.TokenService;
import vip.angryant.framework.service.impl.BaseServiceImpl;
import vip.angryant.project.system.dto.SetUserBusyDto;
import vip.angryant.project.system.entity.*;
import vip.angryant.project.system.event.*;
import vip.angryant.project.system.mapper.*;
import vip.angryant.project.system.service.ISysConfigService;
import vip.angryant.project.system.service.ISysRoleService;
import vip.angryant.project.system.service.ISysUserService;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 用户 业务层处理
 *
 * @author lgx
 * @date 2020-04-30
 */
@Service
public class SysUserServiceImpl extends BaseServiceImpl<SysUserMapper, SysUser> implements ISysUserService {
    public static final String CRM_USER_IS_BUTY = "CRM_USER_IS_BUTY_";
    private static final Logger log = LoggerFactory.getLogger(SysUserServiceImpl.class);
    @Autowired
    private SysUserMapper userMapper;
    @Autowired
    private SysRoleMapper roleMapper;
    @Autowired
    private SysPostMapper postMapper;
    @Autowired
    private SysDeptMapper deptMapper;
    @Autowired
    private SysUserRoleMapper userRoleMapper;
    @Autowired
    private SysUserPostMapper userPostMapper;
    @Autowired
    private ISysConfigService configService;
    @Autowired
    private ISysRoleService roleService;
    @Autowired
    private RedisCache redisCache;


    @Autowired
    private ApplicationEventPublisher applicationEventPublisher;

    @Autowired
    private ApplicationContext applicationContext;


    @Autowired
    private TokenService tokenService;


    @Override
    @DataScope(deptAlias = "dept", userAlias = "su", selectTabelAlias = "u")
    public IPage<SysUser> selectUserPage(Page<SysUser> page, SysUser sysUser) {

        //超级管理员查询所以部门，其他只能查看到当前部门以及部门一下数据
        if (SecurityUtils.getUsername().equals("admin") ||
                SecurityUtils.isAdmin(SecurityUtils.getUserId()) || sysUser.getSearchAll()){
            return userMapper.selectUserPage(page, sysUser);
        }else{
            if (StringUtils.isBlank(sysUser.getDeptId())){
                String deptId = SecurityUtils.getLoginUser().getUser().getDeptId();
                if(StringUtils.isBlank(deptId)){
                    return new Page<>();
                }else{
                    sysUser.setDeptId(deptId);
                }
            }else{
                sysUser.setDeptId(sysUser.getDeptId());
            }
            return userMapper.selectUserPage(page, sysUser);
        }

    }

    /**
     * 根据条件分页查询用户列表
     *
     * @param user 用户信息
     * @return 用户信息集合信息
     */
    @Override
    @DataScope(deptAlias = "dept", userAlias = "su", selectTabelAlias = "u")
    public List<SysUser> selectUserList(SysUser user) {
        return userMapper.selectUserList(user);
    }

    /**
     * 通过用户名查询用户
     *
     * @param userName 用户名
     * @return 用户对象信息
     */
    @Override
    public SysUser selectUserByUserName(String userName) {
        return userMapper.selectUserByUserName(userName);
    }

    /**
     * 通过用户ID查询用户
     *
     * @param userId 用户ID
     * @return 用户对象信息
     */
    @Override
    public SysUser selectUserById(String userId) {
        return userMapper.selectUserById(userId);
    }

    /**
     * 查询用户所属角色组
     *
     * @param userName 用户名
     * @return 结果
     */
    @Override
    public String selectUserRoleGroup(String userName) {
        List<SysRole> list = roleMapper.selectRolesByUserName(userName);
        StringBuffer idsStr = new StringBuffer();
        for (SysRole role : list) {
            idsStr.append(role.getRoleName()).append(",");
        }
        if (StringUtils.isNotEmpty(idsStr.toString())) {
            return idsStr.substring(0, idsStr.length() - 1);
        }
        return idsStr.toString();
    }

    /**
     * 查询用户所属岗位组
     *
     * @param userName 用户名
     * @return 结果
     */
    @Override
    public String selectUserPostGroup(String userName) {
        List<SysPost> list = postMapper.selectPostsByUserName(userName);
        StringBuffer idsStr = new StringBuffer();
        for (SysPost post : list) {
            idsStr.append(post.getPostName()).append(",");
        }
        if (StringUtils.isNotEmpty(idsStr.toString())) {
            return idsStr.substring(0, idsStr.length() - 1);
        }
        return idsStr.toString();
    }

    /**
     * 校验用户名称是否唯一
     *
     * @param userName 用户名称
     * @return 结果
     */
    @Override
    public String checkUserNameUnique(String userName) {
        int count = userMapper.checkUserNameUnique(userName);
        if (count > 0) {
            return UserConstants.NOT_UNIQUE;
        }
        return UserConstants.UNIQUE;
    }

    /**
     * 校验用户名称手机是否唯一（如果为空，不进行验证）
     *
     * @param user 用户信息
     * @return
     */
    @Override
    public String checkPhoneUnique(SysUser user) {
        //手机号码为空不进行验证 add for lgx 20210615
        if (StringUtils.isBlank(user.getPhonenumber())) {
            return UserConstants.UNIQUE;
        }
        String userId = StringUtils.isNull(user.getUserId()) ? "" : user.getUserId();
        SysUser info = userMapper.checkPhoneUnique(user.getPhonenumber());
        if (StringUtils.isNotNull(info) && !StringUtils.equals(info.getUserId(), userId)) {
            return UserConstants.NOT_UNIQUE;
        }
        return UserConstants.UNIQUE;
    }

    /**
     * 校验email是否唯一
     *
     * @param user 用户信息
     * @return
     */
    @Override
    public String checkEmailUnique(SysUser user) {
        if (StringUtils.isBlank(user.getEmail())) {
            return UserConstants.UNIQUE;
        }
        String userId = StringUtils.isNull(user.getUserId()) ? "" : user.getUserId();
        SysUser info = userMapper.checkEmailUnique(user.getEmail());
        if (StringUtils.isNotNull(info) && !StringUtils.equals(info.getUserId(), userId)) {
            return UserConstants.NOT_UNIQUE;
        }
        return UserConstants.UNIQUE;
    }

    /**
     * 校验用户是否允许操作
     *
     * @param user 用户信息
     */
    @Override
    public void checkUserAllowed(SysUser user) {
        //if (StringUtils.isNotNull(user.getUserId()) && user.isAdmin()) {
        //   throw new CustomException("不允许操作超级管理员用户");
        //}
    }

    /**
     * 新增保存用户信息
     *
     * @param user 用户信息ISendAliyunSmsService
     * @return 结果
     */
    @Override
    @Transactional
    public int insertUser(SysUser user) {
        if (StringUtils.isBlank(user.getUserId())) {
            user.setUserId(IdUtil.simpleUUID());
        }
        // 新增用户信息
        int rows = userMapper.insertUser(user);
        AdduserEvent event = new AdduserEvent(this, user);
        applicationEventPublisher.publishEvent(event);
        // 新增用户岗位关联
        insertUserPost(user);
        // 新增用户与角色管理
        insertUserRole(user);
        return rows;
    }

    /**
     * 修改保存用户信息
     *
     * @param user 用户信息
     * @return 结果
     */
    @Override
    @Transactional
    public int updateUser(SysUser user) {

        SysUser oldUser = this.baseMapper.selectById(user.getUserId());
        String userId = user.getUserId();
        // 删除用户与角色关联
        userRoleMapper.deleteUserRoleByUserId(userId);
        // 新增用户与角色管理
        insertUserRole(user);
        // 删除用户与岗位关联
        userPostMapper.deleteUserPostByUserId(userId);
        // 新增用户与岗位管理
        insertUserPost(user);

        int ret = userMapper.updateUser(user);


        UpdateuserEvent event = new UpdateuserEvent(this, user, oldUser);
        applicationEventPublisher.publishEvent(event);

        return ret;
    }

    /**
     * 修改用户状态
     *
     * @param user 用户信息
     * @return 结果
     */
    @Override
    public int updateUserStatus(SysUser user) {
        SysUser old = this.baseMapper.selectById(user.getUserId());
        if (!old.getStatus().equalsIgnoreCase(user.getStatus())) {
            applicationEventPublisher.publishEvent(new UserStatusChangeEvent(this, user, old));
        }
        return userMapper.updateUser(user);
    }

    /**
     * 修改用户基本信息
     *
     * @param user 用户信息
     * @return 结果
     */
    @Override
    public int updateUserProfile(SysUser user) {
        return userMapper.updateUser(user);
    }

    /**
     * 修改用户头像
     *
     * @param userName 用户ID
     * @param avatar   头像地址
     * @return 结果
     */
    @Override
    public boolean updateUserAvatar(String userName, String avatar) {
        return userMapper.updateUserAvatar(userName, avatar) > 0;
    }

    /**
     * 重置用户密码
     *
     * @param user 用户信息
     * @return 结果
     */
    @Override
    public int resetPwd(SysUser user) {

        if("1".equals(user.getUserId())){
            throw new CustomException("不允许修改");
        }


        if (StringUtils.isBlank(user.getUserName()) && StringUtils.isBlank(user.getUserId())) {
            throw new CustomException("用户名不允许为空");
        }
        if (StringUtils.isBlank(user.getPassword())) {
            throw new CustomException("密码不允许为空");
        }

        String password = SecurityUtils.encryptPassword(user.getPassword());
        if (StringUtils.isNotBlank(user.getUserId())) {
            applicationContext.publishEvent(new UserPassworChangedEvent(this, user.getUserId(), null, user.getPassword(),password));
            return this.userMapper.updatePasswordByUserId(user.getUserId(), password);
        }
        int ret = userMapper.resetUserPwd(user.getUserName(), password);
        applicationContext.publishEvent(new UserPassworChangedEvent(this, user.getUserId(), null, user.getPassword(),password));

        return ret;
    }

    /**
     * 重置用户密码 修改自己的密码
     *
     * @param userName    用户名
     * @param newPassword 密码
     * @return 结果
     */
    @Override
    @Transactional
    public int resetUserPwd(String userName, String oldPassword, String newPassword) {

        if(StringUtils.isBlank(SecurityUtils.getUsername())){
            throw new CustomException("获取用户账户异常");
        }
        if(!SecurityUtils.getUsername().equals(userName) ){
            throw new CustomException("不允许修改密码");
        }
        SysUser user = this.selectUserByUserName(userName);
        String newPass = PasswordUtil.encryptPassword(newPassword);
        if (!SecurityUtils.matchesPassword(oldPassword, user.getPassword())) {
            throw new BaseException("修改密码失败，旧密码错误");
        }
        if (SecurityUtils.matchesPassword(newPassword, user.getPassword())) {
            throw new BaseException("新密码不能与旧密码相同");
        }

        // 是否开启了密码过期时间验证  add by xhq
        int passwordExpirationTime = PropertiesUtil.get("angryant.passwordExpirationTime", Integer.class, 0);
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DATE, passwordExpirationTime);
//        int ret = userMapper.resetUserPwd1(userName, password,c.getTime());
        user.setPasswordTimeout(c.getTime());
        user.setPassword(newPass);
        boolean ret = this.updateById(user);
        applicationContext.publishEvent(new UserPassworChangedEvent(this, user.getUserId(), oldPassword, newPassword,newPass));
        return ret ? 1 : 0;

    }

    /**
     * 重置用户密码（内部方法，不依赖 SecurityUtils）
     * 用于密码过期等特殊场景，由调用方完成身份验证
     *
     * @param userName    用户名
     * @param newPassword 新密码
     * @return 结果
     */
    @Transactional
    public int resetUserPwdInternal(String userName, String newPassword) {
        // 查询用户
        SysUser user = this.selectUserByUserName(userName);
        if (user == null) {
            throw new BaseException("用户不存在");
        }

        // 加密新密码
        String newPass = PasswordUtil.encryptPassword(newPassword);

        // 是否开启了密码过期时间验证
        int passwordExpirationTime = PropertiesUtil.get("angryant.passwordExpirationTime", Integer.class, 0);
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DATE, passwordExpirationTime);

        // 更新密码
        user.setPasswordTimeout(c.getTime());
        user.setPassword(newPass);
        boolean ret = this.updateById(user);

        // 发布密码修改事件
        applicationContext.publishEvent(new UserPassworChangedEvent(this, user.getUserId(), null, newPassword, newPass));

        return ret ? 1 : 0;
    }

    /**
     * 新增用户角色信息
     *
     * @param user 用户对象
     */
    @Override
    public void insertUserRole(SysUser user) {
        String[] roles = user.getRoleIds();
        if (StringUtils.isNotNull(roles)) {
            // 新增用户与角色管理
            List<SysUserRole> list = new ArrayList<SysUserRole>();
            for (String roleId : roles) {
                SysUserRole ur = new SysUserRole();
                ur.setUserId(user.getUserId());
                ur.setRoleId(roleId);
                list.add(ur);
            }
            if (list.size() > 0) {
                userRoleMapper.batchUserRole(list);
            }
        }
    }

    // 获取当前部门的领导和上级领导
    @Override
    public List<SysUser> getAllDeptLeaderByDeptId(String deptId) {
        SysDept  dept = deptMapper.selectById(deptId);

        LambdaQueryWrapper<SysDept> ew = new LambdaQueryWrapper<>();
        ew.apply("find_in_set(dept_id,{0})",dept.getAncestors());
        List<SysDept> deptList = deptMapper.selectList(ew);
        if(deptList.isEmpty()){
            return new ArrayList<>();
        }
        List<String> userIdList = new ArrayList<>();

        for (SysDept d : deptList) {
            if(StringUtils.isNotBlank(d.getLeader())){
                userIdList.addAll(Arrays.asList(d.getLeader().split(",")));
            }
        }

        if(StringUtils.isNotBlank(dept.getLeader())){
            userIdList.addAll(Arrays.asList(dept.getLeader().split(",")));
        }

        if(userIdList.isEmpty()){
            return new ArrayList<>();
        }


        return this.baseMapper.selectBatchIds(userIdList);
    }

    @Override
    public SysUser getUserByPhone(String phone) {
        LambdaQueryWrapper<SysUser> ew = new LambdaQueryWrapper<>();
        ew.eq(SysUser::getPhonenumber,phone);
        ew.last("limit 1");
        return this.getOne(ew);
    }

    /**
     * 分页查询用户列表（弹框选择）
     * @param page 分页对象
     * @param queryWrapper 查询条件包装器
     * @return 分页用户列表结果
     */
    @Override
    public IPage<SysUser> selectUsers(Page<SysUser> page, QueryWrapper<SysUser> queryWrapper) {
        queryWrapper.eq("u.del_flag","0");
        return userMapper.selectUsers(page, queryWrapper);
    }


    /**
     * 新增用户岗位信息
     *
     * @param user 用户对象
     */
    public void insertUserPost(SysUser user) {
        String[] posts = user.getPostIds();
        if (StringUtils.isNotNull(posts)) {
            // 新增用户与岗位管理
            List<SysUserPost> list = new ArrayList<SysUserPost>();
            for (String postId : posts) {
                SysUserPost up = new SysUserPost();
                up.setUserId(user.getUserId());
                up.setPostId(postId);
                list.add(up);
            }
            if (list.size() > 0) {
                userPostMapper.batchUserPost(list);
            }
        }
    }

    /**
     * 通过用户ID删除用户
     *
     * @param userId 用户ID
     * @return 结果
     */
    @Override
    @Transactional
    public int deleteUserById(String userId) {
        // 删除用户与角色关联
        userRoleMapper.deleteUserRoleByUserId(userId);
        // 删除用户与岗位表
        userPostMapper.deleteUserPostByUserId(userId);
        applicationContext.publishEvent(new DeleteUserEvent(this,userId));
        return userMapper.deleteUserById(userId);
    }

    /**
     * 批量删除用户信息
     *
     * @param userIds 需要删除的用户ID
     * @return 结果
     */
    @Override
    @Transactional
    public int deleteUserByIds(String[] userIds) {
        for (String userId : userIds) {
            checkUserAllowed(new SysUser(userId));
        }

        for (String userId : userIds) {
            // 删除用户与角色关联
            userRoleMapper.deleteUserRoleByUserId(userId);
            // 删除用户与岗位表
            userPostMapper.deleteUserPostByUserId(userId);
            this.applicationContext.publishEvent(new DeleteUserEvent(this, userId));
        }
        return userMapper.deleteUserByIds(userIds);
    }

    /**
     * 导入用户数据
     *
     * @param userList        用户数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName        操作用户
     * @return 结果
     */
    @Override
    public String importUser(List<SysUser> userList, Boolean isUpdateSupport, String operName) {
        if (StringUtils.isNull(userList) || userList.size() == 0) {
            throw new CustomException("导入用户数据不能为空！");
        }
        int successNum = 0;
        int failureNum = 0;
        StringBuilder successMsg = new StringBuilder();
        StringBuilder failureMsg = new StringBuilder();
        String password = configService.selectConfigByKey("sys.user.initPassword");
        for (SysUser user : userList) {
            try {
                // 验证是否存在这个用户
                SysUser u = userMapper.selectUserByUserName(user.getUserName());
                if (StringUtils.isNull(u)) {
                    user.setPassword(SecurityUtils.encryptPassword(password));
                    user.setCreateBy(operName);
                    this.insertUser(user);
                    successNum++;
                    successMsg.append("<br/>" + successNum + "、账号 " + user.getUserName() + " 导入成功");
                } else if (isUpdateSupport) {
                    user.setUpdateBy(operName);
                    this.updateUser(user);
                    successNum++;
                    successMsg.append("<br/>" + successNum + "、账号 " + user.getUserName() + " 更新成功");
                } else {
                    failureNum++;
                    failureMsg.append("<br/>" + failureNum + "、账号 " + user.getUserName() + " 已存在");
                }
            } catch (Exception e) {
                failureNum++;
                String msg = "<br/>" + failureNum + "、账号 " + user.getUserName() + " 导入失败：";
                failureMsg.append(msg + e.getMessage());
                log.error(msg, e);
            }
        }
        if (failureNum > 0) {
            failureMsg.insert(0, "很抱歉，导入失败！共 " + failureNum + " 条数据格式不正确，错误如下：");
            throw new CustomException(failureMsg.toString());
        } else {
            successMsg.insert(0, "恭喜您，数据已全部导入成功！共 " + successNum + " 条，数据如下：");
        }
        return successMsg.toString();
    }

    @Override
    public int insertNewSysUser(String id, String userName, String nickName, String password, String roleCode, String roleName) {

        if (StringUtils.isBlank(userName)) {
            throw new RuntimeException("创建用户失败，用户名不能为空");
        }

        if (StringUtils.isBlank(password)) {
            throw new RuntimeException("创建用户失败，用户密码不能为空");
        }

        if (StringUtils.isBlank(roleCode)) {
            throw new RuntimeException("创建用户失败，用户密码不能为空");
        }

        if (StringUtils.isBlank(id)) {
            id = UUID.randomUUID().toString().replaceAll("-", "");
        }

        SysUser user = new SysUser();
        user.setUserId(id);
        user.setNickName(nickName);
        user.setUserName(userName);
        user.setPassword(SecurityUtils.encryptPassword(password));
        int r = this.insertUser(user);

        if (r != 1) {
            throw new RuntimeException("创建用户失败");
        }

        // 创建角色
        QueryWrapper<SysRole> wrapper = new QueryWrapper<>();
        wrapper.eq("role_key", roleCode);
        wrapper.eq("del_flag", "0");
        wrapper.last("limit 1");
        SysRole role = roleService.getOne(wrapper);
        if (role == null) {
            role = new SysRole();
            role.setRoleId(IdUtils.fastUUID());
            role.setRoleKey(roleCode);
            role.setRoleName(roleName);
            role.setDelFlag("0");

            r = roleService.insertRole(role);
            if (r != 1) {
                throw new RuntimeException("创建用户失败");
            }
        }

        // 绑定用户和角色关系
        SysUserRole userRole = new SysUserRole();
        userRole.setRoleId(role.getRoleId());
        userRole.setUserId(user.getUserId());
        r = userRoleMapper.insert(userRole);
        if (r != 1) {
            throw new RuntimeException("创建用户失败");
        }

        return 1;
    }

    @Override
    public int updateSysUser(String id, String userName, String nickName, String password, String roleCode, String roleName) {
        if (StringUtils.isBlank(userName)) {
            throw new RuntimeException("创建用户失败，用户名不能为空");
        }

        if (StringUtils.isBlank(password)) {
            throw new RuntimeException("创建用户失败，用户密码不能为空");
        }

        if (StringUtils.isBlank(roleCode)) {
            throw new RuntimeException("创建用户失败，用户密码不能为空");
        }

        if (StringUtils.isBlank(id)) {
            id = UUID.randomUUID().toString().replaceAll("-", "");
        }

        SysUser user = new SysUser();
        user.setUserId(id);
        user.setNickName(nickName);
        user.setUserName(userName);
        user.setPassword(password);
        boolean ret = this.updateById(user);

        int r = 0;
        if (ret == false) {
            r = this.insertUser(user);
            if (r <= 0) {
                throw new RuntimeException("创建用户失败");
            }

        }

        // 创建角色
        QueryWrapper<SysRole> wrapper = new QueryWrapper<>();
        wrapper.eq("role_key", roleCode);
        wrapper.eq("del_flag", "0");
        wrapper.last("limit 1");
        SysRole role = roleService.getOne(wrapper);
        if (role == null) {
            role = new SysRole();
            role.setRoleId(IdUtils.fastUUID());
            role.setRoleKey(roleCode);
            role.setRoleName(roleName);
            role.setDelFlag("0");

            r = roleService.insertRole(role);
            if (r != 1) {
                throw new RuntimeException("创建用户失败");
            }
        }


        QueryWrapper<SysUserRole> ew = new QueryWrapper<>();
        ew.eq("role_id", role.getRoleId());
        ew.eq("user_id", user.getUserId());
        Long count = userRoleMapper.selectCount(ew);
        if (count <= 0) {
            // 绑定用户和角色关系
            SysUserRole userRole = new SysUserRole();
            userRole.setRoleId(role.getRoleId());
            userRole.setUserId(user.getUserId());
            r = userRoleMapper.insert(userRole);
            if (r != 1) {
                throw new RuntimeException("创建用户失败");
            }
        }


        return 1;
    }

    //
    @Override
    public List<SysUser> findByDeptIds(List<String> deptIds) {

        return this.baseMapper.findByDeptIds(deptIds);
    }

    @Override
    public String isBusy(String userId) {
        String key = CRM_USER_IS_BUTY + userId;
        String value = redisCache.getCacheObject(key);
        if (StringUtils.isNotBlank(value) && "1".equalsIgnoreCase(value)) {
            return "1";
        }

        return "0";
    }

    @Override
    public String busyInfo() {
        String userId = SecurityUtils.getLoginUser().getUser().getUserId();
        String key = CRM_USER_IS_BUTY + userId;
        String value = redisCache.getCacheObject(key);

        if (StringUtils.isNotBlank(value) && "1".equalsIgnoreCase(value)) {
            return "1";
        }

        return "0";
    }

    @Override
    public void setBusy(String userId, String busy) {
        String key = CRM_USER_IS_BUTY + userId;
        if ("1".equalsIgnoreCase(busy)) {
            redisCache.setCacheObject(key, "1");
        } else {
            redisCache.setCacheObject(key, "0");
        }
    }

    @Override
    public void setBusyByIds(SetUserBusyDto data) {
        data.getIdList().forEach(i -> {
            this.setBusy(i, data.getBusy());
        });
    }

    @Override
    public void updateUserStatus(String userId, String status) {
        this.baseMapper.updateUserStatus(userId, status);
    }

    @Override
    public SysUser getByPhone(String phone) {
        return baseMapper.getByPhone(phone);
    }

    @Override
    public int resetPwdById(SysUser user) {
        user.setPassword(SecurityUtils.encryptPassword(user.getPassword()));
        return this.baseMapper.updatePasswordByUserId(user.getUserId(), user.getPassword());
    }

    @Override
    public int registerUser(SysUser sysUser) {
        return userMapper.insertUser(sysUser);
    }

    /**
     * 根据角色ID列表查询用户ID列表
     * 通过现有的selectUserList方法，传入roleIds参数实现
     *
     * @param roleIds 角色ID数组
     * @return 用户ID列表
     */
    @Override
    public List<String> selectUserIdsByRoleIds(String[] roleIds) {
        if (roleIds == null || roleIds.length == 0) {
            return new ArrayList<>();
        }

        // 构造查询条件，使用roleIds参数
        SysUser queryUser = new SysUser();
        queryUser.setRoleIds(roleIds);
        queryUser.setDelFlag("0");
        queryUser.setStatus("0");  // 只查询启用状态的用户

        // 调用现有的selectUserList方法
        List<SysUser> userList = userMapper.selectUserList(queryUser);

        // 提取用户ID列表
        return userList.stream()
                .map(SysUser::getUserId)
                .collect(Collectors.toList());
    }

    /**
     * 根据部门ID列表查询用户列表（包括子部门）
     * 通过现有的findByDeptIds方法实现，该方法已包含子部门查询逻辑
     *
     * @param deptIds 部门ID列表
     * @return 用户列表
     */
    @Override
    public List<SysUser> selectUsersByDeptIds(List<String> deptIds) {
        if (deptIds == null || deptIds.isEmpty()) {
            return new ArrayList<>();
        }

        // 调用现有的findByDeptIds方法（已包含子部门查询逻辑）
        List<SysUser> userList = this.baseMapper.findByDeptIds(deptIds);

        // 过滤掉已删除和禁用的用户
        return userList.stream()
                .filter(user -> "0".equals(user.getDelFlag()) && "0".equals(user.getStatus()))
                .collect(Collectors.toList());
    }

    /**
     * 根据用户ID列表查询用户列表（用于显示接收对象）
     * 使用 MyBatis-Plus 的 selectBatchIds 方法批量查询
     *
     * @param userIds 用户ID列表
     * @return 用户列表
     */
    @Override
    public List<SysUser> selectUsersByIds(List<String> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return new ArrayList<>();
        }

        // 使用 MyBatis-Plus 的 selectBatchIds 方法批量查询
        return this.baseMapper.selectBatchIds(userIds);
    }

    @Autowired
    private AngryantRSAUtil rsaUtil;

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
    @Override
    @Transactional(rollbackFor = Exception.class)
    public SysUser updateCustomerUserInfo(String userId, String nickName, String phone, String password) {
        SysUser sysUser = new SysUser();
        sysUser.setUserId(userId);
        sysUser.setNickName(nickName);
        sysUser.setPhonenumber(phone);

        // 密码处理
        if (StringUtils.isNotBlank(password)) {
            // 检查是否开启 RSA 加密
            Boolean openEncryption = PropertiesUtil.get("angryant.openEncrytion", Boolean.class, false);
            if (openEncryption) {
                password = rsaUtil.decryptFromBase64(password);
            }
            // BCrypt 加密
            sysUser.setPassword(SecurityUtils.encryptPassword(password));
        }

        this.updateUser(sysUser);

        return this.selectUserById(userId);
    }
}
