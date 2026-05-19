package vip.angryant.project.oss.util;

import java.util.HashMap;
import java.util.Map;

public class ObjType {
    public static final Map<String,String[]> OBJ_TYPE ;

    static {
        OBJ_TYPE = new HashMap<>();
        OBJ_TYPE.put("video",new String[]{"mp4"});
        OBJ_TYPE.put("img",new String[]{"jpg","png","gif","jpeg"});
        OBJ_TYPE.put("audio",new String[]{"mp3"});
    }


}
