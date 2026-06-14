package cn.geekcity.xiot.spec.codec.generic.definition;

import cn.geekcity.xiot.spec.codec.generic.definition.type.ActionTypeCodec;
import cn.geekcity.xiot.spec.codec.generic.definition.type.EventTypeCodec;
import cn.geekcity.xiot.spec.codec.generic.definition.type.PropertyTypeCodec;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.ServiceDefinition;
import cn.geekcity.xiot.spec.definition.urn.ActionType;
import cn.geekcity.xiot.spec.definition.urn.EventType;
import cn.geekcity.xiot.spec.definition.urn.PropertyType;
import cn.geekcity.xiot.spec.definition.urn.ServiceType;
import cn.geekcity.xiot.spec.lifecycle.Lifecycle;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.List;
import java.util.Map;

public final class ServiceDefinitionCodec {

    private ServiceDefinitionCodec() {
    }

    public static ServiceDefinition decode(JSONObject o) {
        Lifecycle lifecycle = Lifecycle.fromString(o.optString(Spec.LIFECYCLE, ""));
        ServiceType type = ServiceType.parse(o.optString(Spec.TYPE, ""));
        Map<String, String> description = DescriptionCodec.decode(o.get(Spec.DESCRIPTION));

        List<PropertyType> requiredProperties = PropertyTypeCodec.decode(o.optJSONArray(Spec.REQUIRED_PROPERTIES));
        List<PropertyType> optionalProperties = PropertyTypeCodec.decode(o.optJSONArray(Spec.OPTIONAL_PROPERTIES));
        List<ActionType> requiredActions = ActionTypeCodec.decode(o.optJSONArray(Spec.REQUIRED_ACTIONS));
        List<ActionType> optionalActions = ActionTypeCodec.decode(o.optJSONArray(Spec.OPTIONAL_ACTIONS));
        List<EventType> requiredEvents = EventTypeCodec.decode(o.optJSONArray(Spec.REQUIRED_EVENTS));
        List<EventType> optionalEvents = EventTypeCodec.decode(o.optJSONArray(Spec.OPTIONAL_EVENTS));
        ServiceDefinition def = new ServiceDefinition(type, description, requiredProperties, optionalProperties,
                requiredActions, optionalActions, requiredEvents, optionalEvents);
        def.lifecycle(lifecycle);
        return def;
    }

    public static JSONObject encode(ServiceDefinition def) throws JSONException {
        JSONObject o = new JSONObject();
        o.put(Spec.TYPE, def.type().toString());
        o.put(Spec.DESCRIPTION, DescriptionCodec.encode(def.description()));

        if (!def.requiredProperties().isEmpty()) {
            o.put(Spec.REQUIRED_PROPERTIES, PropertyTypeCodec.encode(def.requiredProperties()));
        }

        if (!def.optionalProperties().isEmpty()) {
            o.put(Spec.OPTIONAL_PROPERTIES, PropertyTypeCodec.encode(def.optionalProperties()));
        }

        if (!def.requiredActions().isEmpty()) {
            o.put(Spec.REQUIRED_ACTIONS, ActionTypeCodec.encode(def.requiredActions()));
        }

        if (!def.optionalActions().isEmpty()) {
            o.put(Spec.OPTIONAL_ACTIONS, ActionTypeCodec.encode(def.optionalActions()));
        }

        if (!def.requiredEvents().isEmpty()) {
            o.put(Spec.REQUIRED_EVENTS, EventTypeCodec.encode(def.requiredEvents()));
        }

        if (!def.optionalEvents().isEmpty()) {
            o.put(Spec.OPTIONAL_EVENTS, EventTypeCodec.encode(def.optionalEvents()));
        }

        if (def.lifecycle() != Lifecycle.UNDEFINED) {
            o.put(Spec.LIFECYCLE, def.lifecycle().toString());
        }

        return o;
    }
}