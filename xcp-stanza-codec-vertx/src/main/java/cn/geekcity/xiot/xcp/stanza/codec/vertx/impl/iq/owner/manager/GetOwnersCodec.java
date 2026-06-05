package cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.iq.owner.manager;

import cn.geekcity.xiot.spec.codec.vertx.ownership.DeviceOwnerCodec;
import cn.geekcity.xiot.spec.ownership.DeviceOwner;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.owner.manager.GetOwners;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.List;

public class GetOwnersCodec implements IqCodec {

    @Override
    public JsonObject encode(IQQuery query) {
        return null;
    }

    @Override
    public JsonObject encode(IQResult result) {
        GetOwners.Result r = (GetOwners.Result) result;
        return new JsonObject()
                .put(GetOwners.Result.OWNERS, DeviceOwnerCodec.encode(r.owners()));
    }

    @Override
    public IQQuery toQuery(String id, JsonObject content) {
        return new GetOwners.Query(id);
    }

    @Override
    public IQResult toResult(String id, JsonObject content) {
        JsonArray array = content.getJsonArray(GetOwners.Result.OWNERS);
        List<DeviceOwner> owners = DeviceOwnerCodec.decode(array);
        return new GetOwners.Result(id, owners);
    }
}