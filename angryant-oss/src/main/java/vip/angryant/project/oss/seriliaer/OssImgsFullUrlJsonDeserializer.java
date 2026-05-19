package vip.angryant.project.oss.seriliaer;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.parser.DefaultJSONParser;
import com.alibaba.fastjson.parser.deserializer.ObjectDeserializer;
import org.apache.commons.lang3.StringUtils;
import vip.angryant.common.utils.json.ImgHostUtil;
import vip.angryant.common.utils.spring.SpringUtils;
import vip.angryant.project.oss.service.IOssSettingService;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
@Deprecated
public class OssImgsFullUrlJsonDeserializer implements ObjectDeserializer{


    @Override
    public String deserialze(DefaultJSONParser defaultJSONParser, Type type, Object o) {
        String imgurl = defaultJSONParser.getLexer().stringVal();

        if (StringUtils.isBlank(imgurl)){
            return "";
        }
        String[] imgs = imgurl.split("\\|");
        IOssSettingService ossSettingService = SpringUtils.getBean(IOssSettingService.class);
        String basrUrl = ossSettingService.getBaseUrl();

        List<String> colList = new ArrayList<>();
        for (String img:imgs){
            colList.add(img.replaceAll(basrUrl,""));
        }
        String url = CollUtil.join(colList,"|");
        return url;
    }

    @Override
    public int getFastMatchToken() {
        return 0;
    }
}
