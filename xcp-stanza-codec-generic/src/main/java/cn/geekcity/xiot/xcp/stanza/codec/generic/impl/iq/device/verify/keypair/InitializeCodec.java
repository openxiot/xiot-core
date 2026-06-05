package cn.geekcity.xiot.xcp.stanza.codec.generic.impl.iq.device.verify.keypair;

import cn.geekcity.xiot.xcp.stanza.codec.generic.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.device.verify.keypair.Initialize;
import org.json.JSONObject;

public class InitializeCodec implements IqCodec {

    @Override
    public JSONObject encode(IQQuery query) {
        Initialize.Query q = (Initialize.Query) query;
        return new JSONObject()
                .put(Initialize.Query.VERSION, q.version())
                .put(Initialize.Query.AUTHENTICATION, q.authentication());
    }

    @Override
    public JSONObject encode(IQResult result) {
        return null;
    }

    @Override
    public IQQuery toQuery(String id, JSONObject content) {
        if (content == null) {
            throw new IllegalArgumentException("content is null");
        }

        String version = content.optString(Initialize.Query.VERSION, null);
        String auth = content.optString(Initialize.Query.AUTHENTICATION, null);
        return new Initialize.Query(id, version, auth);
    }

    @Override
    public IQResult toResult(String id, JSONObject content) {
        return new Initialize.Result(id);
    }
}