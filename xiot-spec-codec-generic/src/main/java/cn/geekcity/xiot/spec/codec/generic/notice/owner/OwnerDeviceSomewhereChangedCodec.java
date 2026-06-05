package cn.geekcity.xiot.spec.codec.generic.notice.owner;

import cn.geekcity.xiot.spec.codec.generic.somewhere.SomewhereCodec;
import cn.geekcity.xiot.spec.notice.owner.impl.OwnerDeviceSomewhereChanged;
import org.json.JSONObject;

/**
 * @author ouyang
 */
public final class OwnerDeviceSomewhereChangedCodec {

    private OwnerDeviceSomewhereChangedCodec() {
    }

    public static JSONObject encode(OwnerDeviceSomewhereChanged x) {
        JSONObject o = new JSONObject();
        o.put("appId", x.appId());
        o.put("ownerId", x.ownerId());
        o.put("userId", x.userId());

        o.put("did", x.did());
        o.put("somewhere", SomewhereCodec.encode(x.somewhere()));
        o.put("timestamp", x.timestamp());
		return o;
    }

    public static OwnerDeviceSomewhereChanged decode(JSONObject object) {
        String appId = object.optString("appId", "");
        String ownerId = object.optString("ownerId", "");
        String userId = object.optString("userId", null);

        String did = object.optString("did", "");
        JSONObject somewhere = object.optJSONObject("somewhere");
        Long timestamp = object.optLong("timestamp", System.currentTimeMillis());
		return new OwnerDeviceSomewhereChanged(timestamp, appId, ownerId, userId, did, SomewhereCodec.decode(somewhere));
    }
}
