package cn.geekcity.xiot.spec.codec.vertx.instance;

import cn.geekcity.xiot.spec.codec.vertx.definition.DescriptionCodec;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.property.data.DataValue;
import cn.geekcity.xiot.spec.instance.Action;
import cn.geekcity.xiot.spec.instance.Event;
import cn.geekcity.xiot.spec.instance.Property;
import cn.geekcity.xiot.spec.definition.urn.ServiceType;
import cn.geekcity.xiot.spec.instance.Service;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author ouyang
 */
public final class ServiceCodec {

    private ServiceCodec() {
    }

    public static Service decode(JsonObject object) {
        int iid = object.getInteger(Spec.IID, -1);
        ServiceType type = ServiceType.parse(object.getString(Spec.TYPE, ""));
        Map<String, String> description = DescriptionCodec.decode(object.getValue(Spec.DESCRIPTION));
        List<Property<Object>> properties = PropertyCodec.decode(object.getJsonArray(Spec.PROPERTIES));
        List<Action> actions = ActionCodec.decode(object.getJsonArray(Spec.ACTIONS));
        List<Event> events = EventCodec.decode(object.getJsonArray(Spec.EVENTS));
        return new Service(iid, type, description, properties, actions, events);
    }

    public static List<Service> decode(JsonArray array) {
        if (array == null) {
            return new ArrayList<>();
        }

        return array.stream()
                .filter(x -> x instanceof JsonObject)
                .map(x -> decode((JsonObject) x))
                .collect(Collectors.toList());
    }

    public static JsonObject encode(Service service) {
        JsonObject o = new JsonObject();
        o.put(Spec.IID, service.iid());
        o.put(Spec.TYPE, service.type().toString());

        if (!service.description().isEmpty()) {
            o.put(Spec.DESCRIPTION, DescriptionCodec.encode(service.description()));
        }

        if (!service.properties().isEmpty()) {
            o.put(Spec.PROPERTIES, new JsonArray(service.properties().values().stream().map(PropertyCodec::encode).collect(Collectors.toList())));
        }

        if (!service.actions().isEmpty()) {
            o.put(Spec.ACTIONS, new JsonArray(service.actions().values().stream().map(ActionCodec::encode).collect(Collectors.toList())));
        }

        if (!service.events().isEmpty()) {
            o.put(Spec.EVENTS, new JsonArray(service.events().values().stream().map(EventCodec::encode).collect(Collectors.toList())));
        }

        return o;
    }
}