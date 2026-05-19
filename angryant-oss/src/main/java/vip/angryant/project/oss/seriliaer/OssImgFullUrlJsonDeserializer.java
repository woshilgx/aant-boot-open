package vip.angryant.project.oss.seriliaer;

import com.alibaba.fastjson.parser.DefaultJSONParser;
import com.alibaba.fastjson.parser.deserializer.ObjectDeserializer;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import vip.angryant.common.utils.spring.SpringUtils;
import vip.angryant.project.oss.service.IOssSettingService;

import java.lang.reflect.Type;

@Component
@Deprecated
public class OssImgFullUrlJsonDeserializer implements ObjectDeserializer {


    @Override
    public String deserialze(DefaultJSONParser defaultJSONParser, Type type, Object o) {
        String imgurl = defaultJSONParser.getLexer().stringVal();
        if (StringUtils.isBlank(imgurl)) {
            return "";
        }

        IOssSettingService ossSettingService = SpringUtils.getBean(IOssSettingService.class);
        String basrUrl = ossSettingService.getBaseUrl();

        return imgurl.replaceAll(basrUrl, "");
    }

    @Override
    public int getFastMatchToken() {
        return 0;
    }
}
