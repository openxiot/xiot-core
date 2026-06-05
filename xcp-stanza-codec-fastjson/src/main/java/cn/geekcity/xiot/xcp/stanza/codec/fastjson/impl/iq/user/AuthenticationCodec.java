package cn.geekcity.xiot.xcp.stanza.codec.fastjson.impl.iq.user;

import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.xcp.stanza.codec.fastjson.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.user.Authentication;

@Deprecated
public class AuthenticationCodec implements IqCodec {

    @Override
    public JSONObject encode(IQQuery query) {
        Authentication.Query q = (Authentication.Query) query;
        return new JSONObject().fluentPut(Authentication.Query.ACCESS_TOKEN, q.accessToken());
    }

    @Override
    public JSONObject encode(IQResult result) {
        return null;
    }

    @Override
    public IQQuery toQuery(String id, JSONObject content) {
        return new Authentication.Query(id, FastJsonUtil.getStringWithDefault(content, Authentication.Query.ACCESS_TOKEN, null));
    }

    @Override
    public IQResult toResult(String id, JSONObject content) {
        return new Authentication.Result(id);
    }
}
