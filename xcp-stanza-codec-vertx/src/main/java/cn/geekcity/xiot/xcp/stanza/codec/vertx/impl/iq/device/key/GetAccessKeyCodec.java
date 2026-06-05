package cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.iq.device.key;

import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.device.key.GetAccessKey;

import io.vertx.core.json.JsonObject;

public class GetAccessKeyCodec implements IqCodec {

    @Override
    public JsonObject encode(IQQuery query) {
        return null;
    }

    @Override
    public JsonObject encode(IQResult result) {
        GetAccessKey.Result r = (GetAccessKey.Result) result;
        return new JsonObject().put(GetAccessKey.Result.KEY, r.key());
    }

    @Override
    public IQQuery toQuery(String id, JsonObject content) {
        return new GetAccessKey.Query(id);
    }

    @Override
    public IQResult toResult(String id, JsonObject content) {
        return new GetAccessKey.Result(id, content.getString(GetAccessKey.Result.KEY, ""));
    }
}