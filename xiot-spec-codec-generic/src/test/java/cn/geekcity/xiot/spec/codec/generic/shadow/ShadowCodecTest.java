package cn.geekcity.xiot.spec.codec.generic.shadow;

import cn.geekcity.xiot.spec.shadow.Shadow;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.util.List;

import static org.junit.Assert.fail;

public class ShadowCodecTest {

    @Test
    public void test() throws URISyntaxException, IOException {
        decode("/shadow");
    }

    private void decode(String resource) throws URISyntaxException, IOException {
        String homePath = System.getProperty("user.dir");
        homePath = homePath.substring(0, homePath.lastIndexOf(File.separator)) + "/resources/spec" + resource;
        File file = new File(homePath);
        if (file.isFile()) {
            throw new IllegalArgumentException("invalid folder: " + resource);
        }

        File[] list = file.listFiles();
        if (list != null) {
            for (File f : list) {
                decode(f);
            }
        }
    }

    private void decode(File file) throws IOException {
        System.out.println("check: " + file.getName());

        if (file.isDirectory()) {
            throw new IllegalArgumentException("invalid file: " + file.getName());
        }

        JSONObject o = new JSONObject(new String(Files.readAllBytes(file.toPath())));
        JSONArray array = o.getJSONArray("shadows");
        List<Shadow> shadows = ShadowCodec.decode(array);
        JSONArray newArray = ShadowCodec.encode(shadows);

        if (! array.similar(newArray)) {
            String s1 = array.toString();
            String s2 = newArray.toString();

            if (! s1.equals(s2)) {
                System.out.println("    check failed: " + file.getName());
                System.out.println("    old => " + s1);
                System.out.println("    new => " + s2);
                fail();
            }
        }
    }
}
