package cn.geekcity.xiot.spec.codec.fastjson.key;

import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.key.AccessKey;

public final class AccessKeyCodec {

    private AccessKeyCodec() {
    }

    public static JSONObject encode(AccessKey info) {
        return new JSONObject().fluentPut("did", info.did()).fluentPut("key", info.key());
    }

    public static AccessKey decode(JSONObject o) {
        return new AccessKey(FastJsonUtil.getStringWithDefault(o, "did", ""), o.getString("key"));
    }
}
