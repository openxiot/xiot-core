package cn.geekcity.xiot.xcp.stanza.codec.fastjson.impl.iq.device.key;

import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.xcp.stanza.codec.fastjson.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.device.key.SetAccessKey;

public class SetAccessKeyCodec implements IqCodec {

    @Override
    public JSONObject encode(IQQuery query) {
        SetAccessKey.Query q = (SetAccessKey.Query) query;
        return new JSONObject().fluentPut(SetAccessKey.Query.KEY, q.key());
    }

    @Override
    public JSONObject encode(IQResult result) {
        return null;
    }

    @Override
    public IQQuery toQuery(String id, JSONObject content) {
        return new SetAccessKey.Query(id, FastJsonUtil.getStringWithDefault(content, "key", ""));
    }

    @Override
    public IQResult toResult(String id, JSONObject content) {
        return new SetAccessKey.Result(id);
    }
}