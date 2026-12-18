package cn.geekcity.xiot.spec.codec.vertx.history;

import cn.geekcity.xiot.spec.codec.vertx.summary.SummaryCodec;
import cn.geekcity.xiot.spec.history.DeviceChangedHistory;
import cn.geekcity.xiot.spec.history.EventOccurredHistory;
import cn.geekcity.xiot.spec.history.PropertyChangedHistory;
import cn.geekcity.xiot.spec.history.SummaryChangedHistory;
import cn.geekcity.xiot.spec.summary.Summary;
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
import static org.junit.Assert.assertTrue;

public class DeviceChangedHistoryCodecTest {

    @Test
    public void test() throws URISyntaxException, IOException {
        decode("/history");
    }

    @Test
    public void testArgumentsKeyRoundTrip() {
        Map<Integer, List<Object>> arguments = new HashMap<>();
        arguments.put(1, Arrays.<Object>asList(42, "on"));
        EventOccurredHistory event = new EventOccurredHistory(1700000000000L, "did-1.3.1", "did-1.4.1", arguments);
        DeviceChangedHistory history = new DeviceChangedHistory("did-1",
                Collections.singletonList(new PropertyChangedHistory(1700000000000L, "did-1.2.1", 26.5)),
                Collections.singletonList(event));

        JsonObject encoded = DeviceChangedHistoryCodec.encode(history);
        // JSON 里 Integer 键是字符串键
        JsonObject encodedEvent = encoded.getJsonArray("events").getJsonObject(0);
        assertEquals("[42,\"on\"]", encodedEvent.getJsonObject("arguments").getValue("1").toString());

        DeviceChangedHistory decoded = DeviceChangedHistoryCodec.decode(encoded);
        Map<Integer, List<Object>> decodedArguments = decoded.events().get(0).arguments();
        assertEquals(Integer.valueOf(1), decodedArguments.keySet().iterator().next());
        assertEquals(Arrays.<Object>asList(42, "on"), decodedArguments.get(1));
    }

    @Test
    public void testNullArgumentsSymmetric() {
        EventOccurredHistory event = new EventOccurredHistory(1L, "did-1.3.1", null, null);
        DeviceChangedHistory history = new DeviceChangedHistory("did-1",
                Collections.<PropertyChangedHistory>emptyList(),
                Collections.singletonList(event));

        JsonObject encoded = DeviceChangedHistoryCodec.encode(history);
        JsonObject eventObject = encoded.getJsonArray("events").getJsonObject(0);
        assertNull(eventObject.getValue("arguments"));
        assertNull(eventObject.getValue("oid"));

        // decode → encode 与原文逐字相等
        assertEquals(encoded, DeviceChangedHistoryCodec.encode(DeviceChangedHistoryCodec.decode(encoded)));
    }

    @Test
    public void testSummaryRoundTrip() {
        Summary summary = SummaryCodec.decode(new JsonObject()
                .put("type", "urn:homekit-spec:device:lightbulb:00000005:yingtuo:zzz:1")
                .put("online", true)
                .put("protocol", "virtual")
                .put("parentId", "CC:22:3D:E3:CE:01@25")
                .put("cloudId", "xxx")
                .put("members", new JsonArray().add("aaa").add("bbb"))
                .put("lastOnline", 1728009355409L)
                .put("lastOffline", 1728009355409L));
        DeviceChangedHistory history = new DeviceChangedHistory("did-1",
                Collections.<PropertyChangedHistory>emptyList(),
                Collections.<EventOccurredHistory>emptyList())
                .summaries(Collections.singletonList(new SummaryChangedHistory(1700000005000L, summary)));

        JsonObject encoded = DeviceChangedHistoryCodec.encode(history);
        JsonObject entry = encoded.getJsonArray("summaries").getJsonObject(0);
        assertEquals(Long.valueOf(1700000005000L), entry.getLong("timestamp"));
        JsonObject snapshot = entry.getJsonObject("summary");
        assertEquals(Boolean.TRUE, snapshot.getBoolean("online"));
        assertEquals("virtual", snapshot.getString("protocol"));

        // decode → encode 与原文逐字相等
        assertEquals(encoded, DeviceChangedHistoryCodec.encode(DeviceChangedHistoryCodec.decode(encoded)));
    }

    @Test
    public void testMissingSummariesKeyDecodesEmpty() {
        // 旧信封没有 summaries 键：decode 得空表，encode 补写恒定空数组
        JsonObject legacy = new JsonObject()
                .put("did", "did-1")
                .put("properties", new JsonArray())
                .put("events", new JsonArray());
        DeviceChangedHistory decoded = DeviceChangedHistoryCodec.decode(legacy);
        assertTrue(decoded.summaries().isEmpty());

        JsonObject reencoded = DeviceChangedHistoryCodec.encode(decoded);
        assertEquals(new JsonArray(), reencoded.getJsonArray("summaries"));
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

        DeviceChangedHistory history = DeviceChangedHistoryCodec.decode(o);
        JsonObject newO = DeviceChangedHistoryCodec.encode(history);

        assertEquals(o, newO);
    }
}
