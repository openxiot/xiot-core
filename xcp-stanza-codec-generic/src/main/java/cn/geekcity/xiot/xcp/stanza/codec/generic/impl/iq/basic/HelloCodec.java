package cn.geekcity.xiot.xcp.stanza.codec.generic.impl.iq.basic;

import cn.geekcity.xiot.xcp.stanza.codec.generic.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.basic.Hello;
import org.json.JSONObject;

public class HelloCodec implements IqCodec {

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
        return new Hello.Query(id);
    }

    @Override
    public IQResult toResult(String id, JSONObject content) {
        return new Hello.Result(id);
    }
}