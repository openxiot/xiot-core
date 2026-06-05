package cn.geekcity.xiot.spec.codec.vertx.template;

import cn.geekcity.xiot.spec.codec.vertx.definition.DescriptionCodec;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.property.data.DataValue;
import cn.geekcity.xiot.spec.definition.urn.ServiceType;
import cn.geekcity.xiot.spec.template.ActionTemplate;
import cn.geekcity.xiot.spec.template.EventTemplate;
import cn.geekcity.xiot.spec.template.PropertyTemplate;
import cn.geekcity.xiot.spec.template.ServiceTemplate;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author ouyang
 */
public final class ServiceTemplateCodec {

    private ServiceTemplateCodec() {
    }
    
    public static List<ServiceTemplate> decode(JsonArray array) {
        List<ServiceTemplate> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof JsonObject) {
                    list.add(decode((JsonObject)o));
                }
            }
        }

        return list;
    }

    public static JsonArray encode(Collection<ServiceTemplate> templates) {
        return new JsonArray(templates.stream().map(ServiceTemplateCodec::encode).collect(Collectors.toList()));
    }

    public static ServiceTemplate decode(JsonObject o) {
        boolean required = o.getBoolean(Spec.X_REQUIRED, false);
        int iid = o.getInteger(Spec.IID, 0);
        ServiceType type = ServiceType.parse(o.getString(Spec.TYPE));
        Map<String, String> description = DescriptionCodec.decode(o.getValue(Spec.DESCRIPTION));
        List<PropertyTemplate<Object>> properties = PropertyTemplateCodec.decode(o.getJsonArray(Spec.PROPERTIES, new JsonArray()));
        List<ActionTemplate> actions = ActionTemplateCodec.decode(o.getJsonArray(Spec.ACTIONS, new JsonArray()));
        List<EventTemplate> events = EventTemplateCodec.decode(o.getJsonArray(Spec.EVENTS, new JsonArray()));
        boolean propertyAddable = o.getBoolean(Spec.X_PROPERTY_ADDABLE, false);
        boolean actionAddable = o.getBoolean(Spec.X_ACTION_ADDABLE, false);
        boolean eventAddable = o.getBoolean(Spec.X_EVENT_ADDABLE, false);
        return new ServiceTemplate(required, iid, type, description, properties, actions, events, propertyAddable, actionAddable, eventAddable);
    }

    public static JsonObject encode(ServiceTemplate template) {
        JsonObject o = new JsonObject()
                .put(Spec.X_REQUIRED, template.required())
                .put(Spec.IID, template.iid())
                .put(Spec.TYPE, template.type().toString())
                .put(Spec.X_ACTION_ADDABLE, template.actionAddable())
                .put(Spec.X_EVENT_ADDABLE, template.eventAddable())
                .put(Spec.X_PROPERTY_ADDABLE, template.propertyAddable());

        o.put(Spec.DESCRIPTION, DescriptionCodec.encode(template.description()));

        if (template.properties().size() > 0) {
            o.put(Spec.PROPERTIES, PropertyTemplateCodec.encode(template.properties().values()));
        }

        if (template.actions().size() > 0) {
            o.put(Spec.ACTIONS, ActionTemplateCodec.encode(template.actions().values()));
        }

        if (template.events().size() > 0) {
            o.put(Spec.EVENTS, EventTemplateCodec.encode(template.events().values()));
        }

        return o;
    }
}
