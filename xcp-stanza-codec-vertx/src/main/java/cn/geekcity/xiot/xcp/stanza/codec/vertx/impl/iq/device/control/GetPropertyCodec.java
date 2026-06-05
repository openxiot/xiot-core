package cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.iq.device.control;

import cn.geekcity.xiot.spec.codec.vertx.operation.PropertyOperationCodec;
import cn.geekcity.xiot.spec.operation.PropertyOperation;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.device.control.GetProperty;
import io.vertx.core.json.JsonObject;

/**
 * @author ouyang`
 */
public class GetPropertyCodec implements IqCodec {

    @Override
    public JsonObject encode(IQQuery query) {
        GetProperty.Query q = (GetProperty.Query) query;
        return new JsonObject().put(GetProperty.Query.PID, PropertyOperationCodec.Get.QUERY.encode(q.property()));
    }

    @Override
    public JsonObject encode(IQResult result) {
        GetProperty.Result r = (GetProperty.Result) result;
        return new JsonObject().put(GetProperty.Result.PROPERTY, PropertyOperationCodec.Get.RESULT.encode(r.property()));
    }

    @Override
    public IQQuery toQuery(String id, JsonObject content) {
        String pid = content.getString(GetProperty.Query.PID);
        return new GetProperty.Query(id, new PropertyOperation(pid));
    }

    @Override
    public IQResult toResult(String id, JsonObject content) {
        JsonObject property = content.getJsonObject(GetProperty.Result.PROPERTY);
        return new GetProperty.Result(id, PropertyOperationCodec.Get.RESULT.decode(property));
    }
}