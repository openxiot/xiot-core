package cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.iq.device.notify;

import cn.geekcity.xiot.spec.codec.vertx.summary.SummaryCodec;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.device.notify.SummaryChanged;
import io.vertx.core.json.JsonObject;

/**
 * @author ouyang
 */
public class SummaryChangedCodec implements IqCodec {

    @Override
    public JsonObject encode(IQQuery query) {
        SummaryChanged.Query q = (SummaryChanged.Query) query;
        return new JsonObject()
                .put(SummaryChanged.Query.DID, q.did())
                .put(SummaryChanged.Query.DID, SummaryCodec.encode(q.summary()));
    }

    @Override
    public JsonObject encode(IQResult result) {
        return null;
    }

    @Override
    public IQQuery toQuery(String id, JsonObject content) {
        String did = content.getString(SummaryChanged.Query.DID, null);
        JsonObject summary = content.getJsonObject(SummaryChanged.Query.SUMMARY, new JsonObject());
        return new SummaryChanged.Query(id, did, SummaryCodec.decode(summary));
    }

    @Override
    public IQResult toResult(String id, JsonObject content) {
        return new SummaryChanged.Result(id);
    }
}