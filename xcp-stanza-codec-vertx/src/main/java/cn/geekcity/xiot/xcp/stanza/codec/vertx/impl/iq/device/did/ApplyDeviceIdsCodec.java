package cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.iq.device.did;

import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;

import cn.geekcity.xiot.xcp.stanza.iq.device.did.ApplyDeviceIds;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ApplyDeviceIdsCodec implements IqCodec {

    @Override
    public JsonObject encode(IQQuery query) {
        ApplyDeviceIds.Query q = (ApplyDeviceIds.Query) query;
        return new JsonObject()
                .put(ApplyDeviceIds.Query.ORG_ID, q.orgId())
                .put(ApplyDeviceIds.Query.SIGNATURE, q.signature())
                .put(ApplyDeviceIds.Query.DEVICE_FINGERPRINTS, q.deviceFingerprints())
                ;
    }

    @Override
    public JsonObject encode(IQResult result) {
        ApplyDeviceIds.Result r = (ApplyDeviceIds.Result) result;
        JsonObject o = new JsonObject();

        for (Map.Entry<String, String> e : r.devices().entrySet()) {
            o.put(e.getKey(), e.getValue());
        }

        return o;
    }

    @Override
    public IQQuery toQuery(String id, JsonObject content) {
        String orgId = content.getString(ApplyDeviceIds.Query.ORG_ID, "");
        String signature = content.getString(ApplyDeviceIds.Query.SIGNATURE, "");
        JsonArray deviceFingerprints = content.getJsonArray(ApplyDeviceIds.Query.DEVICE_FINGERPRINTS, new JsonArray());
        List<String> fingerprints = new ArrayList<>();
        for (Object p : deviceFingerprints) {
            if (p instanceof String) {
                fingerprints.add((String) p);
            }
        }

        return new ApplyDeviceIds.Query(id, orgId, signature, fingerprints);
    }

    @Override
    public IQResult toResult(String id, JsonObject content) {
        Map<String, String> devices = new HashMap<>();

        for (Map.Entry<String, Object> e : content) {
            String fingerprint = e.getKey();
            String did = e.getValue().toString();
            devices.put(fingerprint, did);
        }

        return new ApplyDeviceIds.Result(id, devices);
    }
}