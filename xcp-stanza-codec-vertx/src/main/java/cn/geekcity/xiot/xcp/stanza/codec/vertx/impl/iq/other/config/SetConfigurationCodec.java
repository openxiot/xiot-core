package cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.iq.other.config;

import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.other.config.SetConfiguration;
import io.vertx.core.json.JsonObject;

@Deprecated
public class SetConfigurationCodec implements IqCodec {

    @Override
    public JsonObject encode(IQQuery query) {
        SetConfiguration.Query q = (SetConfiguration.Query) query;
        return new JsonObject().put(SetConfiguration.Query.CONFIG, q.config());
    }

    @Override
    public JsonObject encode(IQResult result) {
        return null;
    }

    @Override
    public IQQuery toQuery(String id, JsonObject content) {
        return new SetConfiguration.Query(id, content.getString(SetConfiguration.Query.CONFIG, null));
    }

    @Override
    public IQResult toResult(String id, JsonObject content) {
        return new SetConfiguration.Result(id);
    }
}