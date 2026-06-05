package cn.geekcity.xiot.spec.codec.fastjson.ownership;

import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.util.FileUtil;
import cn.geekcity.xiot.spec.ownership.Ownership;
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
        System.out.println("folder: " + resource);

        File file = FileUtil.getFile(resource);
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

        JSONObject object = JSONObject.parseObject(new String(Files.readAllBytes(file.toPath())));
        List<Ownership> ownerships  = OwnershipCodec.decode(object.getJSONArray("ownerships"));
        JSONObject newObject = new JSONObject().fluentPut("ownerships", OwnershipCodec.encode(ownerships));

        assertEquals(object.toJSONString(), newObject.toJSONString());
    }
}