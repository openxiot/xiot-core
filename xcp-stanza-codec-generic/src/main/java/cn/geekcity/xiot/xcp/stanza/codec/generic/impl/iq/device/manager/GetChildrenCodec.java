package cn.geekcity.xiot.xcp.stanza.codec.generic.impl.iq.device.manager;

import cn.geekcity.xiot.spec.codec.generic.device.DeviceCodec;
import cn.geekcity.xiot.xcp.stanza.codec.generic.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.device.manager.GetChildren;

import org.json.JSONArray;
import org.json.JSONObject;

/**
 * @author ouyang
 */
public class GetChildrenCodec implements IqCodec {

    @Override
    public JSONObject encode(IQQuery query) {
        GetChildren.Query q = (GetChildren.Query) query;
        return new JSONObject().put(GetChildren.Query.DID, q.did());
    }

    @Override
    public JSONObject encode(IQResult result) {
        GetChildren.Result r = (GetChildren.Result) result;
        return new JSONObject().put(GetChildren.Result.CHILDREN, DeviceCodec.encode(r.children()));
    }

    @Override
    public IQQuery toQuery(String id, JSONObject content) {
        String did = content.optString(GetChildren.Query.DID, "");
        return new GetChildren.Query(id, did);
    }

    @Override
    public IQResult toResult(String id, JSONObject content) {
        JSONArray array = content.optJSONArray(GetChildren.Result.CHILDREN);
        return new GetChildren.Result(id, DeviceCodec.decode(array));
    }
}