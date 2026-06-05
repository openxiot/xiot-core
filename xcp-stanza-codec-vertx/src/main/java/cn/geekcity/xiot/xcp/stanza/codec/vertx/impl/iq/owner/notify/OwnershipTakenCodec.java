package cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.iq.owner.notify;

import cn.geekcity.xiot.spec.codec.vertx.ownership.DeviceOwnerCodec;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.owner.notify.OwnershipTaken;
import io.vertx.core.json.JsonObject;

public class OwnershipTakenCodec implements IqCodec {

    @Override
    public JsonObject encode(IQQuery query) {
        OwnershipTaken.Query q = (OwnershipTaken.Query) query;
        return new JsonObject()
                .put(OwnershipTaken.Query.OWNER, DeviceOwnerCodec.encode(q.owner()));
    }

    @Override
    public JsonObject encode(IQResult result) {
        return null;
    }

    @Override
    public IQQuery toQuery(String id, JsonObject content) {
        JsonObject owner = content.getJsonObject(OwnershipTaken.Query.OWNER, null);
        return new OwnershipTaken.Query(id, DeviceOwnerCodec.decode(owner));
    }

    @Override
    public IQResult toResult(String id, JsonObject content) {
        return new OwnershipTaken.Result(id);
    }
}