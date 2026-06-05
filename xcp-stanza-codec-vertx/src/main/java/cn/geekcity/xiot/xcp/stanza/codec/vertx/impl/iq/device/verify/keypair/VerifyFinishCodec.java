package cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.iq.device.verify.keypair;

import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.device.verify.keypair.VerifyFinish;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.IqCodec;

import io.vertx.core.json.JsonObject;

public class VerifyFinishCodec implements IqCodec {

    @Override
    public JsonObject encode(IQQuery query) {
        VerifyFinish.Query q = (VerifyFinish.Query) query;

        return new JsonObject()
                .put(VerifyFinish.Query.DEVICE_ID, q.deviceId())
                .put(VerifyFinish.Query.DEVICE_TYPE, q.deviceType())
                .put(VerifyFinish.Query.SIGNATURE, q.signature())
                .put(VerifyFinish.Query.CODEC, q.codec());
    }

    @Override
    public JsonObject encode(IQResult result) {
        return null;
    }

    @Override
    public IQQuery toQuery(String id, JsonObject content) {
        return new VerifyFinish.Query(id,
                content.getString(VerifyFinish.Query.DEVICE_ID),
                content.getString(VerifyFinish.Query.DEVICE_TYPE),
                content.getString(VerifyFinish.Query.SIGNATURE),
                content.getInteger(VerifyFinish.Query.CODEC, -1));
    }

    @Override
    public IQResult toResult(String id, JsonObject content) {
        return new VerifyFinish.Result(id);
    }
}