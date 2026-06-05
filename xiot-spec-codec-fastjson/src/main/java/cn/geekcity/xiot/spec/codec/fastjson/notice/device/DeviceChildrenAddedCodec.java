package cn.geekcity.xiot.spec.codec.fastjson.notice.device;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.device.DeviceCodec;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.notice.device.impl.DeviceChildrenAdded;

/**
 * @author ouyang
 */
public final class DeviceChildrenAddedCodec {

    private DeviceChildrenAddedCodec() {
    }

    public static JSONObject encode(DeviceChildrenAdded x) {
        JSONObject o = new JSONObject();
        o.put("did", x.did());
        o.put("children", DeviceCodec.encode(x.children()));
        o.put("timestamp", x.timestamp());
        return o;
    }

    public static DeviceChildrenAdded decode(JSONObject object) {
        String did = FastJsonUtil.getStringWithDefault(object, "did", "");
        JSONArray array = object.getJSONArray("children");
        Long timestamp = FastJsonUtil.getLongWithDefault(object, "timestamp", System.currentTimeMillis());
        return new DeviceChildrenAdded(timestamp, did).children(DeviceCodec.decode(array));
    }
}
