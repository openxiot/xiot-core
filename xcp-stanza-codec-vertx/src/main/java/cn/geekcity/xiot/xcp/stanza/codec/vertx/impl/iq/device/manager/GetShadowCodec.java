package cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.iq.device.manager;

import cn.geekcity.xiot.spec.codec.vertx.shadow.DeviceShadowCodec;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.device.manager.GetShadow;
import io.vertx.core.json.JsonObject;

public class GetShadowCodec implements IqCodec {

    @Override
    public JsonObject encode(IQQuery query) {
        GetShadow.Query q = (GetShadow.Query) query;
        return new JsonObject().put(GetShadow.Query.DID, q.did());
    }

    @Override
    public JsonObject encode(IQResult result) {
        GetShadow.Result r = (GetShadow.Result) result;
        return new JsonObject().put(GetShadow.Result.DEVICE, DeviceShadowCodec.encode(r.device()));
    }

    @Override
    public IQQuery toQuery(String id, JsonObject content) {
        String did = content.getString(GetShadow.Query.DID, "");
        return new GetShadow.Query(id, did);
    }

    @Override
    public IQResult toResult(String id, JsonObject content) {
        JsonObject array = content.getJsonObject(GetShadow.Result.DEVICE);
        return new GetShadow.Result(id, DeviceShadowCodec.decode(array));
    }
}