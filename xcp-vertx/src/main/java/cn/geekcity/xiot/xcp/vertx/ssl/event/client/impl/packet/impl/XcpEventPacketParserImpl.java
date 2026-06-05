package cn.geekcity.xiot.xcp.vertx.ssl.event.client.impl.packet.impl;

import cn.geekcity.xiot.xcp.vertx.ssl.event.client.impl.packet.XcpEventPacketParser;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.impl.logging.Logger;
import io.vertx.core.impl.logging.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

public class XcpEventPacketParserImpl implements XcpEventPacketParser {

    private final Logger logger = LoggerFactory.getLogger(XcpEventPacketParserImpl.class.getSimpleName());
    private static final String SSE_EVENT = "event";
    private static final String SSE_ID = "id";
    private static final String SSE_RETRY = "retry";
    private static final String SSE_DATA = "data";
    private Buffer buffer;
    private boolean completed = false;
    private String event;
    private String id;
    private String retry;
    private String data;

    @Override
    public void parse(Buffer buffer) {
        this.put(buffer);

        // 不管粘包情况如何，只有收到一个完整的报文（以\n\n结束）才处理
        if (isCompletePacket()) {
            String txt = getPacketText();
            Map<String, String> fields = new HashMap<>();

            // data 可能被折成多行，需要拼接
            // data: {\n
            // data: "foo": "bar",\n
            // data: "baz", 555\n
            // data: }\n\n
            for (String line : txt.split("\n")) {
                int colonIndex = line.indexOf(':');
                if (colonIndex > 0) {
                    // 提取 key（冒号前部分，去除首尾空格）
                    String key = line.substring(0, colonIndex).trim();

                    // 提取 value（冒号后部分，去除首尾空格）
                    String value = line.substring(colonIndex + 1).trim();

                    if (key.equals(SSE_DATA)) {
                        fields.merge(key, value, (a, b) -> a + b);
                    } else {
                        fields.put(key, value);
                    }
                }
            }

            this.buffer = null;
            this.completed = true;
            this.event = fields.get(SSE_EVENT);
            this.id = fields.get(SSE_ID);
            this.retry = fields.get(SSE_RETRY);
            this.data = fields.get(SSE_DATA);

            // event字段如果为空，则认为是默认值：message
            if (this.event == null) {
                this.event = "message";
            }
        }
    }

    @Override
    public boolean completed() {
        return completed;
    }

    @Override
    public String event() {
        return event;
    }

    @Override
    public String id() {
        return id;
    }

    @Override
    public String retry() {
        return retry;
    }

    @Override
    public String data() {
        return data;
    }

    private void put(Buffer buffer) {
        this.completed = false;

        if (this.buffer == null) {
            this.buffer = buffer;
        } else {
            this.buffer.appendBuffer(buffer);
        }
    }

    private String getPacketText() {
        if (buffer != null) {
            return buffer.toString();
        } else {
            return "";
        }
    }

    // 是否以2个\n\n字符结束
    private boolean isCompletePacket() {
        int length = buffer.length();
        if (length >= 2) {
            byte secondLast = buffer.getByte(length - 2);
            byte last = buffer.getByte(length - 1);
            return secondLast == 0x0A && last == 0x0A;
        } else {
            return false;
        }
    }
}
