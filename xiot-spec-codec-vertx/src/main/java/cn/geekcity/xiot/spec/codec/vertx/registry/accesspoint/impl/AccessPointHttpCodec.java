package cn.geekcity.xiot.spec.codec.vertx.registry.accesspoint.impl;

import cn.geekcity.xiot.spec.registry.accesspoint.impl.AccessPointHttp;
import io.vertx.core.json.JsonObject;

public class AccessPointHttpCodec {

    public static AccessPointHttp decode(JsonObject o) {
        return new AccessPointHttp(
                o.getString("host", "null"),
                o.getInteger("port", 0));
    }

    public static JsonObject encode(AccessPointHttp a) {
        return new JsonObject()
                .put("host", a.host())
                .put("port", a.port());
    }
}
