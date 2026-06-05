package cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.iq.device.manager;

import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.device.manager.RemoveChild;
import io.vertx.core.json.JsonObject;

/**
 * @author ouyang
 */
@Deprecated
public class RemoveChildCodec implements IqCodec {

    @Override
    public JsonObject encode(IQQuery query) {
        RemoveChild.Query q = (RemoveChild.Query) query;
        return new JsonObject()
                .put(RemoveChild.Query.DID, q.did())
                .put(RemoveChild.Query.CHILD, q.childId());
    }

    @Override
    public JsonObject encode(IQResult result) {
        return null;
    }

    @Override
    public IQQuery toQuery(String id, JsonObject content) {
        String did = content.getString(RemoveChild.Query.DID, "");
        String child = content.getString(RemoveChild.Query.CHILD, "");
        return new RemoveChild.Query(id, did, child);
    }

    @Override
    public IQResult toResult(String id, JsonObject content) {
        return new RemoveChild.Result(id);
    }
}