package cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.iq.device.verify.keypair;

import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.device.verify.keypair.Initialize;

import io.vertx.core.json.JsonObject;

public class InitializeCodec implements IqCodec {

    @Override
    public JsonObject encode(IQQuery query) {
        Initialize.Query q = (Initialize.Query) query;
        return new JsonObject()
                .put(Initialize.Query.VERSION, q.version())
                .put(Initialize.Query.AUTHENTICATION, q.authentication());
    }

    @Override
    public JsonObject encode(IQResult result) {
        return null;
    }

    @Override
    public IQQuery toQuery(String id, JsonObject content) {
        if (content == null) {
            throw new IllegalArgumentException("content is null");
        }

        String version = content.getString(Initialize.Query.VERSION, null);
        String auth = content.getString(Initialize.Query.AUTHENTICATION, null);

        return new Initialize.Query(id, version, auth);
    }

    @Override
    public IQResult toResult(String id, JsonObject content) {
        return new Initialize.Result(id);
    }
}