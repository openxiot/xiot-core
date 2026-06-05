package cn.geekcity.xiot.spec.codec.generic.template;

import cn.geekcity.xiot.spec.codec.generic.definition.DescriptionCodec;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.property.data.DataValue;
import cn.geekcity.xiot.spec.definition.urn.ServiceType;
import cn.geekcity.xiot.spec.template.ActionTemplate;
import cn.geekcity.xiot.spec.template.EventTemplate;
import cn.geekcity.xiot.spec.template.PropertyTemplate;
import cn.geekcity.xiot.spec.template.ServiceTemplate;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * @author ouyang
 */
public final class ServiceTemplateCodec {

    private ServiceTemplateCodec() {
    }
    
    public static List<ServiceTemplate> decode(JSONArray array) {
        List<ServiceTemplate> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof JSONObject) {
                    list.add(decode((JSONObject)o));
                }
            }
        }

        return list;
    }

    public static JSONArray encode(Collection<ServiceTemplate> templates) {
        List<JSONObject> list = new ArrayList<>();

        for (ServiceTemplate template : templates) {
            list.add(ServiceTemplateCodec.encode(template));
        }

        return new JSONArray(list);
    }

    public static ServiceTemplate decode(JSONObject o) {
        boolean required = o.optBoolean(Spec.X_REQUIRED, false);
        int iid = o.optInt(Spec.IID, 0);
        ServiceType type = ServiceType.parse(o.getString(Spec.TYPE));
        Map<String, String> description = DescriptionCodec.decode(o.get(Spec.DESCRIPTION));
        List<PropertyTemplate<Object>> properties = PropertyTemplateCodec.decode(o.optJSONArray(Spec.PROPERTIES));
        List<ActionTemplate> actions = ActionTemplateCodec.decode(o.optJSONArray(Spec.ACTIONS));
        List<EventTemplate> events = EventTemplateCodec.decode(o.optJSONArray(Spec.EVENTS));
        boolean propertyAddable = o.optBoolean(Spec.X_PROPERTY_ADDABLE, false);
        boolean actionAddable = o.optBoolean(Spec.X_ACTION_ADDABLE, false);
        boolean eventAddable = o.optBoolean(Spec.X_EVENT_ADDABLE, false);
        return new ServiceTemplate(required, iid, type, description, properties, actions, events, propertyAddable, actionAddable, eventAddable);
    }

    public static JSONObject encode(ServiceTemplate template) {
        JSONObject o = new JSONObject()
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
