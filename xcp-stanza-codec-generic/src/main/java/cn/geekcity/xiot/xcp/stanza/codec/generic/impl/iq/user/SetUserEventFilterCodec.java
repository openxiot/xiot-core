package cn.geekcity.xiot.xcp.stanza.codec.generic.impl.iq.user;

import cn.geekcity.xiot.xcp.stanza.codec.generic.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.user.SetUserEventFilter;
import org.json.JSONObject;

public class SetUserEventFilterCodec implements IqCodec {

    @Override
    public JSONObject encode(IQQuery query) {
        SetUserEventFilter.Query q = (SetUserEventFilter.Query) query;
        return new JSONObject().put(SetUserEventFilter.Query.SPACE_ID, q.spaceId());
    }

    @Override
    public JSONObject encode(IQResult result) {
        return null;
    }

    @Override
    public IQQuery toQuery(String id, JSONObject content) {
        return new SetUserEventFilter.Query(id, content.optString(SetUserEventFilter.Query.SPACE_ID, null));
    }

    @Override
    public IQResult toResult(String id, JSONObject content) {
        return new SetUserEventFilter.Result(id);
    }
}
