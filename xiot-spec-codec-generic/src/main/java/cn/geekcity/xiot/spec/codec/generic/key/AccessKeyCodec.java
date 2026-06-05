package cn.geekcity.xiot.spec.codec.generic.key;

import cn.geekcity.xiot.spec.key.AccessKey;
import org.json.JSONObject;

public final class AccessKeyCodec {

    private AccessKeyCodec() {
    }

    public static JSONObject encode(AccessKey info) {
        return new JSONObject().put("did", info.did()).put("key", info.key());
    }

    public static AccessKey decode(JSONObject o) {
        return new AccessKey(o.optString("did", ""), o.optString("key"));
    }
}
