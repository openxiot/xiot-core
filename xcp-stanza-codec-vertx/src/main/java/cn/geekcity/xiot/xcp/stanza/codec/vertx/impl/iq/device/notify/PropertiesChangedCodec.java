package cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.iq.device.notify;

import cn.geekcity.xiot.spec.codec.vertx.operation.PropertyOperationCodec;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.device.notify.PropertiesChanged;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

/**
 * @author ouyang
 */
public class PropertiesChangedCodec implements IqCodec {

    @Override
    public JsonObject encode(IQQuery query) {
        System.out.println("PropertiesChangedCodec.encode: " + query.getClass().getSimpleName());
        PropertiesChanged.Query q = (PropertiesChanged.Query) query;
        return new JsonObject().put(PropertiesChanged.Query.PROPERTIES, PropertyOperationCodec.Notify.QUERY.encode(q.properties()));
    }

    @Override
    public JsonObject encode(IQResult result) {
        System.out.println("PropertiesChangedCodec.encode: " + result.getClass().getSimpleName());
        PropertiesChanged.Result r = (PropertiesChanged.Result) result;
        return new JsonObject().put(PropertiesChanged.Result.PROPERTIES, PropertyOperationCodec.Notify.RESULT.encode(r.properties()));
    }

    @Override
    public IQQuery toQuery(String id, JsonObject content) {
        System.out.println("PropertiesChangedCodec.toQuery: " + content);
        JsonArray properties = content.getJsonArray(PropertiesChanged.Query.PROPERTIES, null);
        return new PropertiesChanged.Query(id, PropertyOperationCodec.Notify.QUERY.decode(properties));
    }

    @Override
    public IQResult toResult(String id, JsonObject content) {
        System.out.println("PropertiesChangedCodec.toResult: " + content);
        JsonArray properties = content.getJsonArray(PropertiesChanged.Result.PROPERTIES, null);
        return new PropertiesChanged.Result(id, PropertyOperationCodec.Notify.RESULT.decode(properties));
    }
}