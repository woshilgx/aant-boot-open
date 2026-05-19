package vip.angryant.project.system.excel.handler;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import vip.angryant.common.utils.AreaUtil;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.framework.excel.IImportHandler;
import vip.angryant.framework.excel.ImportContext;
import vip.angryant.project.system.entity.Area;
import vip.angryant.project.system.mapper.AreaMapper;
import vip.angryant.project.system.service.IAreaService;
import vip.angryant.project.system.vo.AreaVo;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 区域导入处理器
 * 第一、二位表示省（自治区、直辖市、特别行政区）。
 * 第三、四位表示市（地区、自治州、盟及国家直辖市所属市辖区和县的汇总码）。其中，01-20，51-70表示省直辖市；21-50表示地区（自治州、盟）。
 * 第五、六位表示县（市辖区、县级市、旗）。01-18表示市辖区或地区（自治州、盟）辖县级市；21-80表示县（旗）；81-99表示省直辖县级市。
 * 第七至九位表示乡、镇（街道办事处）
 * 为了更详细地反映乡镇以下区划情况，国家统计局补充了三位表示居委会、村委会的代码。
 *
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年11月23日 10:18:00
 */
@Component
public class AreaImportHandler implements IImportHandler<AreaMapper, Area> {
    @Autowired
    private IAreaService areaService;

    public static void main(String[] args) {
        String str = "sdfsa,dfsdf,123";
        System.out.println(str.substring(str.lastIndexOf(",")));
    }

    @Override
    public Object importData(Area data, ImportContext<Area> context, AreaMapper areaMapper) throws Throwable {

        if (StringUtils.isBlank(data.getCode())) {
            throw new RuntimeException("编码不能为空");
        }

        if (StringUtils.isBlank(data.getName())) {
            throw new RuntimeException("名称不能为空");
        }

        List<AreaVo> all = areaService.getAllInCache();

        String code = data.getCode();
        String parentCode = AreaUtil.getParentCode(code);
        Optional<AreaVo> parent = all.stream().filter(i -> i.getCode().equalsIgnoreCase(parentCode)).findAny();

        if (!parent.isPresent()) {
            throw new RuntimeException("找不到父节点");
        }

        Optional<AreaVo> node = all.stream().filter(i -> i.getCode().equalsIgnoreCase(code)).findAny();
        if (node.isPresent()) {
            throw new RuntimeException("区域编码：" + code + "，已存在");
        }

        String parentIds = parent.get().getParentIds();
        if (",".equalsIgnoreCase(parentIds.substring(parentIds.lastIndexOf(",")))) {
            parentIds = parentIds + parent.get().getId();
        } else {
            parentIds = parentIds + "," + parent.get().getId();
        }
        data.setParentId(parent.get().getId());
        data.setParentIds(parentIds);

        data.setType(String.valueOf(Integer.valueOf(parent.get().getType()) + 1));

        areaMapper.insert(data);

        all.add(AreaVo.valueOf(data));

        return null;
    }

    @Override
    public Object doError(Area data, ImportContext<Area> context, Throwable e) throws Throwable {
        return null;
    }

    @Override
    public Object preHandler(ImportContext<Area> context) throws Throwable {
        List<Area> list = context.getList();

        list = list.stream().sorted((a, b) -> {
            if (StringUtils.isBlank(a.getCode())) {
                return 0;
            }

            if (StringUtils.isBlank(b.getCode())) {
                return 0;
            }
            Long ac = Long.valueOf(a.getCode());
            Long bc = Long.valueOf(b.getCode());
            long sub = ac - bc;

            return sub > 0 ? 1 : (sub == 0 ? 0 : -1);
        }).collect(Collectors.toList());

        context.setList(list);
//        list.forEach(i->System.out.println("code =" + i.getCode()));
        return null;
    }

    @Override
    public Object complete(ImportContext<Area> context) {
        return null;
    }


}
