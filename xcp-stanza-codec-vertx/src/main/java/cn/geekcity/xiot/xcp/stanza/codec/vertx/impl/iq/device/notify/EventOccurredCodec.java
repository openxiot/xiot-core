package cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.iq.device.notify;

import cn.geekcity.xiot.spec.codec.vertx.operation.EventOperationCodec;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.device.notify.EventOccurred;
import io.vertx.core.json.JsonObject;

/**
 * @author ouyang
 */
public class EventOccurredCodec implements IqCodec {

    @Override
    public JsonObject encode(IQQuery query) {
        EventOccurred.Query q = (EventOccurred.Query) query;
        return EventOperationCodec.QUERY.encode(q.event());
    }

    @Override
    public JsonObject encode(IQResult result) {
        return null;
    }

    @Override
    public IQQuery toQuery(String id, JsonObject content) {
        return new EventOccurred.Query(id, EventOperationCodec.QUERY.decode(content));
    }

    @Override
    public IQResult toResult(String id, JsonObject content) {
        return new EventOccurred.Result(id);
    }
}