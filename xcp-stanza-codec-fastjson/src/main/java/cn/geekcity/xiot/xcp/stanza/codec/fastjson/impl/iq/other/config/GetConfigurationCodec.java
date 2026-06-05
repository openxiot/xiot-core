package cn.geekcity.xiot.xcp.stanza.codec.fastjson.impl.iq.other.config;

import cn.geekcity.xiot.xcp.stanza.codec.fastjson.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.other.config.GetConfiguration;
import com.alibaba.fastjson.JSONObject;

public class GetConfigurationCodec implements IqCodec {

    @Override
    public JSONObject encode(IQQuery query) {
        return null;
    }

    @Override
    public JSONObject encode(IQResult result) {
        GetConfiguration.Result r = (GetConfiguration.Result) result;
        return new JSONObject().fluentPut(GetConfiguration.Result.CONFIG, r.config());
    }

    @Override
    public IQQuery toQuery(String id, JSONObject content) {
        return new GetConfiguration.Query(id);
    }

    @Override
    public IQResult toResult(String id, JSONObject content) {
        return new GetConfiguration.Result(id, content.getString(GetConfiguration.Result.CONFIG));
    }
}