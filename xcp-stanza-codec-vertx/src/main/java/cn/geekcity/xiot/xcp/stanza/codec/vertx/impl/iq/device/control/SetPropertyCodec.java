package cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.iq.device.control;

import cn.geekcity.xiot.spec.codec.vertx.operation.PropertyOperationCodec;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.device.control.SetProperty;
import io.vertx.core.json.JsonObject;

/**
 * @author ouyang
 */
public class SetPropertyCodec implements IqCodec {

    @Override
    public JsonObject encode(IQQuery query) {
        SetProperty.Query q = (SetProperty.Query) query;
        return new JsonObject().put(SetProperty.Query.PROPERTY, PropertyOperationCodec.Set.QUERY.encode(q.property()));
    }

    @Override
    public JsonObject encode(IQResult result) {
        SetProperty.Result r = (SetProperty.Result) result;
        return new JsonObject().put(SetProperty.Result.PROPERTY, PropertyOperationCodec.Set.RESULT.encode(r.property()));
    }

    @Override
    public IQQuery toQuery(String id, JsonObject content) {
        JsonObject property = content.getJsonObject(SetProperty.Query.PROPERTY, null);
        return new SetProperty.Query(id, PropertyOperationCodec.Set.QUERY.decode(property));
    }

    @Override
    public IQResult toResult(String id, JsonObject content) {
        JsonObject property = content.getJsonObject(SetProperty.Result.PROPERTY, null);
        return new SetProperty.Result(id, PropertyOperationCodec.Set.RESULT.decode(property));
    }
}