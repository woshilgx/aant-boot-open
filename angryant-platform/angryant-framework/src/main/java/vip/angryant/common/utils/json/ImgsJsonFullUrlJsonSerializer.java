package vip.angryant.common.utils.json;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.JSONSerializer;
import com.alibaba.fastjson.serializer.ObjectSerializer;
import vip.angryant.framework.config.ServerConfig;

import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

/**
 * 工程图片 多张用|隔开
 */
public class ImgsJsonFullUrlJsonSerializer implements ObjectSerializer {


    @Override
    public void write(JSONSerializer jsonSerializer, Object o, Object o1, Type type, int i) throws IOException {
        if (o == null){
            jsonSerializer.write("");
        }
        JSONArray fjJson = JSONArray.parseArray(o.toString());

        for (int index=0;index<fjJson.size();index++) {
            JSONObject item = fjJson.getJSONObject(index);
            String url = ServerConfig.getUrl() + item.getString("url");
//            String url = ImgHostUtil.HOST + item.getString("url");
            item.put("url",url);
        }

        jsonSerializer.write(fjJson.toJSONString());

    }


    public static void main(String[] args) {
        JSONArray fjJson = new JSONArray();

        JSONObject o = new JSONObject();
        o.put("url","/sdfsdf.pdf");
        fjJson.add(o);

        System.out.println(fjJson.toJSONString());
        for (int index=0;index<fjJson.size();index++) {
            JSONObject item = fjJson.getJSONObject(index);
            String url = ImgHostUtil.HOST + item.getString("url");
            item.put("url",url);
        }

        System.out.println(fjJson.toJSONString());



        String strs[] = "sdfsdf|sadasd|asdasd".split("\\|");
        System.out.println(strs[0]);
    }
}
