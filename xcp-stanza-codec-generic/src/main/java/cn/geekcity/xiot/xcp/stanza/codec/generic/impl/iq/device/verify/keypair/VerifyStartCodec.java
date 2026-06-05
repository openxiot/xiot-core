package cn.geekcity.xiot.xcp.stanza.codec.generic.impl.iq.device.verify.keypair;

import cn.geekcity.xiot.xcp.stanza.codec.generic.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.device.verify.keypair.VerifyStart;
import org.json.JSONObject;

/**
 * @author ouyang
 */
public class VerifyStartCodec implements IqCodec {

    @Override
    public JSONObject encode(IQQuery query) {
        VerifyStart.Query q = (VerifyStart.Query) query;
        return new JSONObject().put(VerifyStart.Query.PUBLIC_KEY, q.publicKey());
    }

    @Override
    public JSONObject encode(IQResult result) {
        VerifyStart.Result r = (VerifyStart.Result) result;
        return new JSONObject()
                .put(VerifyStart.Result.PUBLIC_KEY, r.publicKey())
                .put(VerifyStart.Result.SIGNATURE, r.signature());
    }

    @Override
    public IQQuery toQuery(String id, JSONObject content) {
        return new VerifyStart.Query(id, content.optString(VerifyStart.Query.PUBLIC_KEY, null));
    }

    @Override
    public IQResult toResult(String id, JSONObject content) {
        return new VerifyStart.Result(id,
                content.optString(VerifyStart.Result.PUBLIC_KEY, null),
                content.optString(VerifyStart.Result.SIGNATURE, null));
    }
}