package cn.geekcity.xiot.spec.codec.fastjson.notice.owner;

import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.summary.SummaryCodec;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.notice.owner.impl.OwnerDeviceAdded;

/**
 * @author ouyang
 */
public final class OwnerDeviceAddedCodec {

    private OwnerDeviceAddedCodec() {
    }

    public static JSONObject encode(OwnerDeviceAdded x) {
        JSONObject o = new JSONObject();
        o.put("appId", x.appId());
        o.put("ownerId", x.ownerId());
        o.put("userId", x.userId());

        o.put("did", x.did());
        o.put("summary", SummaryCodec.encode(x.summary()));
        o.put("timestamp", x.timestamp());
        return o;
    }

    public static OwnerDeviceAdded decode(JSONObject o) {
        String appId = FastJsonUtil.getStringWithDefault(o, "appId", "");
        String ownerId = FastJsonUtil.getStringWithDefault(o, "ownerId", "");
        String userId = FastJsonUtil.getStringWithDefault(o, "userId", null);

        String did = FastJsonUtil.getStringWithDefault(o, "did", "");
        JSONObject summary = o.getJSONObject("summary");
        Long timestamp = FastJsonUtil.getLongWithDefault(o, "timestamp", System.currentTimeMillis());
        return new OwnerDeviceAdded(timestamp, appId, ownerId, userId, did, SummaryCodec.decode(summary));
    }
}
