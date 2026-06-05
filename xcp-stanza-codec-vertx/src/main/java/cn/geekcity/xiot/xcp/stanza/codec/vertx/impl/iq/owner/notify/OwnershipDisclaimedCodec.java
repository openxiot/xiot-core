package cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.iq.owner.notify;

import cn.geekcity.xiot.spec.codec.vertx.ownership.DeviceOwnerCodec;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.owner.notify.OwnershipDisclaimed;
import io.vertx.core.json.JsonObject;

public class OwnershipDisclaimedCodec implements IqCodec {

    @Override
    public JsonObject encode(IQQuery query) {
        OwnershipDisclaimed.Query q = (OwnershipDisclaimed.Query) query;
        return new JsonObject()
                .put(OwnershipDisclaimed.Query.OWNER, DeviceOwnerCodec.encode(q.owner()));
    }

    @Override
    public JsonObject encode(IQResult result) {
        return null;
    }

    @Override
    public IQQuery toQuery(String id, JsonObject content) {
        JsonObject owner = content.getJsonObject(OwnershipDisclaimed.Query.OWNER, null);
        return new OwnershipDisclaimed.Query(id, DeviceOwnerCodec.decode(owner));
    }

    @Override
    public IQResult toResult(String id, JsonObject content) {
        return new OwnershipDisclaimed.Result(id);
    }
}