package cn.geekcity.xiot.spec.codec.fastjson.notice.device;

import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.operation.EventOperationCodec;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.notice.device.impl.DeviceEventOccurred;


/**
 * @author ouyang
 */
public final class DeviceEventOccurredCodec {

    private DeviceEventOccurredCodec() {
    }

    public static JSONObject encode(DeviceEventOccurred x) {
        JSONObject o = new JSONObject();
        o.put("event", EventOperationCodec.QUERY.encode(x.event()));
        o.put("timestamp", x.timestamp());
        return o;
    }

    public static DeviceEventOccurred decode(JSONObject o) {
        JSONObject event = o.getJSONObject("event");
        Long timestamp = FastJsonUtil.getLongWithDefault(o, "timestamp", System.currentTimeMillis());
        return new DeviceEventOccurred(timestamp, EventOperationCodec.QUERY.decode(event));
    }
}