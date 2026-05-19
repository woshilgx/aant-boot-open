package vip.angryant.project.system.controller;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import vip.angryant.common.annotation.AnonymousAccess;
import vip.angryant.common.annotation.TenantAdminApi;
import vip.angryant.common.constant.Constants;
import vip.angryant.common.utils.PropertiesUtil;
import vip.angryant.common.utils.SecurityUtils;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.common.utils.poi.ExcelUtil;
import vip.angryant.framework.aspectj.lang.annotation.Log;
import vip.angryant.framework.aspectj.lang.enums.BusinessType;
import vip.angryant.framework.datasource.DynamicDataSourceContextHolder;
import vip.angryant.framework.mybatisplus.util.QueryUtil;
import vip.angryant.framework.mybatisplus.util.WrapperUtil;
import vip.angryant.framework.redis.RedisCache;
import vip.angryant.framework.security.LoginUser;
import vip.angryant.framework.security.service.TokenService;
import vip.angryant.framework.service.push.RegistValidCodeManager;
import vip.angryant.framework.web.controller.BaseController;
import vip.angryant.framework.web.entity.AjaxResult;
import vip.angryant.framework.web.page.TableDataInfo;
import vip.angryant.framework.web.page.TableSupport;

import javax.servlet.http.HttpServletRequest;

import vip.angryant.project.system.entity.SysTenant;
import vip.angryant.project.system.entity.SysUser;
import vip.angryant.project.system.service.ISysTenantService;
import vip.angryant.project.system.service.ISysUserService;
import vip.angryant.project.system.vo.TenantRegistVo;

import javax.validation.Valid;
import java.io.File;
import java.net.URL;
import java.util.*;


/**
 * 租户Controller
 *
 * @author xhq
 * @date 2023-08-11
 */
@RestController
@RequestMapping("/system/SysTenant")
public class SysTenantController extends BaseController {
    @Autowired
    private ISysTenantService sysTenantService;


    @Autowired
    private RedisCache redisCache;

    @Autowired
    private RegistValidCodeManager registValidCodeManager;

    @Autowired
    private ISysUserService sysUserService;

    @Autowired
    private TokenService tokenService;


    /**
     * 查询租户列表
     */
    @PreAuthorize("@ss.hasPermi('system:SysTenant:list')")
    @GetMapping("/page")
    public TableDataInfo list(SysTenant sysTenant) {
        QueryWrapper<SysTenant> queryWrapper = QueryUtil.buildWrapper(sysTenant);
        Page<SysTenant> page = new Page<>();
        TableSupport.initRequestPage(SysTenant.class, page);
        IPage<SysTenant> pages = sysTenantService.page(page, queryWrapper);
        return getDataTable(pages);
    }

    @PreAuthorize("@ss.hasPermi('system:SysTenant:list')")
    @GetMapping("/getAll")
    public AjaxResult getAll(SysTenant sysTenant) {
        return AjaxResult.success(sysTenantService.list());
    }

    @PreAuthorize("@ss.hasPermi('system:SysTenant:list')")
    @GetMapping("/getTenantAll")
    public AjaxResult getTenantAll() {
        List<SysTenant> list = sysTenantService.list();
        List<JSONObject> ret = new ArrayList<>();

        list.forEach(i->{
            JSONObject item = new JSONObject();
            item.put("tenantCode",i.getTenantCode());
            item.put("tenantName",i.getTenantName());
            ret.add(item);
        });
        return AjaxResult.success(ret);
    }

    /**
     * 获取租户详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:SysTenant:list')")
    @GetMapping(value = "/detail")
    public AjaxResult detail(@RequestParam("id") String id) {
        return AjaxResult.success(sysTenantService.getById(id));
    }

    /**
     * 新增租户
     */
    @PreAuthorize("@ss.hasPermi('system:SysTenant:add')")
    @Log(title = "租户", businessType = BusinessType.INSERT)
    @PostMapping(value = "/add")
    public AjaxResult add(@Valid @RequestBody SysTenant sysTenant) {
        sysTenantService.saveSysTenant(sysTenant);
        String id = sysTenant.getId();
        AjaxResult ret = AjaxResult.success("ok");
        ret.put("data", id);
        return ret;
    }

    /**
     * 修改租户
     */
    @PreAuthorize("@ss.hasPermi('system:SysTenant:edit')")
    @Log(title = "租户", businessType = BusinessType.UPDATE)
    @RequestMapping(value = "/edit", method = {RequestMethod.POST, RequestMethod.PUT})
    public AjaxResult edit(@Valid @RequestBody SysTenant sysTenant) {
        return toAjax(sysTenantService.updateSysTenant(sysTenant));
    }

    /**
     * 根据id差异更新
     */
    @PreAuthorize("@ss.hasPermi('system:SysTenant:edit')")
    @Log(title = "租户", businessType = BusinessType.UPDATE)
    @PostMapping("/editDifferenceById")
    public AjaxResult editDifferenceById(@RequestBody Map<String, String> paramMap) {
        if (!paramMap.containsKey("id")) {
            return AjaxResult.error("id参数不能为空");
        }

        return toAjax(sysTenantService.update(WrapperUtil.toWrapper(paramMap)));

    }

