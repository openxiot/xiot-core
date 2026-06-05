package cn.geekcity.xiot.xcp.stanza.codec.generic.impl.iq.user;

import cn.geekcity.xiot.xcp.stanza.codec.generic.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.user.Authentication;
import org.json.JSONObject;

@Deprecated
public class AuthenticationCodec implements IqCodec {

    @Override
    public JSONObject encode(IQQuery query) {
        Authentication.Query q = (Authentication.Query) query;
        return new JSONObject().put(Authentication.Query.ACCESS_TOKEN, q.accessToken());
    }

    @Override
    public JSONObject encode(IQResult result) {
        return null;
    }

    @Override
    public IQQuery toQuery(String id, JSONObject content) {
        return new Authentication.Query(id, content.optString(Authentication.Query.ACCESS_TOKEN, null));
    }

    @Override
    public IQResult toResult(String id, JSONObject content) {
        return new Authentication.Result(id);
    }
}
