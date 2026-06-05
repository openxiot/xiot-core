package cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.iq.device.control;

import cn.geekcity.xiot.spec.codec.vertx.operation.ActionOperationCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.device.control.InvokeActions;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.IqCodec;

import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

/**
 * @author ouyang
 */
public class InvokeActionsCodec implements IqCodec {

    @Override
    public JsonObject encode(IQQuery query) {
        InvokeActions.Query q = (InvokeActions.Query) query;
        return new JsonObject().put(InvokeActions.Query.ACTIONS, ActionOperationCodec.QUERY.encode(q.actions()));
    }

    @Override
    public JsonObject encode(IQResult result) {
        InvokeActions.Result r = (InvokeActions.Result) result;
        return new JsonObject().put(InvokeActions.Result.ACTIONS, ActionOperationCodec.RESULT.encode(r.actions()));
    }

    @Override
    public IQQuery toQuery(String id, JsonObject content) {
        JsonArray actions = content.getJsonArray(InvokeActions.Result.ACTIONS, null);
        return new InvokeActions.Query(id, ActionOperationCodec.QUERY.decode(actions));
    }

    @Override
    public IQResult toResult(String id, JsonObject content) {
        JsonArray actions = content.getJsonArray(InvokeActions.Result.ACTIONS, null);
        return new InvokeActions.Result(id, ActionOperationCodec.RESULT.decode(actions));
    }
}