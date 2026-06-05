package cn.geekcity.xiot.utils.dir;

import io.vertx.core.json.JsonObject;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

public class UserDir {

    public static File getFile(String path) {
        String dir = System.getProperty("user.dir");
        dir = dir.substring(0, dir.lastIndexOf(File.separator)) + path;
        return new File(dir);
    }

    public static boolean exist(String path) {
        String dir = System.getProperty("user.dir");
        dir = dir.substring(0, dir.lastIndexOf(File.separator)) + path;
        return new File(dir).exists();
    }

    public static String readFile(String path) throws IOException {
        return new String(Files.readAllBytes(getFile(path).toPath())).trim();
    }

    public static JsonObject readJsonFile(String path) throws IOException {
        return new JsonObject(readFile(path));
    }
}
