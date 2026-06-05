package cn.geekcity.xiot.spec.codec.fastjson.app.authorization;

import cn.geekcity.xiot.spec.app.authorization.Authorization;
import cn.geekcity.xiot.spec.app.authorization.impl.AuthorizationEventbusImpl;
import com.alibaba.fastjson.JSONObject;

public class AuthorizationEventbusImplCodec {

    public static Authorization decode(JSONObject o) {
        return new AuthorizationEventbusImpl(o.getString("address"));
    }

    public static JSONObject encode(AuthorizationEventbusImpl e) {
        return new JSONObject().fluentPut("address", e.address());
    }
}
