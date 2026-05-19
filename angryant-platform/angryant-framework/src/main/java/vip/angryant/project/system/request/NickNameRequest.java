package vip.angryant.project.system.request;

import lombok.Data;

import java.util.List;

/**
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2022年03月09日 09:26:00
 */
@Data
public class NickNameRequest {
    private List<String> userIdList;
}
