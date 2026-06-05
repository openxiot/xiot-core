package cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.iq.owner.manager;

import cn.geekcity.xiot.spec.codec.vertx.ownership.DeviceOwnerCodec;
import cn.geekcity.xiot.spec.ownership.DeviceOwner;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.owner.manager.AddOwner;
import io.vertx.core.json.JsonObject;

public class AddOwnerCodec implements IqCodec {

    @Override
    public JsonObject encode(IQQuery query) {
        AddOwner.Query q = (AddOwner.Query) query;
        return new JsonObject()
                .put(AddOwner.Query.OWNER, DeviceOwnerCodec.encode(q.owner()));
    }

    @Override
    public JsonObject encode(IQResult result) {
        return null;
    }

    @Override
    public IQQuery toQuery(String id, JsonObject content) {
        DeviceOwner owner = DeviceOwnerCodec.decode(content.getJsonObject(AddOwner.Query.OWNER));
        return new AddOwner.Query(id, owner);
    }

    @Override
    public IQResult toResult(String id, JsonObject content) {
        return new AddOwner.Result(id);
    }
}