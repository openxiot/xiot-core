package cn.geekcity.xiot.xcp.stanza.codec.fastjson.impl.iq.device.key;

import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.xcp.stanza.codec.fastjson.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.device.key.GetAccessKey;

public class GetAccessKeyCodec implements IqCodec {

    @Override
    public JSONObject encode(IQQuery query) {
        return null;
    }

    @Override
    public JSONObject encode(IQResult result) {
        GetAccessKey.Result r = (GetAccessKey.Result) result;
        return new JSONObject().fluentPut(GetAccessKey.Result.KEY, r.key());
    }

    @Override
    public IQQuery toQuery(String id, JSONObject content) {
        return new GetAccessKey.Query(id);
    }

    @Override
    public IQResult toResult(String id, JSONObject content) {
        return new GetAccessKey.Result(id, FastJsonUtil.getStringWithDefault(content, GetAccessKey.Result.KEY, ""));
    }
}