package cn.geekcity.xiot.xcp.stanza.codec.generic.impl.iq.other.config;

import cn.geekcity.xiot.xcp.stanza.codec.generic.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.other.config.SetConfiguration;
import org.json.JSONObject;

public class SetConfigurationCodec implements IqCodec {

    @Override
    public JSONObject encode(IQQuery query) {
        SetConfiguration.Query q = (SetConfiguration.Query) query;
        return new JSONObject().put(SetConfiguration.Query.CONFIG, q.config());
    }

    @Override
    public JSONObject encode(IQResult result) {
        return null;
    }

    @Override
    public IQQuery toQuery(String id, JSONObject content) {
        return new SetConfiguration.Query(id, content.optString(SetConfiguration.Query.CONFIG, null));
    }

    @Override
    public IQResult toResult(String id, JSONObject content) {
        return new SetConfiguration.Result(id);
    }
}