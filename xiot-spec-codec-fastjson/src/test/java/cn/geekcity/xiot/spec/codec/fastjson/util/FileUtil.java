package cn.geekcity.xiot.spec.codec.fastjson.util;

import java.io.File;

/**
 * Author zhanghaitao039
 * create 2021/10/22 4:49 下午
 */
public class FileUtil {

    public static File getFile(String resource) {
        String homePath = System.getProperty("user.dir");
        homePath = homePath.substring(0, homePath.lastIndexOf(File.separator)) + "/resources/spec" + resource;
        return new File(homePath);
    }
}
