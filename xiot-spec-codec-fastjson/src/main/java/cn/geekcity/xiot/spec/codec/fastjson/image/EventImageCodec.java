package cn.geekcity.xiot.spec.codec.fastjson.image;

import cn.geekcity.xiot.spec.codec.fastjson.definition.DescriptionCodec;
import cn.geekcity.xiot.spec.codec.fastjson.instance.ArgumentCodec;
import cn.geekcity.xiot.spec.codec.fastjson.instance.EventCodec;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.urn.EventType;
import cn.geekcity.xiot.spec.instance.Argument;
import cn.geekcity.xiot.spec.image.EventImage;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class EventImageCodec {

    private EventImageCodec() {
    }

    public static EventImage decode(JSONObject object) {
        int iid = FastJsonUtil.getIntWithDefault(object, Spec.IID, -1);
        EventType type = EventType.parse(FastJsonUtil.getStringWithDefault(object, Spec.TYPE, ""));
        Map<String, String> description = DescriptionCodec.decode(object.get(Spec.DESCRIPTION));
        List<Argument> arguments = ArgumentCodec.decode(object.getJSONArray(Spec.ARGUMENTS));
        return new EventImage(iid, type, description, arguments);
    }

    public static List<EventImage> decode(JSONArray array) {
        List<EventImage> events = new ArrayList<>();

        if (array != null) {
            for (int i = 0; i < array.size(); ++i) {
                events.add(decode(array.getJSONObject(i)));
            }
        }

        return events;
    }

    public static JSONObject encode(EventImage event) {
        return EventCodec.encode(event);
    }
}