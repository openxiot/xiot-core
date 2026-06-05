package cn.geekcity.xiot.xcp.stanza.codec.fastjson.impl.iq.device.manager;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.device.DeviceCodec;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.xcp.stanza.codec.fastjson.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.device.manager.GetDevices;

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
        return new JSONObject().fluentPut(GetDevices.Result.DEVICES, DeviceCodec.encode(r.devices()));
    }

    @Override
    public IQQuery toQuery(String id, JSONObject content) {
        return new GetDevices.Query(id);
    }

    @Override
    public IQResult toResult(String id, JSONObject content) {
        return new GetDevices.Result(id, DeviceCodec.decode(FastJsonUtil.getArrayWithDefault(content, GetDevices.Result.DEVICES, new JSONArray())));
    }
}