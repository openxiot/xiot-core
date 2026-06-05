package cn.geekcity.xiot.xcp.stanza.codec.generic.impl.iq.device.control;

import cn.geekcity.xiot.spec.codec.generic.operation.ActionOperationCodec;
import cn.geekcity.xiot.xcp.stanza.codec.generic.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.device.control.InvokeAction;
import org.json.JSONObject;

/**
 * @author ouyang
 */
public class InvokeActionCodec implements IqCodec {

    @Override
    public JSONObject encode(IQQuery query) {
        InvokeAction.Query q = (InvokeAction.Query) query;
        return new JSONObject().put(InvokeAction.Query.ACTION, ActionOperationCodec.QUERY.encode(q.action()));
    }

    @Override
    public JSONObject encode(IQResult result) {
        InvokeAction.Result r = (InvokeAction.Result) result;
        return new JSONObject().put(InvokeAction.Result.ACTION, ActionOperationCodec.RESULT.encode(r.action()));
    }

    @Override
    public IQQuery toQuery(String id, JSONObject content) {
        JSONObject action = content.optJSONObject(InvokeAction.Query.ACTION);
        return new InvokeAction.Query(id, ActionOperationCodec.QUERY.decode(action));
    }

    @Override
    public IQResult toResult(String id, JSONObject content) {
        JSONObject action = content.optJSONObject(InvokeAction.Result.ACTION);
        return new InvokeAction.Result(id, ActionOperationCodec.RESULT.decode(action));
    }
}