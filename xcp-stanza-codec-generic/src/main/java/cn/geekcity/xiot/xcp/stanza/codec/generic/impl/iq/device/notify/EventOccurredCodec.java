package cn.geekcity.xiot.xcp.stanza.codec.generic.impl.iq.device.notify;

import cn.geekcity.xiot.spec.codec.generic.operation.EventOperationCodec;
import cn.geekcity.xiot.xcp.stanza.codec.generic.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.device.notify.EventOccurred;
import org.json.JSONObject;

/**
 * @author ouyang
 */
public class EventOccurredCodec implements IqCodec {

    @Override
    public JSONObject encode(IQQuery query) {
        EventOccurred.Query q = (EventOccurred.Query) query;
        return EventOperationCodec.QUERY.encode(q.event());
    }

    @Override
    public JSONObject encode(IQResult result) {
        return null;
    }

    @Override
    public IQQuery toQuery(String id, JSONObject content) {
        return new EventOccurred.Query(id, EventOperationCodec.QUERY.decode(content));
    }

    @Override
    public IQResult toResult(String id, JSONObject content) {
        return new EventOccurred.Result(id);
    }
}