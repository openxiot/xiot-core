package cn.geekcity.xiot.xcp.stanza.codec.fastjson.impl.iq.device.control;

import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.operation.ActionOperationCodec;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.xcp.stanza.codec.fastjson.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.device.control.InvokeAction;

/**
 * @author ouyang
 */
public class InvokeActionCodec implements IqCodec {

    @Override
    public JSONObject encode(IQQuery query) {
        InvokeAction.Query q = (InvokeAction.Query) query;
        return new JSONObject().fluentPut(InvokeAction.Query.ACTION, ActionOperationCodec.QUERY.encode(q.action()));
    }

    @Override
    public JSONObject encode(IQResult result) {
        InvokeAction.Result r = (InvokeAction.Result) result;
        return new JSONObject().fluentPut(InvokeAction.Result.ACTION, ActionOperationCodec.RESULT.encode(r.action()));
    }

    @Override
    public IQQuery toQuery(String id, JSONObject content) {
        JSONObject action = FastJsonUtil.getJsonWithDefault(content, InvokeAction.Query.ACTION, null);
        return new InvokeAction.Query(id, ActionOperationCodec.QUERY.decode(action));
    }

    @Override
    public IQResult toResult(String id, JSONObject content) {
        JSONObject action = FastJsonUtil.getJsonWithDefault(content, InvokeAction.Result.ACTION, null);
        return new InvokeAction.Result(id, ActionOperationCodec.RESULT.decode(action));
    }
}