package cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.iq.device.key;

import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.device.key.SetAccessKey;

import io.vertx.core.json.JsonObject;

public class SetAccessKeyCodec implements IqCodec {

    @Override
    public JsonObject encode(IQQuery query) {
        SetAccessKey.Query q = (SetAccessKey.Query) query;
        return new JsonObject().put(SetAccessKey.Query.KEY, q.key());
    }

    @Override
    public JsonObject encode(IQResult result) {
        return null;
    }

    @Override
    public IQQuery toQuery(String id, JsonObject content) {
        return new SetAccessKey.Query(id, content.getString("key", ""));
    }

    @Override
    public IQResult toResult(String id, JsonObject content) {
        return new SetAccessKey.Result(id);
    }
}