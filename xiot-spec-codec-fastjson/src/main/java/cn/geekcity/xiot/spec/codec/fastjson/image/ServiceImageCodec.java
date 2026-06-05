package cn.geekcity.xiot.spec.codec.fastjson.image;

import cn.geekcity.xiot.spec.codec.fastjson.definition.DescriptionCodec;
import cn.geekcity.xiot.spec.codec.fastjson.instance.ServiceCodec;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.urn.ServiceType;
import cn.geekcity.xiot.spec.image.ActionImage;
import cn.geekcity.xiot.spec.image.EventImage;
import cn.geekcity.xiot.spec.image.PropertyImage;
import cn.geekcity.xiot.spec.image.ServiceImage;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class ServiceImageCodec {

    private ServiceImageCodec() {
    }

    private static ServiceImage decode(JSONObject object) {
        int iid = FastJsonUtil.getIntWithDefault(object, Spec.IID, -1);
        ServiceType type = ServiceType.parse(FastJsonUtil.getStringWithDefault(object, Spec.TYPE, ""));
        Map<String, String> description = DescriptionCodec.decode(object.get(Spec.DESCRIPTION));
        List<PropertyImage<Object>> properties = PropertyImageCodec.decode(object.getJSONArray(Spec.PROPERTIES));
        List<ActionImage> actions = ActionImageCodec.decode(object.getJSONArray(Spec.ACTIONS));
        List<EventImage> events = EventImageCodec.decode(object.getJSONArray(Spec.EVENTS));
        return new ServiceImage(iid, type, description, properties, actions, events);
    }

    public static List<ServiceImage> decode(JSONArray array) {
        List<ServiceImage> services = new ArrayList<>();

        if (array != null) {
            for (int i = 0; i < array.size(); ++i) {
                services.add(decode(array.getJSONObject(i)));
            }
        }

        return services;
    }

    public static JSONObject encode(ServiceImage service) {
        return ServiceCodec.encode(service);
    }
}