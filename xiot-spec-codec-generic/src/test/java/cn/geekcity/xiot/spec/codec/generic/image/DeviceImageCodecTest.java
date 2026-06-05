package cn.geekcity.xiot.spec.codec.generic.image;

import cn.geekcity.xiot.spec.image.DeviceImage;
import org.json.JSONObject;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;

import static cn.geekcity.xiot.spec.codec.generic.util.FileUtil.getFile;
import static org.junit.Assert.fail;

public class DeviceImageCodecTest {
    
    @Test
    public void test1() throws URISyntaxException, IOException {
        File file = getFile("/image/urn_ke-spec_group_switch_11161111_tuya_switch-model_1.json");
        JSONObject oldJSON = new JSONObject(new String(Files.readAllBytes(file.toPath())));
        DeviceImage instance = DeviceImageCodec.decode(oldJSON.getJSONObject("instance"));
        JSONObject newJSON = DeviceImageCodec.encode(instance);
        if (!oldJSON.getJSONObject("instance").similar(newJSON)) {
            String s1 = oldJSON.getJSONObject("instance").toString();
            String s2 = newJSON.toString();

            if (! s1.equals(s2)) {
                System.out.println("    check failed: " + file.getName());
                System.out.println("    old => " + s1);
                System.out.println("    new => " + s2);
                fail();
            }
        }
    }
}
