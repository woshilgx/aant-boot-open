package vip.angryant.project.oss.seriliaer;

import com.alibaba.fastjson.serializer.JSONSerializer;
import com.alibaba.fastjson.serializer.ObjectSerializer;
import vip.angryant.common.utils.spring.SpringUtils;
import vip.angryant.project.oss.service.IOssSettingService;

import java.io.IOException;
import java.lang.reflect.Type;

@Deprecated
public class OssImgFullUrlJsonSerializer implements ObjectSerializer {
    @Override
    public void write(JSONSerializer jsonSerializer, Object o, Object o1, Type type, int i) throws IOException {
        if (o != null && "".equalsIgnoreCase(o.toString())) {
            jsonSerializer.write("");
            return;
        }

        IOssSettingService ossSettingService = SpringUtils.getBean(IOssSettingService.class);

        String baseUrl = ossSettingService.getBaseUrl();
        String url = baseUrl + o;
        jsonSerializer.write(url);

    }
}
