package cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.iq.basic;

import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.basic.Ping;
import io.vertx.core.json.JsonObject;

/**
 * @author ouyang
 */
public class PingCodec implements IqCodec {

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
        return new Ping.Query(id);
    }

    @Override
    public IQResult toResult(String id, JsonObject content) {
        return new Ping.Result(id);
    }
}