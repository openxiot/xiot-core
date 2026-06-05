package cn.geekcity.xiot.xcp.stanza.codec.generic.impl.iq.device.control;

import cn.geekcity.xiot.spec.codec.generic.operation.ActionOperationCodec;
import cn.geekcity.xiot.xcp.stanza.codec.generic.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.device.control.InvokeActions;

import org.json.JSONArray;
import org.json.JSONObject;

/**
 * @author ouyang
 */
public class InvokeActionsCodec implements IqCodec {

    @Override
    public JSONObject encode(IQQuery query) {
        InvokeActions.Query q = (InvokeActions.Query) query;
        return new JSONObject().put(InvokeActions.Query.ACTIONS, ActionOperationCodec.QUERY.encode(q.actions()));
    }

    @Override
    public JSONObject encode(IQResult result) {
        InvokeActions.Result r = (InvokeActions.Result) result;
        return new JSONObject().put(InvokeActions.Result.ACTIONS, ActionOperationCodec.RESULT.encode(r.actions()));
    }

    @Override
    public IQQuery toQuery(String id, JSONObject content) {
        JSONArray actions = content.optJSONArray(InvokeActions.Query.ACTIONS);
        return new InvokeActions.Query(id, ActionOperationCodec.QUERY.decode(actions));
    }

    @Override
    public IQResult toResult(String id, JSONObject content) {
        JSONArray actions = content.optJSONArray(InvokeActions.Result.ACTIONS);
        return new InvokeActions.Result(id, ActionOperationCodec.RESULT.decode(actions));
    }
}