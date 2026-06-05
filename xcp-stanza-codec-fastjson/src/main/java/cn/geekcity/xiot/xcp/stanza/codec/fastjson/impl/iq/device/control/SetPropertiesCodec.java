package cn.geekcity.xiot.xcp.stanza.codec.fastjson.impl.iq.device.control;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.operation.PropertyOperationCodec;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.xcp.stanza.codec.fastjson.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.device.control.SetProperties;

/**
 * @author ouyang
 */
public class SetPropertiesCodec implements IqCodec {

    @Override
    public JSONObject encode(IQQuery query) {
        SetProperties.Query q = (SetProperties.Query) query;
        return new JSONObject().fluentPut(SetProperties.Query.PROPERTIES, PropertyOperationCodec.Set.QUERY.encode(q.properties()));
    }

    @Override
    public JSONObject encode(IQResult result) {
        SetProperties.Result r = (SetProperties.Result) result;
        return new JSONObject().fluentPut(SetProperties.Result.PROPERTIES, PropertyOperationCodec.Set.RESULT.encode(r.properties()));
    }

    @Override
    public IQQuery toQuery(String id, JSONObject content) {
        JSONArray properties = FastJsonUtil.getArrayWithDefault(content, SetProperties.Query.PROPERTIES, null);
        return new SetProperties.Query(id, PropertyOperationCodec.Set.QUERY.decode(properties));
    }

    @Override
    public IQResult toResult(String id, JSONObject content) {
        JSONArray properties = FastJsonUtil.getArrayWithDefault(content, SetProperties.Result.PROPERTIES, null);
        return new SetProperties.Result(id, PropertyOperationCodec.Set.RESULT.decode(properties));
    }
}