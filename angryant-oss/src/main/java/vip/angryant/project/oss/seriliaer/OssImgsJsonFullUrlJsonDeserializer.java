package vip.angryant.project.oss.seriliaer;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.parser.DefaultJSONParser;
import com.alibaba.fastjson.parser.deserializer.ObjectDeserializer;
import org.apache.commons.lang3.StringUtils;
import vip.angryant.common.utils.spring.SpringUtils;
import vip.angryant.framework.config.ServerConfig;
import vip.angryant.project.oss.service.IOssSettingService;

import java.lang.reflect.Type;
@Deprecated
public class OssImgsJsonFullUrlJsonDeserializer implements ObjectDeserializer{


    @Override
    public String deserialze(DefaultJSONParser defaultJSONParser, Type type, Object o) {
        String imgurl = defaultJSONParser.getLexer().stringVal();

        if (StringUtils.isBlank(imgurl)){
            return "";
        }

        JSONArray fjJson = JSONArray.parseArray(imgurl);

        IOssSettingService ossSettingService = SpringUtils.getBean(IOssSettingService.class);
        String basrUrl = ossSettingService.getBaseUrl();

        for (int index=0;index<fjJson.size();index++) {
            JSONObject item = fjJson.getJSONObject(index);
            String url = item.getString("url").replaceAll(basrUrl,"");
            item.put("url",url);
        }

        return fjJson.toJSONString();
    }

    @Override
    public int getFastMatchToken() {
        return 0;
    }
}
