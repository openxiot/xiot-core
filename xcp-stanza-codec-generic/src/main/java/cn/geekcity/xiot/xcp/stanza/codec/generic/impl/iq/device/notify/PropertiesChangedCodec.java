package cn.geekcity.xiot.xcp.stanza.codec.generic.impl.iq.device.notify;

import cn.geekcity.xiot.spec.codec.generic.operation.PropertyOperationCodec;
import cn.geekcity.xiot.xcp.stanza.codec.generic.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.device.notify.PropertiesChanged;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * @author ouyang
 */
public class PropertiesChangedCodec implements IqCodec {

    @Override
    public JSONObject encode(IQQuery query) {
        PropertiesChanged.Query q = (PropertiesChanged.Query) query;
        return new JSONObject().put(PropertiesChanged.Query.PROPERTIES, PropertyOperationCodec.Set.QUERY.encode(q.properties()));
    }

    @Override
    public JSONObject encode(IQResult result) {
        PropertiesChanged.Result r = (PropertiesChanged.Result) result;
        return new JSONObject().put(PropertiesChanged.Result.PROPERTIES, PropertyOperationCodec.Set.RESULT.encode(r.properties()));
    }

    @Override
    public IQQuery toQuery(String id, JSONObject content) {
        JSONArray properties = content.getJSONArray(PropertiesChanged.Query.PROPERTIES);
        return new PropertiesChanged.Query(id, PropertyOperationCodec.Set.QUERY.decode(properties));
    }

    @Override
    public IQResult toResult(String id, JSONObject content) {
        JSONArray properties = content.getJSONArray(PropertiesChanged.Result.PROPERTIES);
        return new PropertiesChanged.Result(id, PropertyOperationCodec.Set.RESULT.decode(properties));
    }
}