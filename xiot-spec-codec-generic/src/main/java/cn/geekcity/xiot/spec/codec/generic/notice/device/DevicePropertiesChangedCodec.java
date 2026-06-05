package cn.geekcity.xiot.spec.codec.generic.notice.device;

import cn.geekcity.xiot.spec.codec.generic.operation.PropertyOperationCodec;
import cn.geekcity.xiot.spec.notice.device.impl.DevicePropertiesChanged;
import cn.geekcity.xiot.spec.operation.PropertyOperation;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.List;

/**
 * @author ouyang
 */
public final class DevicePropertiesChangedCodec {

    private DevicePropertiesChangedCodec() {
    }

    public static JSONObject encode(DevicePropertiesChanged x) {
        JSONObject o = new JSONObject();
        o.put("properties", PropertyOperationCodec.Notify.QUERY.encode(x.properties()));
        o.put("timestamp", x.timestamp());
        return o;
    }

    public static DevicePropertiesChanged decode(JSONObject object) {
        JSONArray array = object.optJSONArray("properties");
        List<PropertyOperation> properties = PropertyOperationCodec.Notify.QUERY.decode(array);
        Long timestamp = object.optLong("timestamp", System.currentTimeMillis());
		return new DevicePropertiesChanged(timestamp, properties);
    }
}