package cn.geekcity.xiot.spec.codec.vertx.notice.owner;

import cn.geekcity.xiot.spec.codec.vertx.somewhere.SomewhereCodec;
import cn.geekcity.xiot.spec.notice.owner.impl.OwnerDeviceSomewhereChanged;
import io.vertx.core.json.JsonObject;

/**
 * @author ouyang
 */
public final class OwnerDeviceSomewhereChangedCodec {

    private OwnerDeviceSomewhereChangedCodec() {
    }

    public static JsonObject encode(OwnerDeviceSomewhereChanged x) {
        JsonObject o = new JsonObject();
        o.put("appId", x.appId());
        o.put("ownerId", x.ownerId());
        o.put("userId", x.userId());

        o.put("did", x.did());
        o.put("somewhere", SomewhereCodec.encode(x.somewhere()));
        o.put("timestamp", x.timestamp());
        return o;
    }

    public static OwnerDeviceSomewhereChanged decode(JsonObject object) {
        String appId = object.getString("appId", "");
        String ownerId = object.getString("ownerId", "");
        String userId = object.getString("userId", null);

        String did = object.getString("did", "");
        JsonObject somewhere = object.getJsonObject("somewhere");
        Long timestamp = object.getLong("timestamp", System.currentTimeMillis());
        return new OwnerDeviceSomewhereChanged(timestamp, appId, ownerId, userId, did, SomewhereCodec.decode(somewhere));
    }
}
