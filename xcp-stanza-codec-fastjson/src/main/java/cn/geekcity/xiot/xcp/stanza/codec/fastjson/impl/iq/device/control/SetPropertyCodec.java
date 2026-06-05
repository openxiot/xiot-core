package cn.geekcity.xiot.xcp.stanza.codec.fastjson.impl.iq.device.control;

import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.operation.PropertyOperationCodec;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.xcp.stanza.codec.fastjson.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.device.control.SetProperty;

/**
 * @author ouyang
 */
public class SetPropertyCodec implements IqCodec {

    @Override
    public JSONObject encode(IQQuery query) {
        SetProperty.Query q = (SetProperty.Query) query;
        return new JSONObject().fluentPut(SetProperty.Query.PROPERTY, PropertyOperationCodec.Set.QUERY.encode(q.property()));
    }

    @Override
    public JSONObject encode(IQResult result) {
        SetProperty.Result r = (SetProperty.Result) result;
        return new JSONObject().fluentPut(SetProperty.Result.PROPERTY, PropertyOperationCodec.Set.RESULT.encode(r.property()));
    }

    @Override
    public IQQuery toQuery(String id, JSONObject content) {
        JSONObject property = FastJsonUtil.getJsonWithDefault(content, SetProperty.Query.PROPERTY, null);
        return new SetProperty.Query(id, PropertyOperationCodec.Set.QUERY.decode(property));
    }

    @Override
    public IQResult toResult(String id, JSONObject content) {
        JSONObject property = FastJsonUtil.getJsonWithDefault(content, SetProperty.Result.PROPERTY, null);
        return new SetProperty.Result(id, PropertyOperationCodec.Set.RESULT.decode(property));
    }
}