package vip.angryant.project.oss.util;

import java.io.File;
import java.util.Calendar;
import java.util.UUID;

public class PathUtil {

    public static String genUuidNameWitchYmd(String fileType){
        return genPath() + File.separator + AlbumUtil.genAlbumCode() + "." + fileType;
    }

    public static String genPath(){
        Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONDAY);

        String filePath = year + File.separator + month;
        return filePath;
    }

    public static String genPath1(){
        Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONDAY);

        String filePath = year + "/" + (month + 1);
        return filePath;
    }

}
