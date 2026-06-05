package cn.geekcity.xiot.xcp.stanza.codec.generic.impl.iq.device.control;

import cn.geekcity.xiot.xcp.stanza.codec.generic.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.device.control.SetProperties;
import cn.geekcity.xiot.spec.codec.generic.operation.PropertyOperationCodec;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * @author ouyang
 */
public class SetPropertiesCodec implements IqCodec {

    @Override
    public JSONObject encode(IQQuery query) {
        SetProperties.Query q = (SetProperties.Query) query;
        return new JSONObject().put(SetProperties.Query.PROPERTIES, PropertyOperationCodec.Set.QUERY.encode(q.properties()));
    }

    @Override
    public JSONObject encode(IQResult result) {
        SetProperties.Result r = (SetProperties.Result) result;
        return new JSONObject().put(SetProperties.Result.PROPERTIES, PropertyOperationCodec.Set.RESULT.encode(r.properties()));
    }

    @Override
    public IQQuery toQuery(String id, JSONObject content) {
        JSONArray properties = content.optJSONArray(SetProperties.Query.PROPERTIES);
        return new SetProperties.Query(id, PropertyOperationCodec.Set.QUERY.decode(properties));
    }

    @Override
    public IQResult toResult(String id, JSONObject content) {
        JSONArray properties = content.optJSONArray(SetProperties.Result.PROPERTIES);
        return new SetProperties.Result(id, PropertyOperationCodec.Set.RESULT.decode(properties));
    }
}