    /**
     * 删除租户
     */
    @PreAuthorize("@ss.hasPermi('system:SysTenant:remove')")
    @Log(title = "租户", businessType = BusinessType.DELETE)
    @RequestMapping(value = "/{ids}", method = {RequestMethod.POST, RequestMethod.DELETE})
    public AjaxResult remove(@PathVariable String[] ids) {
        return toAjax(sysTenantService.removeByIds(Arrays.asList(ids)));
    }

    /**
     * 导出租户列表
     */
    @PreAuthorize("@ss.hasPermi('system:SysTenant:export')")
    @Log(title = "租户", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(SysTenant sysTenant) {
        QueryWrapper<SysTenant> queryWrapper = QueryUtil.buildWrapper(sysTenant);
        List<SysTenant> list = sysTenantService.list(queryWrapper);
        ExcelUtil<SysTenant> util = new ExcelUtil<SysTenant>(SysTenant.class);
        return util.exportExcel(list, "SysTenant");
    }

    @GetMapping("toTenant")
    @TenantAdminApi
    public AjaxResult toTenant(String tenantCode){
        try{
            DynamicDataSourceContextHolder.setDataSourceType(tenantCode);
            SysUser user = sysUserService.getById("1");
            LoginUser loginUser = SecurityUtils.getLoginUser();
            loginUser.setDatasourceCode(tenantCode);
            user.setIsTenantAdmin(true);
            loginUser.setUser(user);
            String token = tokenService.createToken(loginUser);
            AjaxResult ret = AjaxResult.success("登陆成功");
            ret.put("token", token);
            return  ret;
        }catch (Exception e){
            return AjaxResult.error("错误");
        }finally {
            DynamicDataSourceContextHolder.clearDataSourceType();
        }

    }

    @PostMapping("registTenant")
    @AnonymousAccess(tenant = false)
    public AjaxResult  registUser(@RequestBody TenantRegistVo registVo) {

        boolean open = PropertiesUtil.get("angryant.tenant.open", Boolean.class, false);
        if (!open) {
            return AjaxResult.error("不允许注册");
        }


        if (StringUtils.isBlank(registVo.getTenantName())) {
            return AjaxResult.error("门店名称不能为空");
        }

        if (StringUtils.isBlank(registVo.getPassword())) {
            return AjaxResult.error("密码不能为空");
        }

        if (StringUtils.isBlank(registVo.getPhone())) {
            return AjaxResult.error("手机号码不能为空");
        }

        if (StringUtils.isBlank(registVo.getCode())) {
            return AjaxResult.error("验证码不能为空");
        }

        boolean tenantTest = PropertiesUtil.get("angryant.tenant.test", Boolean.class, false);
        if (tenantTest) {
            if (!"123456".equalsIgnoreCase(registVo.getCode())) {
                String code = registValidCodeManager.getRegistCode(registVo.getPhone());
                if (StringUtils.isBlank(code)) {
                    return AjaxResult.error("验证码错误");
                }
                if (!code.equalsIgnoreCase(registVo.getCode())) {
                    return AjaxResult.error("验证码错误");
                }
            }

        } else {

            if (StringUtils.isBlank(registVo.getCode())) {
                return AjaxResult.error("验证码错误");
            }

            String key = Constants.REGISTER + registVo.getPhone();
            String codeInRedis = redisCache.getValidCode(key);

            if (StringUtils.isBlank(codeInRedis)) {
                return AjaxResult.error("验证码错误");
            }

            if (!codeInRedis.equalsIgnoreCase(registVo.getCode())) {
                return AjaxResult.error("验证码错误");
            }
        }

        String fileName = "/tenant_base_db.sql";
        // 获取数据库脚本路径
        URL dbUrl = SysTenantController.class.getResource(fileName);

        File db = new File(dbUrl.getFile());
        if (!db.isFile() || !db.canRead()) {
            return AjaxResult.error("基础数据库不存在或者无读取权限");
        }

        boolean ret = this.sysTenantService.isExist(registVo.getTenantName());
        if (ret) {
            return AjaxResult.error("门店已存在");
        }

        this.sysTenantService.initDbAndInitData(registVo, dbUrl.getFile());

        // 保存用户
        return AjaxResult.success();

    }

    /**
     * 导入租户列表
     */
    @PreAuthorize("@ss.hasPermi('system:SysTenant:import')")
    @Log(title = "租户", businessType = BusinessType.IMPORT)
    @RequestMapping("/importData")
    public AjaxResult importData(@RequestParam(required = false) MultipartFile file, HttpServletRequest request) throws Throwable {
        Object ret = this.sysTenantService.importData(file, SysTenant.class, request, "数据导入");
        if (ret instanceof AjaxResult) {
            return (AjaxResult) ret;
        }
        return AjaxResult.success(ret);
    }

    @PreAuthorize("@ss.hasPermi('system:SysTenant:testDb')")
    @Log(title = "租户", businessType = BusinessType.IMPORT)
    @RequestMapping("/testDb")
    public AjaxResult testDb(String id) {
        SysTenant tenant = this.sysTenantService.getById(id);

        sysTenantService.testDb(tenant);

        return AjaxResult.success();
    }

}
