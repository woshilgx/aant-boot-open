package vip.angryant.project.oss.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import vip.angryant.common.utils.SecurityUtils;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.framework.mybatisplus.util.QueryUtil;
import vip.angryant.framework.web.controller.BaseController;
import vip.angryant.framework.web.entity.AjaxResult;
import vip.angryant.framework.web.page.TableDataInfo;
import vip.angryant.framework.web.page.TableSupport;
import vip.angryant.project.oss.entity.OssAlbum;
import vip.angryant.project.oss.query.OssAlbumQuery;
import vip.angryant.project.oss.service.IOssAlbumService;
import vip.angryant.project.oss.util.AlbumUtil;

import java.util.Arrays;
import java.util.List;

/**
 * 相册Controller
 *
 * @author xhq
 * @date 2020-09-08
 */
@RestController
@RequestMapping("/oss/album")
public class OssAlbumController extends BaseController {
    @Autowired
    private IOssAlbumService ossAlbumService;

    /**
     * 查询相册列表
     */
    @GetMapping("/list")
    public TableDataInfo list(OssAlbumQuery ossAlbum) {
        QueryWrapper<OssAlbum> queryWrapper = QueryUtil.buildWrapper(ossAlbum);
        Page<OssAlbum> page = TableSupport.initRequestPage(ossAlbum);
        queryWrapper.orderByAsc("deep", "sort");
        IPage<OssAlbum> pages = ossAlbumService.page(page, queryWrapper);
        return getDataTable(pages);
    }

    @GetMapping("/tree")
    public AjaxResult tree(OssAlbumQuery ossAlbum) {
        if (StringUtils.isNotBlank(ossAlbum.getSelf()) && "1".equalsIgnoreCase(ossAlbum.getSelf())) {
            ossAlbum.setCreateBy(SecurityUtils.getUserId());
        }
        QueryWrapper<OssAlbum> queryWrapper = QueryUtil.buildWrapper(ossAlbum);
        queryWrapper.orderByAsc("deep");
        queryWrapper.orderByAsc("sort");
        List<OssAlbum> list = ossAlbumService.list(queryWrapper);
        return AjaxResult.success(list);
    }

    @GetMapping("/move")
    public AjaxResult move(String draggingNodeId, String dropNodeId, String type, @RequestParam(required = false) String name) {
        //查询条件 自己设置
        QueryWrapper<OssAlbum> queryWrapper = new QueryWrapper<>();
        queryWrapper.like("album_name", name);
        queryWrapper.orderByAsc("deep", "sort");
        ossAlbumService.move(draggingNodeId, dropNodeId, type);
        return AjaxResult.success("ok");
    }

    /**
     * 获取相册详细信息
     */
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id) {
        return AjaxResult.success(ossAlbumService.getById(id));
    }

    /**
     * 新增相册
     */
    @PostMapping
    public AjaxResult add(@RequestBody OssAlbum ossAlbum) {
        ossAlbum.setAlbumCode(AlbumUtil.genAlbumCode());
        return toAjax(ossAlbumService.save(ossAlbum));
    }

    /**
     * 修改相册
     */
    @PutMapping
    public AjaxResult edit(@RequestBody OssAlbum ossAlbum) {
        return toAjax(ossAlbumService.updateById(ossAlbum));
    }

    /**
     * 删除相册
     */
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids) {
        return toAjax(ossAlbumService.removeByIds(Arrays.asList(ids)));
    }

}
