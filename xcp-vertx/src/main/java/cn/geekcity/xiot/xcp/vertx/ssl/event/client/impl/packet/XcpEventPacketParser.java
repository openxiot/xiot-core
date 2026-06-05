package cn.geekcity.xiot.xcp.vertx.ssl.event.client.impl.packet;

import cn.geekcity.xiot.xcp.vertx.ssl.event.client.impl.packet.impl.XcpEventPacketParserImpl;
import io.vertx.core.buffer.Buffer;

public interface XcpEventPacketParser {

    static XcpEventPacketParser create() {
        return new XcpEventPacketParserImpl();
    }

    /**
     * 放入一个buffer进行处理
     * @param buffer buffer
     */
    void parse(Buffer buffer);

    /**
     * 是否处理完成？如果是，则可以读event,id,retry,data等字段。
     * @return true: 是，false: 否
     */
    boolean completed();

    /**
     * field: event
     * @return event
     */
    String event();

    /**
     * field: id
     * @return id
     */
    String id();

    /**
     * field: retry
     * @return retry
     */
    String retry();

    /**
     * field: data
     * @return data
     */
    String data();
}
