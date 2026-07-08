package cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.iq.device.notify;

import cn.geekcity.xiot.spec.codec.vertx.device.DeviceCodec;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.device.notify.ChildrenAdded;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

/**
 * @author ouyang
 */
public class ChildrenAddedCodec implements IqCodec {

    @Override
    public JsonObject encode(IQQuery query) {
        ChildrenAdded.Query q = (ChildrenAdded.Query) query;
        return new JsonObject().put(ChildrenAdded.Query.CHILDREN, DeviceCodec.encode(q.children()));
    }

    @Override
    public JsonObject encode(IQResult result) {
        return null;
    }

    @Override
    public IQQuery toQuery(String id, JsonObject content) {
        JsonArray children = content.getJsonArray(ChildrenAdded.Query.CHILDREN, null);
        return new ChildrenAdded.Query(id, DeviceCodec.decode(children));
    }

    @Override
    public IQResult toResult(String id, JsonObject content) {
        return new ChildrenAdded.Result(id);
    }
}