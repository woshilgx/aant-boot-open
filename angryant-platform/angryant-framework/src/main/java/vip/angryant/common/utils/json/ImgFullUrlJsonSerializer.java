package vip.angryant.common.utils.json;

import com.alibaba.fastjson.serializer.JSONSerializer;
import com.alibaba.fastjson.serializer.ObjectSerializer;
import vip.angryant.framework.config.ServerConfig;

import java.io.IOException;
import java.lang.reflect.Type;

public class ImgFullUrlJsonSerializer implements ObjectSerializer {


    @Override
    public void write(JSONSerializer jsonSerializer, Object o, Object o1, Type type, int i) throws IOException {
        if(o != null && "".equalsIgnoreCase(o.toString())){
            jsonSerializer.write("");
            return;
        }
        String url = ServerConfig.getUrl() + o;
        jsonSerializer.write(url);
    }
}
