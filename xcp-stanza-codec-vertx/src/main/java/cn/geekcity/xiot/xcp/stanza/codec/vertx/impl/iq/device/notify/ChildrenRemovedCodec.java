package cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.iq.device.notify;

import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.device.notify.ChildrenRemoved;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.List;

/**
 * @author ouyang
 */
public class ChildrenRemovedCodec implements IqCodec {

    @Override
    public JsonObject encode(IQQuery query) {
        ChildrenRemoved.Query q = (ChildrenRemoved.Query) query;
        return new JsonObject().put(ChildrenRemoved.Query.CHILDREN, q.children());
    }

    @Override
    public JsonObject encode(IQResult result) {
        return null;
    }

    @Override
    public IQQuery toQuery(String id, JsonObject content) {
        JsonArray children = content.getJsonArray(ChildrenRemoved.Query.CHILDREN, null);
        List<String> list = new ArrayList<>();
        for (Object child : children) {
            if (child instanceof String) {
                list.add((String )child);
            }
        }
        return new ChildrenRemoved.Query(id, list);
    }

    @Override
    public IQResult toResult(String id, JsonObject content) {
        return new ChildrenRemoved.Result(id);
    }
}