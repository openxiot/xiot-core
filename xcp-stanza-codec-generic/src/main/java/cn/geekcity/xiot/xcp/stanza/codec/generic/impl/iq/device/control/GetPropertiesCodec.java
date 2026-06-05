package cn.geekcity.xiot.xcp.stanza.codec.generic.impl.iq.device.control;

import cn.geekcity.xiot.xcp.stanza.codec.generic.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.device.control.GetProperties;
import cn.geekcity.xiot.spec.codec.generic.operation.PropertyOperationCodec;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * @author ouyang
 */
public class GetPropertiesCodec implements IqCodec {

    @Override
    public JSONObject encode(IQQuery query) {
        GetProperties.Query q = (GetProperties.Query) query;
        return new JSONObject().put(GetProperties.Query.PROPERTIES, PropertyOperationCodec.Get.QUERY.encode(q.properties()));
    }

    @Override
    public JSONObject encode(IQResult result) {
        GetProperties.Result r = (GetProperties.Result) result;
        return new JSONObject().put(GetProperties.Result.PROPERTIES, PropertyOperationCodec.Get.RESULT.encode(r.properties()));
    }

    @Override
    public IQQuery toQuery(String id, JSONObject content) {
        JSONArray properties = content.optJSONArray(GetProperties.Query.PROPERTIES);
        return new GetProperties.Query(id, PropertyOperationCodec.Get.QUERY.decode(properties));
    }

    @Override
    public IQResult toResult(String id, JSONObject content) {
        JSONArray properties = content.optJSONArray(GetProperties.Result.PROPERTIES);
        return new GetProperties.Result(id, PropertyOperationCodec.Get.RESULT.decode(properties));
    }
}