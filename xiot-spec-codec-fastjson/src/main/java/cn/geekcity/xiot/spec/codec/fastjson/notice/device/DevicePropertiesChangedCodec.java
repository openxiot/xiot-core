package cn.geekcity.xiot.spec.codec.fastjson.notice.device;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.operation.PropertyOperationCodec;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.notice.device.impl.DevicePropertiesChanged;
import cn.geekcity.xiot.spec.operation.PropertyOperation;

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

    public static DevicePropertiesChanged decode(JSONObject o) {
        JSONArray array = o.getJSONArray("properties");
        List<PropertyOperation> properties = PropertyOperationCodec.Notify.QUERY.decode(array);
        Long timestamp = FastJsonUtil.getLongWithDefault(o, "timestamp", System.currentTimeMillis());
        return new DevicePropertiesChanged(timestamp, properties);
    }
}