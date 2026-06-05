package cn.geekcity.xiot.spec.codec.vertx.notice;

import cn.geekcity.xiot.spec.notice.owner.OwnerNotice;
import io.vertx.core.json.JsonObject;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;

import static org.junit.Assert.assertEquals;

public class OwnerNoticeCodecTest {

    @Test
    public void test() throws URISyntaxException, IOException {
        decode("/notice/owner");
        decode("/notice/owner/space");
        decode("/notice/owner/space/devices");
        decode("/notice/owner/space/rules");
        decode("/notice/owner/space/users");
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

        JsonObject object = new JsonObject(new String(Files.readAllBytes(file.toPath())));
        String type = object.getString("type");
        JsonObject payload = object.getJsonObject("payload");

        OwnerNoticeCodec codec = new OwnerNoticeCodec();
        OwnerNotice notice = codec.decode(type, payload);
        JsonObject newPayload = codec.encode(notice);

        assertEquals(payload, newPayload);
    }
}