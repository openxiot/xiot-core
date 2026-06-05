package cn.geekcity.xiot.spec.codec.vertx.notice.owner;

import cn.geekcity.xiot.spec.codec.vertx.summary.SummaryCodec;
import cn.geekcity.xiot.spec.notice.owner.impl.OwnerDeviceSummaryChanged;
import io.vertx.core.json.JsonObject;

/**
 * @author ouyang
 */
public final class OwnerDeviceSummaryChangedCodec {

    private OwnerDeviceSummaryChangedCodec() {
    }

    public static JsonObject encode(OwnerDeviceSummaryChanged x) {
        JsonObject o = new JsonObject();
        o.put("appId", x.appId());
        o.put("ownerId", x.ownerId());
        o.put("userId", x.userId());

        o.put("did", x.did());
        o.put("summary", SummaryCodec.encode(x.summary()));
        o.put("timestamp", x.timestamp());
        return o;
    }

    public static OwnerDeviceSummaryChanged decode(JsonObject object) {
        String appId = object.getString("appId", "");
        String ownerId = object.getString("ownerId", "");
        String userId = object.getString("userId", null);

        String did = object.getString("did", "");
        JsonObject summary = object.getJsonObject("summary");
        Long timestamp = object.getLong("timestamp", System.currentTimeMillis());
        return new OwnerDeviceSummaryChanged(timestamp, appId, ownerId, userId, did, SummaryCodec.decode(summary));
    }
}
