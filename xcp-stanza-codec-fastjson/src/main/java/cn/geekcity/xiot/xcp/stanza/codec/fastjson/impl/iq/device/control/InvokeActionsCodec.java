package cn.geekcity.xiot.xcp.stanza.codec.fastjson.impl.iq.device.control;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.operation.ActionOperationCodec;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.xcp.stanza.codec.fastjson.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.device.control.InvokeActions;

/**
 * @author ouyang
 */
public class InvokeActionsCodec implements IqCodec {

    @Override
    public JSONObject encode(IQQuery query) {
        InvokeActions.Query q = (InvokeActions.Query) query;
        return new JSONObject().fluentPut(InvokeActions.Query.ACTIONS, ActionOperationCodec.QUERY.encode(q.actions()));
    }

    @Override
    public JSONObject encode(IQResult result) {
        InvokeActions.Result r = (InvokeActions.Result) result;
        return new JSONObject().fluentPut(InvokeActions.Result.ACTIONS, ActionOperationCodec.RESULT.encode(r.actions()));
    }

    @Override
    public IQQuery toQuery(String id, JSONObject content) {
        JSONArray actions = FastJsonUtil.getArrayWithDefault(content, InvokeActions.Result.ACTIONS, null);
        return new InvokeActions.Query(id, ActionOperationCodec.QUERY.decode(actions));
    }

    @Override
    public IQResult toResult(String id, JSONObject content) {
        JSONArray actions = FastJsonUtil.getArrayWithDefault(content, InvokeActions.Result.ACTIONS, null);
        return new InvokeActions.Result(id, ActionOperationCodec.RESULT.decode(actions));
    }
}