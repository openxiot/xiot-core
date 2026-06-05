package cn.geekcity.xiot.spec.codec.vertx.notice.owner;

import cn.geekcity.xiot.spec.codec.vertx.somewhere.SomewhereCodec;
import cn.geekcity.xiot.spec.codec.vertx.summary.SummaryCodec;
import cn.geekcity.xiot.spec.notice.owner.impl.OwnerDeviceAdded;
import cn.geekcity.xiot.spec.where.Somewhere;
import io.vertx.core.json.JsonObject;

/**
 * @author ouyang
 */
public final class OwnerDeviceAddedCodec {

    private OwnerDeviceAddedCodec() {
    }

    public static JsonObject encode(OwnerDeviceAdded x) {
        JsonObject o = new JsonObject();
        o.put("appId", x.appId());
        o.put("ownerId", x.ownerId());
        o.put("userId", x.userId());

        o.put("did", x.did());
        o.put("summary", SummaryCodec.encode(x.summary()));
        o.put("timestamp", x.timestamp());

        if (x.somewhere() != null) {
            o.put("somewhere", SomewhereCodec.encode(x.somewhere()));
        }

        return o;
    }

    public static OwnerDeviceAdded decode(JsonObject object) {
        String appId = object.getString("appId", "");
        String ownerId = object.getString("ownerId", "");
        String userId = object.getString("userId", null);

        String did = object.getString("did", "");
        JsonObject summary = object.getJsonObject("summary");
        JsonObject somewhere = object.getJsonObject("somewhere", null);

        Long timestamp = object.getLong("timestamp", System.currentTimeMillis());
        return new OwnerDeviceAdded(
                timestamp,
                appId,
                ownerId,
                userId,
                did,
                SummaryCodec.decode(summary),
                SomewhereCodec.decode(somewhere)
        );
    }
}
