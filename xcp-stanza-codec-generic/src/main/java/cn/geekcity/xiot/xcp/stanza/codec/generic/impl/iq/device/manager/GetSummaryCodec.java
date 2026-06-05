package cn.geekcity.xiot.xcp.stanza.codec.generic.impl.iq.device.manager;

import cn.geekcity.xiot.spec.codec.generic.summary.SummaryCodec;
import cn.geekcity.xiot.xcp.stanza.codec.generic.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.device.manager.GetSummary;
import org.json.JSONObject;

/**
 * @author ouyang
 */
public class GetSummaryCodec implements IqCodec {

    @Override
    public JSONObject encode(IQQuery query) {
        GetSummary.Query q = (GetSummary.Query) query;
        return new JSONObject().put(GetSummary.Query.DID, q.did());
    }

    @Override
    public JSONObject encode(IQResult result) {
        GetSummary.Result r = (GetSummary.Result) result;
        return new JSONObject().put(GetSummary.Result.SUMMARY, SummaryCodec.encode(r.summary()));
    }

    @Override
    public IQQuery toQuery(String id, JSONObject content) {
        return new GetSummary.Query(id, content.optString(GetSummary.Query.DID, ""));
    }

    @Override
    public IQResult toResult(String id, JSONObject content) {
        return new GetSummary.Result(id, SummaryCodec.decode(content.optJSONObject(GetSummary.Result.SUMMARY)));
    }
}