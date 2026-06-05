package cn.geekcity.xiot.xcp.stanza.codec.generic.impl.iq.owner;

import cn.geekcity.xiot.xcp.stanza.codec.generic.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.owner.TakeOwnership;
import org.json.JSONObject;

@Deprecated
public class TakeOwnershipCodec implements IqCodec {

    @Override
    public JSONObject encode(IQQuery query) {
        TakeOwnership.Query q = (TakeOwnership.Query) query;
        return new JSONObject().put(TakeOwnership.Query.DATA, q.data());
    }

    @Override
    public JSONObject encode(IQResult result) {
        return null;
    }

    @Override
    public IQQuery toQuery(String id, JSONObject content) {
        return new TakeOwnership.Query(id, content.optString(TakeOwnership.Query.DATA, ""));
    }

    @Override
    public IQResult toResult(String id, JSONObject content) {
        return new TakeOwnership.Result(id);
    }
}