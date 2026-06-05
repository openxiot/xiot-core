package cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.iq.device.manager;

import cn.geekcity.xiot.spec.codec.vertx.device.DeviceCodec;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.device.manager.GetDevices;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

/**
 * @author ouyang
 */
public class GetDevicesCodec implements IqCodec {

    @Override
    public JsonObject encode(IQQuery query) {
        return null;
    }

    @Override
    public JsonObject encode(IQResult result) {
        GetDevices.Result r = (GetDevices.Result) result;
        return new JsonObject().put(GetDevices.Result.DEVICES, DeviceCodec.encode(r.devices()));
    }

    @Override
    public IQQuery toQuery(String id, JsonObject content) {
        return new GetDevices.Query(id);
    }

    @Override
    public IQResult toResult(String id, JsonObject content) {
        return new GetDevices.Result(id, DeviceCodec.decode(content.getJsonArray(GetDevices.Result.DEVICES, new JsonArray())));
    }
}