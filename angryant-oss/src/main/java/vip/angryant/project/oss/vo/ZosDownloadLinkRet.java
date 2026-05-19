package vip.angryant.project.oss.vo;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class ZosDownloadLinkRet {

    private String url;

    // 链接过期时间 分钟
    private Integer timeout;
}
