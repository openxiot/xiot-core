package cn.geekcity.xiot.xcp.stanza.codec.generic.impl.iq.device.verify.keypair;

import cn.geekcity.xiot.xcp.stanza.codec.generic.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.device.verify.keypair.VerifyFinish;
import org.json.JSONObject;

public class VerifyFinishCodec implements IqCodec {

    @Override
    public JSONObject encode(IQQuery query) {
        VerifyFinish.Query q = (VerifyFinish.Query) query;
        JSONObject o = new JSONObject()
                .put(VerifyFinish.Query.DEVICE_ID, q.deviceId())
                .put(VerifyFinish.Query.DEVICE_TYPE, q.deviceType())
                .put(VerifyFinish.Query.SIGNATURE, q.signature())
                .put(VerifyFinish.Query.CODEC, q.codec());

        return o;
    }

    @Override
    public JSONObject encode(IQResult result) {
        return null;
    }

    @Override
    public IQQuery toQuery(String id, JSONObject content) {
        return new VerifyFinish.Query(id,
                content.getString(VerifyFinish.Query.DEVICE_ID),
                content.getString(VerifyFinish.Query.DEVICE_TYPE),
                content.getString(VerifyFinish.Query.SIGNATURE),
                content.optInt(VerifyFinish.Query.CODEC, -1));
    }

    @Override
    public IQResult toResult(String id, JSONObject content) {
        return new VerifyFinish.Result(id);
    }
}