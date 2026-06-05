package cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.iq.device.manager;

import cn.geekcity.xiot.spec.codec.vertx.summary.SummaryCodec;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.device.manager.GetSummary;
import io.vertx.core.json.JsonObject;

/**
 * @author ouyang
 */
public class GetSummaryCodec implements IqCodec {

    @Override
    public JsonObject encode(IQQuery query) {
        GetSummary.Query q = (GetSummary.Query) query;
        return new JsonObject().put(GetSummary.Query.DID, q.did());
    }

    @Override
    public JsonObject encode(IQResult result) {
        GetSummary.Result r = (GetSummary.Result) result;
        return new JsonObject().put(GetSummary.Result.SUMMARY, SummaryCodec.encode(r.summary()));
    }

    @Override
    public IQQuery toQuery(String id, JsonObject content) {
        return new GetSummary.Query(id, content.getString(GetSummary.Query.DID, ""));
    }

    @Override
    public IQResult toResult(String id, JsonObject content) {
        return new GetSummary.Result(id, SummaryCodec.decode(content.getJsonObject(GetSummary.Result.SUMMARY, null)));
    }
}