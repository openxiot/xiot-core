package cn.geekcity.xiot.spec.codec.fastjson.definition;

import cn.geekcity.xiot.spec.codec.fastjson.definition.type.ActionTypeCodec;
import cn.geekcity.xiot.spec.codec.fastjson.definition.type.EventTypeCodec;
import cn.geekcity.xiot.spec.codec.fastjson.definition.type.PropertyTypeCodec;
import com.alibaba.fastjson.JSONException;
import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.ServiceDefinition;
import cn.geekcity.xiot.spec.definition.urn.ActionType;
import cn.geekcity.xiot.spec.definition.urn.EventType;
import cn.geekcity.xiot.spec.definition.urn.PropertyType;
import cn.geekcity.xiot.spec.definition.urn.ServiceType;

import java.util.List;
import java.util.Map;

public final class ServiceDefinitionCodec {

    private ServiceDefinitionCodec() {
    }

    public static ServiceDefinition decode(JSONObject object) {
        ServiceType type = ServiceType.parse(FastJsonUtil.getStringWithDefault(object, Spec.TYPE, ""));
        Map<String, String> description = DescriptionCodec.decode(object.get(Spec.DESCRIPTION));

        List<PropertyType> requiredProperties = PropertyTypeCodec.decode(object.getJSONArray(Spec.REQUIRED_PROPERTIES));
        List<PropertyType> optionalProperties = PropertyTypeCodec.decode(object.getJSONArray(Spec.OPTIONAL_PROPERTIES));
        List<ActionType> requiredActions = ActionTypeCodec.decode(object.getJSONArray(Spec.REQUIRED_ACTIONS));
        List<ActionType> optionalActions = ActionTypeCodec.decode(object.getJSONArray(Spec.OPTIONAL_ACTIONS));
        List<EventType> requiredEvents = EventTypeCodec.decode(object.getJSONArray(Spec.REQUIRED_EVENTS));
        List<EventType> optionalEvents = EventTypeCodec.decode(object.getJSONArray(Spec.OPTIONAL_EVENTS));
        return new ServiceDefinition(type, description, requiredProperties, optionalProperties,
                requiredActions, optionalActions, requiredEvents, optionalEvents);
    }

    public static JSONObject encode(ServiceDefinition def) throws JSONException {
        JSONObject o = new JSONObject();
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