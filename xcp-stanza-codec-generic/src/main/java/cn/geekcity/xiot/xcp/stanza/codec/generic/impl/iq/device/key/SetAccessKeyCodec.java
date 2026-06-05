package cn.geekcity.xiot.xcp.stanza.codec.generic.impl.iq.device.key;

import cn.geekcity.xiot.xcp.stanza.codec.generic.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.device.key.SetAccessKey;

import org.json.JSONObject;

/**
 * @author ouyang
 */
public class SetAccessKeyCodec implements IqCodec {

    @Override
    public JSONObject encode(IQQuery query) {
        SetAccessKey.Query q = (SetAccessKey.Query) query;
        return new JSONObject().put(SetAccessKey.Query.KEY, q.key());
    }

    @Override
    public JSONObject encode(IQResult result) {
        return null;
    }

    @Override
    public IQQuery toQuery(String id, JSONObject content) {
        return new SetAccessKey.Query(id, content.optString("key", ""));
    }

    @Override
    public IQResult toResult(String id, JSONObject content) {
        return new SetAccessKey.Result(id);
    }
}