package cn.geekcity.xiot.xcp.stanza.codec.generic.impl.iq.device.manager;

import cn.geekcity.xiot.spec.codec.generic.device.DeviceCodec;
import cn.geekcity.xiot.xcp.stanza.codec.generic.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.device.manager.GetDevices;

import org.json.JSONObject;


/**
 * @author ouyang
 */
public class GetDevicesCodec implements IqCodec {

    @Override
    public JSONObject encode(IQQuery query) {
        return null;
    }

    @Override
    public JSONObject encode(IQResult result) {
        GetDevices.Result r = (GetDevices.Result) result;
        return new JSONObject().put(GetDevices.Result.DEVICES, DeviceCodec.encode(r.devices()));
    }

    @Override
    public IQQuery toQuery(String id, JSONObject content) {
        return new GetDevices.Query(id);
    }

    @Override
    public IQResult toResult(String id, JSONObject content) {
        return new GetDevices.Result(id, DeviceCodec.decode(content.optJSONArray("devices")));
    }
}