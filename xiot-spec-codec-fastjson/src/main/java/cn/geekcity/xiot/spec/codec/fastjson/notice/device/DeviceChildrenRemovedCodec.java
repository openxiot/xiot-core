package cn.geekcity.xiot.spec.codec.fastjson.notice.device;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.notice.device.impl.DeviceChildrenRemoved;

import java.util.ArrayList;
import java.util.List;

/**
 * @author ouyang
 */
public final class DeviceChildrenRemovedCodec {

    private DeviceChildrenRemovedCodec() {
    }

    public static JSONObject encode(DeviceChildrenRemoved x) {
        JSONObject o = new JSONObject();
        o.put("did", x.did());
        o.put("children", x.children());
        o.put("timestamp", x.timestamp());
        return o;
    }

    public static DeviceChildrenRemoved decode(JSONObject object) {
        List<String> children = new ArrayList<>();

        String did = FastJsonUtil.getStringWithDefault(object, "did", "");
        JSONArray array = object.getJSONArray("children");

        Long timestamp = FastJsonUtil.getLongWithDefault(object, "timestamp", System.currentTimeMillis());

        for (Object o : array) {
            if (o instanceof String) {
                children.add((String) o);
            }
        }

        return new DeviceChildrenRemoved(timestamp, did).children(children);
    }
}
