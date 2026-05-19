package vip.angryant.common.utils.json;

import com.alibaba.fastjson.parser.DefaultJSONParser;
import com.alibaba.fastjson.parser.deserializer.ObjectDeserializer;
import com.alibaba.fastjson.serializer.JSONSerializer;
import com.alibaba.fastjson.serializer.ObjectSerializer;
import com.alibaba.fastjson.serializer.SerializeWriter;

import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.Date;

public class DateJsonSerializer implements ObjectSerializer {


    @Override
    public void write(JSONSerializer serializer, Object object, Object fileName, Type type, int features) {
        SerializeWriter out = serializer.out;
        if (object instanceof Date) {
            Date date = (Date) object;
            out.writeString(new SimpleDateFormat("yyyy-MM-dd").format(date));
        } else {
            out.writeEnum((Enum<?>) object);
        }
    }

}
