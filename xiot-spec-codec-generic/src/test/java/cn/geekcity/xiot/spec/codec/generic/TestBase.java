package cn.geekcity.xiot.spec.codec.generic;

import cn.geekcity.xiot.spec.codec.generic.util.FileUtil;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.runners.Parameterized;
import org.skyscreamer.jsonassert.JSONAssert;
import java.io.File;
import java.io.FileFilter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;

/**
 * @author 曹鹏飞
 * @date 2023-05-06 10:36:40
 */
public class TestBase {

    @Parameterized.Parameter
    public File file;

    protected static Collection<File> getFiles(List<String> dirs) {
        List<File> files = new ArrayList<>();
        for (String dir : dirs) {
            File folder = FileUtil.getFile(dir);
            if (folder.isDirectory()) {
                File[] fs = folder.listFiles(new FileFilter() {
                    @Override
                    public boolean accept(File file) {
                        return file.isFile();
                    }
                });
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

    protected JSONObject getJSONObject(File file) throws IOException {
        return new JSONObject(new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8));
    }

    protected void assertEquals(JSONObject o1, JSONObject o2) {
        System.out.println("old => " + o1);
        System.out.println("new => " + o2);

        JSONAssert.assertEquals(o1, o2, true);
    }

    protected void assertEquals(JSONArray o1, JSONArray o2) {
        System.out.println("old => " + o1);
        System.out.println("new => " + o2);

        JSONAssert.assertEquals(o1, o2, true);
    }
}