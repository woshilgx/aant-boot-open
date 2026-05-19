package vip.angryant.project.oss.vo;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.Data;
import vip.angryant.project.oss.seriliaer.OssImgFullUrlJsonDeserializer;
import vip.angryant.project.oss.seriliaer.OssImgFullUrlJsonSerializer;

@Data
public class ObjectVo {
    private String id;
    private String fileName;
    @JSONField(serializeUsing = OssImgFullUrlJsonSerializer.class,deserializeUsing = OssImgFullUrlJsonDeserializer.class)
    private String fileUrl;

    private String tagName;
}
