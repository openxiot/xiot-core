package cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.iq.device.manager;

import cn.geekcity.xiot.spec.codec.vertx.device.DeviceCodec;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.device.manager.GetChildren;

import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

/**
 * @author ouyang
 */
public class GetChildrenCodec implements IqCodec {

    @Override
    public JsonObject encode(IQQuery query) {
        GetChildren.Query q = (GetChildren.Query) query;
        return new JsonObject().put(GetChildren.Query.DID, q.did());
    }

    @Override
    public JsonObject encode(IQResult result) {
        GetChildren.Result r = (GetChildren.Result) result;
        return new JsonObject().put(GetChildren.Result.CHILDREN, DeviceCodec.encode(r.children()));
    }

    @Override
    public IQQuery toQuery(String id, JsonObject content) {
        String did = content.getString(GetChildren.Query.DID, "");
        return new GetChildren.Query(id, did);
    }

    @Override
    public IQResult toResult(String id, JsonObject content) {
        JsonArray array = content.getJsonArray(GetChildren.Result.CHILDREN, null);
        return new GetChildren.Result(id, DeviceCodec.decode(array));
    }
}