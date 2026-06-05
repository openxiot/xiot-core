package cn.geekcity.xiot.spec.codec.generic.ownership;

import cn.geekcity.xiot.spec.ownership.Ownership;
import org.json.JSONObject;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class OwnershipCodecTest {

    @Test
    public void test() throws URISyntaxException, IOException {
        decode("/ownership");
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
        System.out.println("check: " + file.getAbsolutePath());

        if (file.isDirectory()) {
            return;
        }

        JSONObject object = new JSONObject(new String(Files.readAllBytes(file.toPath())));
        List<Ownership> ownerships  = OwnershipCodec.decode(object.getJSONArray("ownerships"));
        JSONObject newObject = new JSONObject().put("ownerships", OwnershipCodec.encode(ownerships));

//        System.out.println(object.equals(newObject));
        assertEquals(object.toString(), newObject.toString());
//        assertEquals(object, newObject);
    }
}