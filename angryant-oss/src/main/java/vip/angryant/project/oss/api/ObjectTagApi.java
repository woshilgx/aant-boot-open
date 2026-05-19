package vip.angryant.project.oss.api;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.framework.web.controller.BaseController;
import vip.angryant.framework.web.page.TableDataInfo;
import vip.angryant.framework.web.page.TableSupport;
import vip.angryant.project.oss.entity.OssObject;
import vip.angryant.project.oss.mapper.OssObjectTagMapper;
import vip.angryant.project.oss.util.ObjType;
import vip.angryant.project.oss.vo.ObjectVo;

import java.util.Map;

@RestController
@RequestMapping("/api/oss/obj/tag")
public class ObjectTagApi extends BaseController {

    @Autowired
    private OssObjectTagMapper objectTagMapper;

    @GetMapping("/page")
    //@CustomerApi
    public TableDataInfo list(@RequestAttribute("customerId") String customerId, @RequestParam Map<String,String> param) {
        String type = param.get("type");
        String tag = param.get("tag");

        //查询条件 自己设置
        QueryWrapper<OssObject> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("o.user_id", customerId);
        if (StringUtils.isNotBlank(type)) {
            String[] ts = ObjType.OBJ_TYPE.get(type);
            if (ts != null) {
                queryWrapper.in("file_type", ts);
            }
        }

        if (StringUtils.isNotBlank(tag)) {
            queryWrapper.eq("t.tag_name", tag);
        }

        Page<OssObject> page = new Page<>();
        TableSupport.initRequestPage(OssObject.class, page);
        IPage<ObjectVo> pages = objectTagMapper.page(page, queryWrapper);
        return getDataTable(pages);
    }
}
