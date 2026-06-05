package cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.iq.device.verify.keypair;

import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.device.verify.keypair.VerifyStart;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.IqCodec;

import io.vertx.core.json.JsonObject;

public class VerifyStartCodec implements IqCodec {

    @Override
    public JsonObject encode(IQQuery query) {
        VerifyStart.Query q = (VerifyStart.Query) query;
        return new JsonObject().put(VerifyStart.Query.PUBLIC_KEY, q.publicKey());
    }

    @Override
    public JsonObject encode(IQResult result) {
        VerifyStart.Result r = (VerifyStart.Result) result;
        return new JsonObject()
                .put(VerifyStart.Result.PUBLIC_KEY, r.publicKey())
                .put(VerifyStart.Result.SIGNATURE, r.signature());
    }

    @Override
    public IQQuery toQuery(String id, JsonObject content) {
        return new VerifyStart.Query(id, content.getString(VerifyStart.Query.PUBLIC_KEY, null));
    }

    @Override
    public IQResult toResult(String id, JsonObject content) {
        return new VerifyStart.Result(id,
                content.getString(VerifyStart.Result.PUBLIC_KEY, null),
                content.getString(VerifyStart.Result.SIGNATURE, null));
    }
}