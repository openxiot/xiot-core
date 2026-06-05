package cn.geekcity.xiot.spec.codec.vertx.registry.accesspoint.impl;

import cn.geekcity.xiot.spec.registry.accesspoint.impl.AccessPointEventbus;
import io.vertx.core.json.JsonObject;

public class AccessPointEventbusCodec {

    public static AccessPointEventbus decode(JsonObject o) {
        return new AccessPointEventbus(o.getString("address", "null"));
    }

    public static JsonObject encode(AccessPointEventbus accessPoint) {
        return new JsonObject()
                .put("address", accessPoint.address());
    }
}
