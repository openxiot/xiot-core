package cn.geekcity.xiot.spec.codec.generic.notice;

import cn.geekcity.xiot.spec.notice.owner.OwnerNotice;
import org.json.JSONObject;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;

import static org.junit.Assert.fail;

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

        JSONObject object = new JSONObject(new String(Files.readAllBytes(file.toPath())));
        String type = object.getString("type");
        JSONObject payload = object.getJSONObject("payload");

        OwnerNoticeCodec codec = new OwnerNoticeCodec();
        OwnerNotice notice = codec.decode(type, payload);
        JSONObject newPayload = codec.encode(notice);

        if (! payload.similar(newPayload)) {
            String s1 = payload.toString();
            String s2 = newPayload.toString();

            if (! s1.equals(s2)) {
                System.out.println("    check failed: " + file.getAbsolutePath());
                System.out.println("    old => " + s1);
                System.out.println("    new => " + s2);
                fail();
            }
        }
    }
}