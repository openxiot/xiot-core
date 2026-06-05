package cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.iq.device.manager;

import cn.geekcity.xiot.spec.codec.vertx.summary.SummaryCodec;
import cn.geekcity.xiot.spec.summary.Summary;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.device.manager.GetSummaries;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author ouyang
 */
public class GetSummariesCodec implements IqCodec {

    @Override
    public JsonObject encode(IQQuery query) {
        GetSummaries.Query q = (GetSummaries.Query) query;
        return new JsonObject().put(GetSummaries.Query.DEVICES, q.devices());
    }

    @Override
    public JsonObject encode(IQResult result) {
        GetSummaries.Result r = (GetSummaries.Result) result;

        List<JsonObject> list = new ArrayList<>();
        for (Map.Entry<String, Summary> entry : r.summaries().entrySet()) {
            String did = entry.getKey();
            Summary summary = entry.getValue();
            JsonObject o = new JsonObject().put("did", did).put("summary", SummaryCodec.encode(summary));
            list.add(o);
        }

        return new JsonObject().put(GetSummaries.Result.DEVICES, list);
    }

    @Override
    public IQQuery toQuery(String id, JsonObject content) {
        List<String> list = new ArrayList<>();

        JsonArray devices = content.getJsonArray(GetSummaries.Query.DEVICES, null);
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
    public IQResult toResult(String id, JsonObject content) {
        Map<String, Summary> devices = new HashMap<>();

        JsonArray array = content.getJsonArray(GetSummaries.Result.DEVICES, null);
        if (array != null) {
            for (Object object : array) {
                if (object instanceof JsonObject) {
                    JsonObject o = (JsonObject) object;
                    String did = o.getString("did", null);
                    JsonObject summary = o.getJsonObject("summary", null);
                    if (did != null && summary != null) {
                        devices.put(did, SummaryCodec.decode(summary));
                    }
                }
            }
        }

        return new GetSummaries.Result(id, devices);
    }
}