package cn.geekcity.xiot.spec.codec.fastjson.app.authorization;

import cn.geekcity.xiot.spec.app.authorization.Authorization;
import cn.geekcity.xiot.spec.app.authorization.impl.AuthorizationHttpImpl;
import com.alibaba.fastjson.JSONObject;

public class AuthorizationHttpImplCodec {
    public static Authorization decode(JSONObject o) {
        return new AuthorizationHttpImpl(o.getString("url"));
    }

    public static JSONObject encode(AuthorizationHttpImpl e) {
        return new JSONObject().fluentPut("url", e.url());
    }
}
