package cn.geekcity.xiot.xcp.stanza.codec.generic.impl.iq.device.control;

import cn.geekcity.xiot.spec.codec.generic.operation.PropertyOperationCodec;
import cn.geekcity.xiot.xcp.stanza.codec.generic.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.device.control.SetProperty;
import org.json.JSONObject;

/**
 * @author ouyang
 */
public class SetPropertyCodec implements IqCodec {

    @Override
    public JSONObject encode(IQQuery query) {
        SetProperty.Query q = (SetProperty.Query) query;
        return new JSONObject().put(SetProperty.Query.PROPERTY, PropertyOperationCodec.Set.QUERY.encode(q.property()));
    }

    @Override
    public JSONObject encode(IQResult result) {
        SetProperty.Result r = (SetProperty.Result) result;
        return new JSONObject().put(SetProperty.Result.PROPERTY, PropertyOperationCodec.Set.RESULT.encode(r.property()));
    }

    @Override
    public IQQuery toQuery(String id, JSONObject content) {
        JSONObject property = content.optJSONObject(SetProperty.Query.PROPERTY);
        return new SetProperty.Query(id, PropertyOperationCodec.Set.QUERY.decode(property));
    }

    @Override
    public IQResult toResult(String id, JSONObject content) {
        JSONObject property = content.optJSONObject(SetProperty.Result.PROPERTY);
        return new SetProperty.Result(id, PropertyOperationCodec.Set.RESULT.decode(property));
    }
}