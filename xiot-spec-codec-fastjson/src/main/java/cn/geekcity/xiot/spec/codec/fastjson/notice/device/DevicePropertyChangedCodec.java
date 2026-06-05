package cn.geekcity.xiot.spec.codec.fastjson.notice.device;

import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.operation.PropertyOperationCodec;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.notice.device.impl.DevicePropertyChanged;

/**
 * @author ouyang
 */
public final class DevicePropertyChangedCodec {

    private DevicePropertyChangedCodec() {
    }

    public static JSONObject encode(DevicePropertyChanged x) {
        JSONObject o = new JSONObject();
        o.put(Spec.PROPERTY, PropertyOperationCodec.Notify.QUERY.encode(x.property()));
        o.put("timestamp", x.timestamp());
        return o;
    }

    public static DevicePropertyChanged decode(JSONObject o) {
        Long timestamp = FastJsonUtil.getLongWithDefault(o, "timestamp", System.currentTimeMillis());
        return new DevicePropertyChanged(timestamp, PropertyOperationCodec.Notify.QUERY.decode(o.getJSONObject(Spec.PROPERTY)));
    }
}