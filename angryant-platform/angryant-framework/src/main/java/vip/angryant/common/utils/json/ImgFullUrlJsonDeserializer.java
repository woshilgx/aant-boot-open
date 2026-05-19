package vip.angryant.common.utils.json;

import com.alibaba.fastjson.parser.DefaultJSONParser;
import com.alibaba.fastjson.parser.deserializer.ObjectDeserializer;
import org.apache.commons.lang3.StringUtils;
import vip.angryant.framework.config.ServerConfig;

import java.lang.reflect.Type;

public class ImgFullUrlJsonDeserializer implements ObjectDeserializer{


    @Override
    public String deserialze(DefaultJSONParser defaultJSONParser, Type type, Object o) {
        String imgurl = defaultJSONParser.getLexer().stringVal();
        if (StringUtils.isBlank(imgurl)){
            return "";
        }

        return imgurl.replaceAll(ServerConfig.getUrl(),"");
    }

    @Override
    public int getFastMatchToken() {
        return 0;
    }
}
