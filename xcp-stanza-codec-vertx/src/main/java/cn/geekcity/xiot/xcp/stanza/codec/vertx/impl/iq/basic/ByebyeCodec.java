package cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.iq.basic;

import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.basic.Byebye;

import io.vertx.core.json.JsonObject;

public class ByebyeCodec implements IqCodec {

    @Override
    public JsonObject encode(IQQuery query) {
        return null;
    }

    @Override
    public JsonObject encode(IQResult result) {
        return null;
    }

    @Override
    public IQQuery toQuery(String id, JsonObject content) {
        return new Byebye.Query(id);
    }

    @Override
    public IQResult toResult(String id, JsonObject content) {
        return new Byebye.Result(id);
    }
}