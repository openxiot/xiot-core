package cn.geekcity.xiot.spec.codec.fastjson.space.element.device;

import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.space.element.device.DeviceInSpace;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONArray;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;

public class DeviceInSpaceCodec {

    public static DeviceInSpace decode(JSONObject o) {
        String id = FastJsonUtil.getStringWithDefault(o, "id", "");
        int index = FastJsonUtil.getIntWithDefault(o, "index", 0);
        return new DeviceInSpace(id, index);
    }

    public static JSONObject encode(DeviceInSpace x) {
        return  new JSONObject()
                .fluentPut("id", x.id())
                .fluentPut("index", x.index())
                ;
    }
    
    public static JSONArray encode(Collection<DeviceInSpace> collection) {
        JSONArray array = new JSONArray();

        if (collection != null) {
            List<DeviceInSpace> list = new ArrayList<>(collection);
            list.sort(new Comparator<DeviceInSpace>() {
                @Override
                public int compare(DeviceInSpace a, DeviceInSpace b) {
                    return a.index() - b.index();
                }
            });

            for (DeviceInSpace x : list) {
                array.add(encode(x));
            }
        }

        return array;
    }

    public static List<DeviceInSpace> decode(JSONArray array) {
        List<DeviceInSpace> users = new ArrayList<>();

        if (array != null) {
            for (int i = 0; i < array.size(); ++i) {
                users.add(decode(array.getJSONObject(i)));
            }
        }

        return users;
    }
}
