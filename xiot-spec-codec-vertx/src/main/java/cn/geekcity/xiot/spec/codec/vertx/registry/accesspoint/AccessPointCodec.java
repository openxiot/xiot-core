package cn.geekcity.xiot.spec.codec.vertx.registry.accesspoint;

import cn.geekcity.xiot.spec.codec.vertx.registry.accesspoint.impl.AccessPointEventbusCodec;
import cn.geekcity.xiot.spec.codec.vertx.registry.accesspoint.impl.AccessPointHttpCodec;
import cn.geekcity.xiot.spec.registry.accesspoint.AccessPoint;
import cn.geekcity.xiot.spec.registry.accesspoint.impl.AccessPointEventbus;
import cn.geekcity.xiot.spec.registry.accesspoint.impl.AccessPointHttp;
import io.vertx.core.json.JsonObject;

public class AccessPointCodec {

    public static AccessPoint decode(JsonObject o) {
        AccessPoint.Type type = AccessPoint.Type.fromString(o.getString("type", ""));
        switch (type) {
            case EVENTBUS:
                return AccessPointEventbusCodec.decode(o.getJsonObject("eventbus", new JsonObject()));

            case HTTP:
                return AccessPointHttpCodec.decode(o.getJsonObject("http", new JsonObject()));

            default:
                return null;
        }
    }

    public static JsonObject encode(AccessPoint accessPoint) {
        JsonObject o = new JsonObject().put("type", accessPoint.type().toString());

        if (accessPoint instanceof AccessPointEventbus) {
            o.put("eventbus", AccessPointEventbusCodec.encode((AccessPointEventbus) accessPoint));
        } else if (accessPoint instanceof AccessPointHttp) {
            o.put("http", AccessPointHttpCodec.encode((AccessPointHttp) accessPoint));
        }

        return o;
    }
}
