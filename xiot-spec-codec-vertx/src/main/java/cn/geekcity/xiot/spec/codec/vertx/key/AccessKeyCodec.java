package cn.geekcity.xiot.spec.codec.vertx.key;

import cn.geekcity.xiot.spec.key.AccessKey;
import io.vertx.core.json.JsonObject;

public final class AccessKeyCodec {

    private AccessKeyCodec() {
    }

    public static JsonObject encode(AccessKey info) {
        return new JsonObject().put("did", info.did()).put("key", info.key());
    }

    public static AccessKey decode(JsonObject o) {
        return new AccessKey(o.getString("did", ""), o.getString("key"));
    }
}
