package cn.geekcity.xiot.spec.codec.vertx.definition;

import cn.geekcity.xiot.spec.codec.vertx.definition.type.ActionTypeCodec;
import cn.geekcity.xiot.spec.codec.vertx.definition.type.EventTypeCodec;
import cn.geekcity.xiot.spec.codec.vertx.definition.type.PropertyTypeCodec;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.ServiceDefinition;
import cn.geekcity.xiot.spec.definition.urn.ActionType;
import cn.geekcity.xiot.spec.definition.urn.EventType;
import cn.geekcity.xiot.spec.definition.urn.PropertyType;
import cn.geekcity.xiot.spec.definition.urn.ServiceType;
import io.vertx.core.json.JsonObject;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public final class ServiceDefinitionCodec {

    private ServiceDefinitionCodec() {
    }

    public static List<ServiceDefinition> decode(List<JsonObject> array) {
        return array.stream().map(ServiceDefinitionCodec::decode).collect(Collectors.toList());
    }

    public static List<JsonObject> encode(List<ServiceDefinition> list) {
        return list.stream().map(ServiceDefinitionCodec::encode).collect(Collectors.toList());
    }

    public static ServiceDefinition decode(JsonObject object) {
        ServiceType type = ServiceType.parse(object.getString(Spec.TYPE, ""));
        Map<String, String> description = DescriptionCodec.decode(object.getValue(Spec.DESCRIPTION));

        List<PropertyType> requiredProperties = PropertyTypeCodec.decode(object.getJsonArray(Spec.REQUIRED_PROPERTIES, null));
        List<PropertyType> optionalProperties = PropertyTypeCodec.decode(object.getJsonArray(Spec.OPTIONAL_PROPERTIES, null));
        List<ActionType> requiredActions = ActionTypeCodec.decode(object.getJsonArray(Spec.REQUIRED_ACTIONS, null));
        List<ActionType> optionalActions = ActionTypeCodec.decode(object.getJsonArray(Spec.OPTIONAL_ACTIONS, null));
        List<EventType> requiredEvents = EventTypeCodec.decode(object.getJsonArray(Spec.REQUIRED_EVENTS, null));
        List<EventType> optionalEvents = EventTypeCodec.decode(object.getJsonArray(Spec.OPTIONAL_EVENTS, null));
        return new ServiceDefinition(type, description, requiredProperties, optionalProperties,
                requiredActions, optionalActions, requiredEvents, optionalEvents);
    }

    public static JsonObject encode(ServiceDefinition def) {
        JsonObject o = new JsonObject();
        o.put(Spec.TYPE, def.type().toString());
        o.put(Spec.DESCRIPTION, DescriptionCodec.encode(def.description()));

        if (def.requiredProperties().size() > 0) {
            o.put(Spec.REQUIRED_PROPERTIES, PropertyTypeCodec.encode(def.requiredProperties()));
        }

        if (def.optionalProperties().size() > 0) {
            o.put(Spec.OPTIONAL_PROPERTIES, PropertyTypeCodec.encode(def.optionalProperties()));
        }

        if (def.requiredActions().size() > 0) {
            o.put(Spec.REQUIRED_ACTIONS, ActionTypeCodec.encode(def.requiredActions()));
        }

        if (def.optionalActions().size()> 0) {
            o.put(Spec.OPTIONAL_ACTIONS, ActionTypeCodec.encode(def.optionalActions()));
        }

        if (def.requiredEvents().size() > 0) {
            o.put(Spec.REQUIRED_EVENTS, EventTypeCodec.encode(def.requiredEvents()));
        }

        if (def.optionalEvents().size() > 0) {
            o.put(Spec.OPTIONAL_EVENTS, EventTypeCodec.encode(def.optionalEvents()));
        }

        return o;
    }
}