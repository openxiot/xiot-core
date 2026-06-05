package cn.geekcity.xiot.xcp.stanza.codec.generic.impl.iq.device.control;

import cn.geekcity.xiot.spec.codec.generic.operation.PropertyOperationCodec;
import cn.geekcity.xiot.spec.operation.PropertyOperation;
import cn.geekcity.xiot.xcp.stanza.codec.generic.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.device.control.GetProperty;
import org.json.JSONObject;

/**
 * @author ouyang`
 */
public class GetPropertyCodec implements IqCodec {

    @Override
    public JSONObject encode(IQQuery query) {
        GetProperty.Query q = (GetProperty.Query) query;
        return new JSONObject().put(GetProperty.Query.PID, PropertyOperationCodec.Get.QUERY.encode(q.property()));
    }

    @Override
    public JSONObject encode(IQResult result) {
        GetProperty.Result r = (GetProperty.Result) result;
        return new JSONObject().put(GetProperty.Result.PROPERTY, PropertyOperationCodec.Get.RESULT.encode(r.property()));
    }

    @Override
    public IQQuery toQuery(String id, JSONObject content) {
        String pid = content.optString(GetProperty.Query.PID);
        return new GetProperty.Query(id, new PropertyOperation(pid));
    }

    @Override
    public IQResult toResult(String id, JSONObject content) {
        JSONObject property = content.optJSONObject(GetProperty.Result.PROPERTY);
        return new GetProperty.Result(id, PropertyOperationCodec.Get.RESULT.decode(property));
    }
}