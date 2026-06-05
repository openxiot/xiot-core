package cn.geekcity.xiot.spec.codec.fastjson.image;

import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.image.DeviceImage;
import org.junit.Assert;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;

import static cn.geekcity.xiot.spec.codec.fastjson.util.FileUtil.getFile;

/**
 * Author zhanghaitao039
 * create 2022/1/14 7:36 下午
 */
public class DeviceImageCodecTest {

    @Test
    public void test1() throws URISyntaxException, IOException {
        File file = getFile("/image/urn_ke-spec_group_switch_11161111_tuya_switch-model_1.json");
        JSONObject oldJSON = JSONObject.parseObject(new String(Files.readAllBytes(file.toPath())));
        DeviceImage instance = DeviceImageCodec.decode(oldJSON.getJSONObject("instance"));
        JSONObject newJSON = DeviceImageCodec.encode(instance);
        Assert.assertEquals(oldJSON.getJSONObject("instance"), newJSON);
    }
}
