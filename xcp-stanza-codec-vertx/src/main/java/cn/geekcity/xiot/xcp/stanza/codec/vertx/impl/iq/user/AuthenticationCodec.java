package cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.iq.user;

import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.user.Authentication;
import io.vertx.core.json.JsonObject;

@Deprecated
public class AuthenticationCodec implements IqCodec {

    @Override
    public JsonObject encode(IQQuery query) {
        Authentication.Query q = (Authentication.Query) query;
        return new JsonObject().put(Authentication.Query.ACCESS_TOKEN, q.accessToken());
    }

    @Override
    public JsonObject encode(IQResult result) {
        return null;
    }

    @Override
    public IQQuery toQuery(String id, JsonObject content) {
        return new Authentication.Query(id, content.getString(Authentication.Query.ACCESS_TOKEN, null));
    }

    @Override
    public IQResult toResult(String id, JsonObject content) {
        return new Authentication.Result(id);
    }
}
