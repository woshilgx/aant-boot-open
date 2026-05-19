package vip.angryant.common.utils.json;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.parser.DefaultJSONParser;
import com.alibaba.fastjson.parser.deserializer.ObjectDeserializer;
import org.apache.commons.lang3.StringUtils;
import vip.angryant.framework.config.ServerConfig;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class ImgsJsonFullUrlJsonDeserializer implements ObjectDeserializer{


    @Override
    public String deserialze(DefaultJSONParser defaultJSONParser, Type type, Object o) {
        String imgurl = defaultJSONParser.getLexer().stringVal();

        if (StringUtils.isBlank(imgurl)){
            return "";
        }

        JSONArray fjJson = JSONArray.parseArray(imgurl);

        for (int index=0;index<fjJson.size();index++) {
            JSONObject item = fjJson.getJSONObject(index);
            String url = item.getString("url").replaceAll(ServerConfig.getUrl(),"");
            item.put("url",url);
        }

        return fjJson.toJSONString();
    }

    @Override
    public int getFastMatchToken() {
        return 0;
    }
}
