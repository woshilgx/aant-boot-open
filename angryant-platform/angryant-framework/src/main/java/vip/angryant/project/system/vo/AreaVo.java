package vip.angryant.project.system.vo;

import lombok.Data;
import vip.angryant.project.system.entity.Area;

import java.io.Serializable;

@Data
public class AreaVo implements Serializable {

    private String id;
    private String name;
    private String parentId;
    private String type;
    private String parentIds;
    private String code;

    public static AreaVo valueOf(Area data) {
        AreaVo vo = new AreaVo();
        vo.setId(data.getId());
        vo.setCode(data.getCode());
        vo.setName(data.getName());
        vo.setParentId(data.getParentId());
        vo.setParentIds(data.getParentIds());
        return vo;
    }
}
