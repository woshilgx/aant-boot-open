package vip.angryant.common.utils.json;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.parser.DefaultJSONParser;
import com.alibaba.fastjson.parser.deserializer.ObjectDeserializer;
import org.apache.commons.lang3.StringUtils;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class ImgsFullUrlJsonDeserializer implements ObjectDeserializer{


    @Override
    public String deserialze(DefaultJSONParser defaultJSONParser, Type type, Object o) {
        String imgurl = defaultJSONParser.getLexer().stringVal();

        if (StringUtils.isBlank(imgurl)){
            return "";
        }
        String[] imgs = imgurl.split("\\|");

        List<String> colList = new ArrayList<>();
        for (String img:imgs){
            colList.add(img.replaceAll(ImgHostUtil.HOST,""));
        }
        String url = CollUtil.join(colList,"|");
        return url;
    }

    @Override
    public int getFastMatchToken() {
        return 0;
    }
}
