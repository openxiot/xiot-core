package cn.geekcity.xiot.spec.codec.vertx.history;

import cn.geekcity.xiot.spec.history.DeviceHistory;
import cn.geekcity.xiot.spec.history.EventHistory;
import cn.geekcity.xiot.spec.history.PropertyHistory;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class DeviceHistoryCodecTest {

    @Test
    public void test() throws URISyntaxException, IOException {
        decode("/history");
    }

    @Test
    public void testArgumentsKeyRoundTrip() {
        Map<Integer, List<Object>> arguments = new HashMap<>();
        arguments.put(1, Arrays.<Object>asList(42, "on"));
        EventHistory event = new EventHistory(1700000000000L, "did-1.3.1", "did-1.4.1", arguments);
        DeviceHistory history = new DeviceHistory("did-1",
                Collections.singletonList(new PropertyHistory(1700000000000L, "did-1.2.1", 26.5)),
                Collections.singletonList(event));

        JsonObject encoded = DeviceHistoryCodec.encode(history);
        // JSON 里 Integer 键是字符串键
        JsonObject encodedEvent = encoded.getJsonArray("events").getJsonObject(0);
        assertEquals("[42,\"on\"]", encodedEvent.getJsonObject("arguments").getValue("1").toString());

        DeviceHistory decoded = DeviceHistoryCodec.decode(encoded);
        Map<Integer, List<Object>> decodedArguments = decoded.events().get(0).arguments();
        assertEquals(Integer.valueOf(1), decodedArguments.keySet().iterator().next());
        assertEquals(Arrays.<Object>asList(42, "on"), decodedArguments.get(1));
    }

    @Test
    public void testNullArgumentsSymmetric() {
        EventHistory event = new EventHistory(1L, "did-1.3.1", null, null);
        DeviceHistory history = new DeviceHistory("did-1",
                Collections.<PropertyHistory>emptyList(),
                Collections.singletonList(event));

        JsonObject encoded = DeviceHistoryCodec.encode(history);
        JsonObject eventObject = encoded.getJsonArray("events").getJsonObject(0);
        assertNull(eventObject.getValue("arguments"));
        assertNull(eventObject.getValue("oid"));

        // decode → encode 与原文逐字相等
        assertEquals(encoded, DeviceHistoryCodec.encode(DeviceHistoryCodec.decode(encoded)));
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
            throw new IllegalArgumentException("invalid file: " + file.getAbsolutePath());
        }

        JsonObject o = new JsonObject(new String(Files.readAllBytes(file.toPath())));

        DeviceHistory history = DeviceHistoryCodec.decode(o);
        JsonObject newO = DeviceHistoryCodec.encode(history);

        assertEquals(o, newO);
    }
}
