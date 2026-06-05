package cn.geekcity.xiot.spec.codec.vertx.notice.device;

import cn.geekcity.xiot.spec.codec.vertx.summary.SummaryCodec;
import cn.geekcity.xiot.spec.notice.device.impl.DeviceSummaryChanged;
import io.vertx.core.json.JsonObject;

/**
 * @author ouyang
 */
public final class DeviceSummaryChangedCodec {

    private DeviceSummaryChangedCodec() {
    }

    public static JsonObject encode(DeviceSummaryChanged x) {
        JsonObject o = new JsonObject();
        o.put("did", x.did());
        o.put("summary", SummaryCodec.encode(x.summary()));
        o.put("timestamp", x.timestamp());
        return o;
    }

    public static DeviceSummaryChanged decode(JsonObject object) {
        String did = object.getString("did", "");
        JsonObject summary = object.getJsonObject("summary", null);
        Long timestamp = object.getLong("timestamp", System.currentTimeMillis());
        return new DeviceSummaryChanged(timestamp, did).summary(SummaryCodec.decode(summary));
    }
}
