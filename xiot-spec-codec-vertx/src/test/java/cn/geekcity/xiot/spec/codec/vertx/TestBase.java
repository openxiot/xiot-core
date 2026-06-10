package cn.geekcity.xiot.spec.codec.vertx;

import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import org.junit.runners.Parameterized;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;

import static org.junit.Assert.assertEquals;

public class TestBase {

    @Parameterized.Parameter
    public File file;

    protected static Collection<File> getFiles(List<String> dirs) {
        List<File> files = new ArrayList<>();
        String homePath = System.getProperty("user.dir");
        for (String dir : dirs) {
            File folder = new File(homePath.substring(0, homePath.lastIndexOf(File.separator)) + "/resources/spec" + dir);
            if (folder.isDirectory()) {
                File[] fs = folder.listFiles(File::isFile);
                if (fs != null) {
                    files.addAll(Arrays.asList(fs));
                }
            }
        }
        return files;
    }

    protected static Collection<File> getFiles(String path) {
        return getFiles(Collections.singletonList(path));
    }
    protected JsonObject getJSONObject(File file) throws IOException {
        return new JsonObject(new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8));
    }
    protected void assertJSONObject(JsonObject o1, JsonObject o2){
        System.out.println("old => " + o1);
        System.out.println("new => " + o2);
        System.out.println();

        assertEquals(o1, o2);
    }
    protected void assertJsonArray(JsonArray o1, JsonArray o2){
        System.out.println("old => " + o1);
        System.out.println("new => " + o2);
        System.out.println();

        assertEquals(o1, o2);
    }
}
