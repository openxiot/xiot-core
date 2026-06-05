package cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.iq.device.control;

import cn.geekcity.xiot.spec.codec.vertx.operation.PropertyOperationCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.device.control.GetProperties;

import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

/**
 * @author ouyang
 */
public class GetPropertiesCodec implements IqCodec {

    @Override
    public JsonObject encode(IQQuery query) {
        GetProperties.Query q = (GetProperties.Query) query;
        return new JsonObject().put(GetProperties.Query.PROPERTIES, PropertyOperationCodec.Get.QUERY.encode(q.properties()));
    }

    @Override
    public JsonObject encode(IQResult result) {
        GetProperties.Result r = (GetProperties.Result) result;
        return new JsonObject().put(GetProperties.Result.PROPERTIES, PropertyOperationCodec.Get.RESULT.encode(r.properties()));
    }

    @Override
    public IQQuery toQuery(String id, JsonObject content) {
        JsonArray properties = content.getJsonArray(GetProperties.Query.PROPERTIES, null);
        return new GetProperties.Query(id, PropertyOperationCodec.Get.QUERY.decode(properties));
    }

    @Override
    public IQResult toResult(String id, JsonObject content) {
        JsonArray properties = content.getJsonArray(GetProperties.Result.PROPERTIES, null);
        return new GetProperties.Result(id, PropertyOperationCodec.Get.RESULT.decode(properties));
    }
}