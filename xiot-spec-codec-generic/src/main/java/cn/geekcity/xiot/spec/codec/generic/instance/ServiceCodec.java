package cn.geekcity.xiot.spec.codec.generic.instance;

import cn.geekcity.xiot.spec.codec.generic.definition.DescriptionCodec;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.urn.ServiceType;
import cn.geekcity.xiot.spec.instance.Action;
import cn.geekcity.xiot.spec.instance.Event;
import cn.geekcity.xiot.spec.instance.Property;
import cn.geekcity.xiot.spec.instance.Service;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author ouyang
 */
public final class ServiceCodec {

    private ServiceCodec() {
    }

    private static Service decode(JSONObject object) {
        int iid = object.optInt(Spec.IID, -1);
        ServiceType type = ServiceType.parse(object.optString(Spec.TYPE, ""));
        Map<String, String> description = DescriptionCodec.decode(object.get(Spec.DESCRIPTION));
        List<Property<Object>> properties = PropertyCodec.decode(object.optJSONArray(Spec.PROPERTIES));
        List<Action> actions = ActionCodec.decode(object.optJSONArray(Spec.ACTIONS));
        List<Event> events = EventCodec.decode(object.optJSONArray(Spec.EVENTS));
        return new Service(iid, type, description, properties, actions, events);
    }

    public static List<Service> decode(JSONArray array) {
        List<Service> services = new ArrayList<>();

        if (array != null) {
            for (int i = 0; i < array.length(); ++i) {
                services.add(decode(array.getJSONObject(i)));
            }
        }

        return services;
    }

    public static JSONObject encode(Service service) {
        JSONObject s = new JSONObject();
        s.put(Spec.IID, service.iid());
        s.put(Spec.TYPE, service.type().toString());

        if (service.description().size() > 0) {
            s.put(Spec.DESCRIPTION, DescriptionCodec.encode(service.description()));
        }

        if (service.properties().size() > 0) {
            JSONArray properties = new JSONArray();

            for (Property<?> property : service.properties().values()) {
                properties.put(PropertyCodec.encode(property));
            }

            s.put(Spec.PROPERTIES, properties);
        }

        if (service.actions().size() > 0) {
            JSONArray actions = new JSONArray();

            for (Action action : service.actions().values()) {
                actions.put(ActionCodec.encode(action));
            }

            s.put(Spec.ACTIONS, actions);
        }

        if (service.events().size() > 0) {
            JSONArray events = new JSONArray();

            for (Event event : service.events().values()) {
                events.put(EventCodec.encode(event));
            }

            s.put(Spec.EVENTS, events);
        }

        return s;
    }
}