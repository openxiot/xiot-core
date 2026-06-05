package cn.geekcity.xiot.xcp.stanza.codec.generic.impl.iq.device.manager;

import cn.geekcity.xiot.spec.codec.generic.summary.SummaryCodec;
import cn.geekcity.xiot.spec.summary.Summary;
import cn.geekcity.xiot.xcp.stanza.codec.generic.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.device.manager.GetSummaries;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author ouyang
 */
public class GetSummariesCodec implements IqCodec {

    @Override
    public JSONObject encode(IQQuery query) {
        GetSummaries.Query q = (GetSummaries.Query) query;
        return new JSONObject().put(GetSummaries.Query.DEVICES, q.devices());
    }

    @Override
    public JSONObject encode(IQResult result) {
        GetSummaries.Result r = (GetSummaries.Result) result;

        List<JSONObject> list = new ArrayList<>();
        for (Map.Entry<String, Summary> entry : r.summaries().entrySet()) {
            String did = entry.getKey();
            Summary summary = entry.getValue();
            JSONObject o = new JSONObject().put("did", did).put("summary", SummaryCodec.encode(summary));
            list.add(o);
        }

        return new JSONObject().put(GetSummaries.Result.DEVICES, list);
    }

    @Override
    public IQQuery toQuery(String id, JSONObject content) {
        List<String> list = new ArrayList<>();

        JSONArray devices = content.optJSONArray(GetSummaries.Query.DEVICES);
        if (devices != null) {
            for (Object device : devices) {
                if (device instanceof String) {
                    list.add((String)device);
                }
            }
        }

        return new GetSummaries.Query(id, list);
    }

    @Override
    public IQResult toResult(String id, JSONObject content) {
        Map<String, Summary> devices = new HashMap<>();

        JSONArray array = content.optJSONArray(GetSummaries.Result.DEVICES);
        if (array != null) {
            for (Object object : array) {
                if (object instanceof JSONObject) {
                    JSONObject o = (JSONObject) object;
                    String did = o.optString("did");
                    JSONObject s = o.optJSONObject("summary");
                    if (did != null && s != null) {
                        devices.put(did, SummaryCodec.decode(s));
                    }
                }
            }
        }

        return new GetSummaries.Result(id, devices);
    }
}