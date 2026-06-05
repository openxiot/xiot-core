package cn.geekcity.xiot.xcp.stanza.codec.generic.impl.iq.device.manager;

import cn.geekcity.xiot.xcp.stanza.codec.generic.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.device.manager.RemoveChild;
import org.json.JSONObject;

/**
 * @author ouyang
 */
@Deprecated
public class RemoveChildCodec implements IqCodec {

    @Override
    public JSONObject encode(IQQuery query) {
        RemoveChild.Query q = (RemoveChild.Query) query;
        return new JSONObject()
                .put(RemoveChild.Query.DID, q.did())
                .put(RemoveChild.Query.CHILD, q.childId());
    }

    @Override
    public JSONObject encode(IQResult result) {
        return null;
    }

    @Override
    public IQQuery toQuery(String id, JSONObject content) {
        String did = content.optString(RemoveChild.Query.DID, "");
        String child = content.optString(RemoveChild.Query.CHILD, "");
        return new RemoveChild.Query(id, did, child);
    }

    @Override
    public IQResult toResult(String id, JSONObject content) {
        return new RemoveChild.Result(id);
    }
}