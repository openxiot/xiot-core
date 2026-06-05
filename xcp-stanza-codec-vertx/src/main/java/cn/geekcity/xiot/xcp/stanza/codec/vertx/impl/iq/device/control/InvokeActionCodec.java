package cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.iq.device.control;

import cn.geekcity.xiot.spec.codec.vertx.operation.ActionOperationCodec;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.device.control.InvokeAction;
import io.vertx.core.json.JsonObject;

/**
 * @author ouyang
 */
public class InvokeActionCodec implements IqCodec {

    @Override
    public JsonObject encode(IQQuery query) {
        InvokeAction.Query q = (InvokeAction.Query) query;
        return new JsonObject().put(InvokeAction.Query.ACTION, ActionOperationCodec.QUERY.encode(q.action()));
    }

    @Override
    public JsonObject encode(IQResult result) {
        InvokeAction.Result r = (InvokeAction.Result) result;
        return new JsonObject().put(InvokeAction.Result.ACTION, ActionOperationCodec.RESULT.encode(r.action()));
    }

    @Override
    public IQQuery toQuery(String id, JsonObject content) {
        JsonObject action = content.getJsonObject(InvokeAction.Query.ACTION, null);
        return new InvokeAction.Query(id, ActionOperationCodec.QUERY.decode(action));
    }

    @Override
    public IQResult toResult(String id, JsonObject content) {
        JsonObject action = content.getJsonObject(InvokeAction.Result.ACTION, null);
        return new InvokeAction.Result(id, ActionOperationCodec.RESULT.decode(action));
    }
}