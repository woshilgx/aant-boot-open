package vip.angryant.common.validator.group;

import javax.validation.GroupSequence;

/**
 * 定义校验顺序，如果AddGroup组失败，则UpdateGroup组不会再校验
 * @author xhq
 * 
 * @date 2022-12-03
 */
@GroupSequence({AddGroup.class, UpdateGroup.class})
public interface Group {

}
