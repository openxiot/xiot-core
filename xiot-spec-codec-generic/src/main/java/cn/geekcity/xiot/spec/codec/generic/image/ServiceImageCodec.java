package cn.geekcity.xiot.spec.codec.generic.image;

import cn.geekcity.xiot.spec.codec.generic.definition.DescriptionCodec;
import cn.geekcity.xiot.spec.codec.generic.instance.ServiceCodec;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.urn.ServiceType;
import cn.geekcity.xiot.spec.image.ActionImage;
import cn.geekcity.xiot.spec.image.EventImage;
import cn.geekcity.xiot.spec.image.PropertyImage;
import cn.geekcity.xiot.spec.image.ServiceImage;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class ServiceImageCodec {

    private ServiceImageCodec() {
    }

    private static ServiceImage decode(JSONObject object) {
        int iid = object.optInt(Spec.IID, -1);
        ServiceType type = ServiceType.parse(object.optString(Spec.TYPE, ""));
        Map<String, String> description = DescriptionCodec.decode(object.get(Spec.DESCRIPTION));
        List<PropertyImage<Object>> properties = PropertyImageCodec.decode(object.optJSONArray(Spec.PROPERTIES));
        List<ActionImage> actions = ActionImageCodec.decode(object.optJSONArray(Spec.ACTIONS));
        List<EventImage> events = EventImageCodec.decode(object.optJSONArray(Spec.EVENTS));
        return new ServiceImage(iid, type, description, properties, actions, events);
    }

    public static List<ServiceImage> decode(JSONArray array) {
        List<ServiceImage> services = new ArrayList<>();

        if (array != null) {
            for (int i = 0; i < array.length(); ++i) {
                services.add(decode(array.getJSONObject(i)));
            }
        }

        return services;
    }

    public static JSONObject encode(ServiceImage service) {
        return ServiceCodec.encode(service);
    }
}