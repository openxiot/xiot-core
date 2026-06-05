package cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.iq.user;

import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.user.SetUserEventFilter;
import io.vertx.core.json.JsonObject;

public class SetUserEventFilterCodec implements IqCodec {

    @Override
    public JsonObject encode(IQQuery query) {
        SetUserEventFilter.Query q = (SetUserEventFilter.Query) query;
        return new JsonObject().put(SetUserEventFilter.Query.SPACE_ID, q.spaceId());
    }

    @Override
    public JsonObject encode(IQResult result) {
        return null;
    }

    @Override
    public IQQuery toQuery(String id, JsonObject content) {
        return new SetUserEventFilter.Query(id, content.getString(SetUserEventFilter.Query.SPACE_ID, null));
    }

    @Override
    public IQResult toResult(String id, JsonObject content) {
        return new SetUserEventFilter.Result(id);
    }
}
