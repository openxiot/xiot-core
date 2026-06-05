package cn.geekcity.xiot.xcp.stanza.codec.fastjson.impl.iq.device.control;

import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.operation.PropertyOperationCodec;
import cn.geekcity.xiot.spec.operation.PropertyOperation;
import cn.geekcity.xiot.xcp.stanza.codec.fastjson.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.device.control.GetProperty;

/**
 * @author ouyang`
 */
public class GetPropertyCodec implements IqCodec {

    @Override
    public JSONObject encode(IQQuery query) {
        GetProperty.Query q = (GetProperty.Query) query;
        return new JSONObject().fluentPut(GetProperty.Query.PID, PropertyOperationCodec.Get.QUERY.encode(q.property()));
    }

    @Override
    public JSONObject encode(IQResult result) {
        GetProperty.Result r = (GetProperty.Result) result;
        return new JSONObject().fluentPut(GetProperty.Result.PROPERTY, PropertyOperationCodec.Get.RESULT.encode(r.property()));
    }

    @Override
    public IQQuery toQuery(String id, JSONObject content) {
        String pid = content.getString(GetProperty.Query.PID);
        return new GetProperty.Query(id, new PropertyOperation(pid));
    }

    @Override
    public IQResult toResult(String id, JSONObject content) {
        JSONObject property = content.getJSONObject(GetProperty.Result.PROPERTY);
        return new GetProperty.Result(id, PropertyOperationCodec.Get.RESULT.decode(property));
    }
}