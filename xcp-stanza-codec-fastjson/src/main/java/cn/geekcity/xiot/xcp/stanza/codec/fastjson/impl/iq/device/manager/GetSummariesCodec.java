package cn.geekcity.xiot.xcp.stanza.codec.fastjson.impl.iq.device.manager;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.summary.SummaryCodec;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.summary.Summary;
import cn.geekcity.xiot.xcp.stanza.codec.fastjson.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.device.manager.GetSummaries;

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
        return new JSONObject().fluentPut(GetSummaries.Query.DEVICES, q.devices());
    }

    @Override
    public JSONObject encode(IQResult result) {
        GetSummaries.Result r = (GetSummaries.Result) result;

        List<JSONObject> list = new ArrayList<>();
        for (Map.Entry<String, Summary> entry : r.summaries().entrySet()) {
            String did = entry.getKey();
            Summary summary = entry.getValue();
            JSONObject o = new JSONObject().fluentPut("did", did).fluentPut("summary", SummaryCodec.encode(summary));
            list.add(o);
        }

        return new JSONObject().fluentPut(GetSummaries.Result.DEVICES, list);
    }

    @Override
    public IQQuery toQuery(String id, JSONObject content) {
        List<String> list = new ArrayList<>();

        JSONArray devices = FastJsonUtil.getArrayWithDefault(content, GetSummaries.Query.DEVICES, null);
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

        JSONArray array = FastJsonUtil.getArrayWithDefault(content, GetSummaries.Result.DEVICES, null);
        if (array != null) {
            for (Object object : array) {
                JSONObject item;
                if (object instanceof JSONObject) {
                    item = (JSONObject) object;
                } else {
                    item = (JSONObject) JSONObject.toJSON(object);
                }
                String did = FastJsonUtil.getStringWithDefault(item, "did", null);
                JSONObject summary = FastJsonUtil.getJsonWithDefault(item, "summary", null);
                if (did != null && summary != null) {
                    devices.put(did, SummaryCodec.decode(summary));
                }
            }
        }

        return new GetSummaries.Result(id, devices);
    }
}