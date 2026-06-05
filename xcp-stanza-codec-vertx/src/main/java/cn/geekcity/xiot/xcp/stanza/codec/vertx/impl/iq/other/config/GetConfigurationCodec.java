package cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.iq.other.config;

import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.other.config.GetConfiguration;
import io.vertx.core.json.JsonObject;

@Deprecated
public class GetConfigurationCodec implements IqCodec {

    @Override
    public JsonObject encode(IQQuery query) {
        return null;
    }

    @Override
    public JsonObject encode(IQResult result) {
        GetConfiguration.Result r = (GetConfiguration.Result) result;
        return new JsonObject().put(GetConfiguration.Result.CONFIG, r.config());
    }

    @Override
    public IQQuery toQuery(String id, JsonObject content) {
        return new GetConfiguration.Query(id);
    }

    @Override
    public IQResult toResult(String id, JsonObject content) {
        return new GetConfiguration.Result(id, content.getString(GetConfiguration.Result.CONFIG, null));
    }
}