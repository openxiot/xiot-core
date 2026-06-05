package cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.iq.device.manager;

import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.device.manager.Kickoff;
import io.vertx.core.json.JsonObject;

/**
 * @author ouyang
 */
@Deprecated
public class KickoffCodec implements IqCodec {

    @Override
    public JsonObject encode(IQQuery query) {
        Kickoff.Query q = (Kickoff.Query) query;
        return new JsonObject().put(Kickoff.Query.DID, q.did());
    }

    @Override
    public JsonObject encode(IQResult result) {
        return null;
    }

    @Override
    public IQQuery toQuery(String id, JsonObject content) {
        String did = content.getString(Kickoff.Query.DID, null);
        return new Kickoff.Query(id, did);
    }

    @Override
    public IQResult toResult(String id, JsonObject content) {
        return new Kickoff.Result(id);
    }
}