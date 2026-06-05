package cn.geekcity.xiot.xcp.stanza.codec.fastjson.impl.iq.basic;

import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.xcp.stanza.codec.fastjson.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.basic.Ping;

/**
 * @author ouyang
 */
public class PingCodec implements IqCodec {

    @Override
    public JSONObject encode(IQQuery query) {
        return null;
    }

    @Override
    public JSONObject encode(IQResult result) {
        return null;
    }

    @Override
    public IQQuery toQuery(String id, JSONObject content) {
        return new Ping.Query(id);
    }

    @Override
    public IQResult toResult(String id, JSONObject content) {
        return new Ping.Result(id);
    }
}