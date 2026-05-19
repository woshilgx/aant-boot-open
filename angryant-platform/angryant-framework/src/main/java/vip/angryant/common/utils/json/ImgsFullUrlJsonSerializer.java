package vip.angryant.common.utils.json;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.serializer.JSONSerializer;
import com.alibaba.fastjson.serializer.ObjectSerializer;
import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

/**
 * 工程图片 多张用|隔开
 */
public class ImgsFullUrlJsonSerializer implements ObjectSerializer {


    @Override
    public void write(JSONSerializer jsonSerializer, Object o, Object o1, Type type, int i) throws IOException {
        if (o == null){
            jsonSerializer.write("");
            return;
        }

        if(StringUtils.isBlank(o.toString())){
            jsonSerializer.write("");
            return;
        }
        String[] imgs = o.toString().split("\\|");
        List<String> colList = new ArrayList<>();

        for (String img:imgs){
            colList.add(ImgHostUtil.HOST + img);
        }

        String url = CollUtil.join(colList,"|");
        jsonSerializer.write(url);
    }

    public static void main(String[] args) {
        String strs[] = "sdfsdf|sadasd|asdasd".split("\\|");
        System.out.println(strs[0]);
    }
}
