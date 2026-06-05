package cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.iq.device.control;

import cn.geekcity.xiot.spec.codec.vertx.operation.PropertyOperationCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.device.control.SetProperties;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.IqCodec;

import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

/**
 * @author ouyang
 */
public class SetPropertiesCodec implements IqCodec {

    @Override
    public JsonObject encode(IQQuery query) {
        SetProperties.Query q = (SetProperties.Query) query;
        return new JsonObject().put(SetProperties.Query.PROPERTIES, PropertyOperationCodec.Set.QUERY.encode(q.properties()));
    }

    @Override
    public JsonObject encode(IQResult result) {
        SetProperties.Result r = (SetProperties.Result) result;
        return new JsonObject().put(SetProperties.Result.PROPERTIES, PropertyOperationCodec.Set.RESULT.encode(r.properties()));
    }

    @Override
    public IQQuery toQuery(String id, JsonObject content) {
        JsonArray properties = content.getJsonArray(SetProperties.Query.PROPERTIES, null);
        return new SetProperties.Query(id, PropertyOperationCodec.Set.QUERY.decode(properties));
    }

    @Override
    public IQResult toResult(String id, JsonObject content) {
        JsonArray properties = content.getJsonArray(SetProperties.Result.PROPERTIES, null);
        return new SetProperties.Result(id, PropertyOperationCodec.Set.RESULT.decode(properties));
    }
}