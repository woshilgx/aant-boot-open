package vip.angryant.common.utils;

import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import vip.angryant.project.system.entity.SysDept;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
public class DeptUtil {

    // 根据指定的部门的名称找到对应的部门
    public static SysDept getDept(List<String> deptNameList, List<SysDept> deptList) {
        if (deptNameList == null || deptNameList.isEmpty()) {
            return null;
        }

        Map<String,SysDept>  map = new HashMap<>();
        for (SysDept sysDept:deptList) {
            List<String> ancetors = Arrays.asList(sysDept.getAncestors().split(","));

            List<String> names = new ArrayList<>();
            for (String ancetor : ancetors) {
                SysDept p = deptList.stream().filter(i->i.getDeptId().equals(ancetor)).findFirst().orElse(null);
                if(p!=null){
                    names.add(p.getDeptName());
                }
            }
            names.add(sysDept.getDeptName());
            String nameGroup = names.stream().collect(Collectors.joining(","));

            map.put(nameGroup,sysDept);
        }
        log.debug("============={}",JSON.toJSONString(map));

        return map.get(deptNameList.stream().collect(Collectors.joining(",")));
    }

    public static void main(String[] args) {
        System.out.println(Arrays.asList(new String[]{"444","2222","3333"}).stream().collect(Collectors.joining(",")));
    }


}
