package cn.geekcity.xiot.xcp.stanza.codec.fastjson.impl.iq.device.manager;

import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.summary.SummaryCodec;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.xcp.stanza.codec.fastjson.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.device.manager.GetSummary;

/**
 * @author ouyang
 */
public class GetSummaryCodec implements IqCodec {

    @Override
    public JSONObject encode(IQQuery query) {
        GetSummary.Query q = (GetSummary.Query) query;
        return new JSONObject().fluentPut(GetSummary.Query.DID, q.did());
    }

    @Override
    public JSONObject encode(IQResult result) {
        GetSummary.Result r = (GetSummary.Result) result;
        return new JSONObject().fluentPut(GetSummary.Result.SUMMARY, SummaryCodec.encode(r.summary()));
    }

    @Override
    public IQQuery toQuery(String id, JSONObject content) {
        return new GetSummary.Query(id, FastJsonUtil.getStringWithDefault(content, GetSummary.Query.DID, ""));
    }

    @Override
    public IQResult toResult(String id, JSONObject content) {
        return new GetSummary.Result(id, SummaryCodec.decode(FastJsonUtil.getJsonWithDefault(content, GetSummary.Result.SUMMARY, null)));
    }
}