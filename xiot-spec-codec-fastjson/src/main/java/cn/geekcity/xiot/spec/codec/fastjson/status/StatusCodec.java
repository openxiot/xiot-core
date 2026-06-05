package cn.geekcity.xiot.spec.codec.fastjson.status;

import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.status.AbstractStatus;

public final class StatusCodec {

    private StatusCodec() {
    }

    public static AbstractStatus decode(JSONObject o) {
        int status = FastJsonUtil.getIntWithDefault(o, "status", 0);
        String description = FastJsonUtil.getStringWithDefault(o, "description", "description");
        return new AbstractStatus(status, description);
    }

    public static JSONObject encode(AbstractStatus status) {
        JSONObject o = new JSONObject();
        o.put("status", status.status());
        o.put("description", status.description());
        return o;
    }
}
