package cn.geekcity.xiot.xcp.stanza.codec.fastjson.impl.iq.device.control;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.operation.PropertyOperationCodec;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.xcp.stanza.codec.fastjson.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.device.control.GetProperties;

/**
 * @author ouyang
 */
public class GetPropertiesCodec implements IqCodec {

    @Override
    public JSONObject encode(IQQuery query) {
        GetProperties.Query q = (GetProperties.Query) query;
        return new JSONObject().fluentPut(GetProperties.Query.PROPERTIES, PropertyOperationCodec.Get.QUERY.encode(q.properties()));
    }

    @Override
    public JSONObject encode(IQResult result) {
        GetProperties.Result r = (GetProperties.Result) result;
        return new JSONObject().fluentPut(GetProperties.Result.PROPERTIES, PropertyOperationCodec.Get.RESULT.encode(r.properties()));
    }

    @Override
    public IQQuery toQuery(String id, JSONObject content) {
        JSONArray properties = FastJsonUtil.getArrayWithDefault(content, GetProperties.Query.PROPERTIES, null);
        return new GetProperties.Query(id, PropertyOperationCodec.Get.QUERY.decode(properties));
    }

    @Override
    public IQResult toResult(String id, JSONObject content) {
        JSONArray properties = FastJsonUtil.getArrayWithDefault(content, GetProperties.Result.PROPERTIES, null);
        return new GetProperties.Result(id, PropertyOperationCodec.Get.RESULT.decode(properties));
    }
}