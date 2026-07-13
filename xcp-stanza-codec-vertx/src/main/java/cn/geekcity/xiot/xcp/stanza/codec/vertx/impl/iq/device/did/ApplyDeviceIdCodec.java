package cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.iq.device.did;

import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;

import cn.geekcity.xiot.xcp.stanza.iq.device.did.ApplyDeviceId;
import io.vertx.core.json.JsonObject;

public class ApplyDeviceIdCodec implements IqCodec {

    @Override
    public JsonObject encode(IQQuery query) {
        ApplyDeviceId.Query q = (ApplyDeviceId.Query) query;
        return new JsonObject()
                .put(ApplyDeviceId.Query.ORG_ID, q.orgId())
                .put(ApplyDeviceId.Query.SIGNATURE, q.signature())
                .put(ApplyDeviceId.Query.DEVICE_FINGERPRINT, q.deviceFingerprint())
                ;
    }

    @Override
    public JsonObject encode(IQResult result) {
        ApplyDeviceId.Result r = (ApplyDeviceId.Result) result;
        return new JsonObject().put(ApplyDeviceId.Result.DID, r.did());
    }

    @Override
    public IQQuery toQuery(String id, JsonObject content) {
        String orgId = content.getString(ApplyDeviceId.Query.ORG_ID, "");
        String signature = content.getString(ApplyDeviceId.Query.SIGNATURE, "");
        String deviceFingerprint = content.getString(ApplyDeviceId.Query.DEVICE_FINGERPRINT, "");
        return new ApplyDeviceId.Query(id, orgId, signature, deviceFingerprint);
    }

    @Override
    public IQResult toResult(String id, JsonObject content) {
        String did = content.getString(ApplyDeviceId.Result.DID, "");
        return new ApplyDeviceId.Result(id, did);
    }
}