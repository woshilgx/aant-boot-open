package vip.angryant.project.oss.util;

import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.IdUtil;
import vip.angryant.common.utils.IdUtils;
import vip.angryant.common.utils.Ten2ThirtySixUtil;

public class AlbumUtil {

    public static String genAlbumCode(){
        Snowflake snowflake = IdUtil.getSnowflake(1, 1);
        long id = snowflake.nextId();

        return Ten2ThirtySixUtil.generateShortUuid(id);
    }


    public static void main(String[] args) {
        System.out.println(genAlbumCode());

    }
}
