package cn.geekcity.xiot.xcp.vertx.ssl.event.client.impl;

import cn.geekcity.xiot.spec.notice.Notice;
import cn.geekcity.xiot.spec.notice.NoticeCodec;
import io.vertx.core.Handler;
import io.vertx.core.json.JsonObject;

public class XcpEventHandler {

    private final NoticeCodec<? extends Notice, JsonObject> codec;
    private final Handler<Notice> handler;

    public XcpEventHandler(
            NoticeCodec<? extends Notice, JsonObject> codec,
            Handler<Notice> handler
    ) {
        this.codec = codec;
        this.handler = handler;
    }

    public void handle(String data) {
        JsonObject o = new JsonObject(data);
        Notice notice = codec.decode(o);
        handler.handle(notice);
    }
}
