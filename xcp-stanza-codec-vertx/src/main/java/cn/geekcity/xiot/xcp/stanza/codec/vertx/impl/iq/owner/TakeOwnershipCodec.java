package cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.iq.owner;

import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.owner.TakeOwnership;
import io.vertx.core.json.JsonObject;

@Deprecated
public class TakeOwnershipCodec implements IqCodec {

    @Override
    public JsonObject encode(IQQuery query) {
        TakeOwnership.Query q = (TakeOwnership.Query) query;
        return new JsonObject().put(TakeOwnership.Query.DATA, q.data());
    }

    @Override
    public JsonObject encode(IQResult result) {
        return null;
    }

    @Override
    public IQQuery toQuery(String id, JsonObject content) {
        return new TakeOwnership.Query(id, content.getString(TakeOwnership.Query.DATA, ""));
    }

    @Override
    public IQResult toResult(String id, JsonObject content) {
        return new TakeOwnership.Result(id);
    }
}