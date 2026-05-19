package vip.angryant.project.system.dto;

import lombok.Data;
import vip.angryant.project.system.entity.SysDictData;

import java.util.ArrayList;
import java.util.List;

@Data
public class DictDataVo {
    private String label;

    private String value;

    public static DictDataVo valueOf(SysDictData dictData){
        DictDataVo vo = new DictDataVo();

        vo.setValue(dictData.getDictValue());
        vo.setLabel(dictData.getDictLabel());
        return vo;
    }


    public static List<DictDataVo> valueOf(List<SysDictData> dictData){

        List<DictDataVo> ret = new ArrayList<>();
        for (SysDictData i : dictData) {
            ret.add(valueOf(i));
        }
        return ret;
    }
}
