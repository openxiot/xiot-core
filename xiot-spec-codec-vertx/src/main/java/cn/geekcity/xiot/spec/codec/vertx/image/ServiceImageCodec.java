package cn.geekcity.xiot.spec.codec.vertx.image;

import cn.geekcity.xiot.spec.codec.vertx.definition.DescriptionCodec;
import cn.geekcity.xiot.spec.codec.vertx.instance.ServiceCodec;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.urn.ServiceType;
import cn.geekcity.xiot.spec.image.ActionImage;
import cn.geekcity.xiot.spec.image.EventImage;
import cn.geekcity.xiot.spec.image.PropertyImage;
import cn.geekcity.xiot.spec.image.ServiceImage;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author ouyang
 */
public final class ServiceImageCodec {

    private ServiceImageCodec() {
    }

    private static ServiceImage decode(JsonObject object) {
        int iid = object.getInteger(Spec.IID, -1);
        ServiceType type = ServiceType.parse(object.getString(Spec.TYPE, ""));
        Map<String, String> description = DescriptionCodec.decode(object.getValue(Spec.DESCRIPTION));
        List<PropertyImage<Object>> properties = PropertyImageCodec.decode(object.getJsonArray(Spec.PROPERTIES));
        List<ActionImage> actions = ActionImageCodec.decode(object.getJsonArray(Spec.ACTIONS));
        List<EventImage> events = EventImageCodec.decode(object.getJsonArray(Spec.EVENTS));
        return new ServiceImage(iid, type, description, properties, actions, events);
    }

    public static List<ServiceImage> decode(JsonArray array) {
        List<ServiceImage> services = new ArrayList<>();

        if (array != null) {
            for (int i = 0; i < array.size(); ++i) {
                services.add(decode(array.getJsonObject(i)));
            }
        }

        return services;
    }

    public static JsonObject encode(ServiceImage service) {
        return ServiceCodec.encode(service);
    }
}