package cn.geekcity.xiot.spec.codec.fastjson.template;

import cn.geekcity.xiot.spec.codec.fastjson.definition.DescriptionCodec;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.urn.ServiceType;
import cn.geekcity.xiot.spec.template.ActionTemplate;
import cn.geekcity.xiot.spec.template.EventTemplate;
import cn.geekcity.xiot.spec.template.PropertyTemplate;
import cn.geekcity.xiot.spec.template.ServiceTemplate;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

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
                JSONObject item;
                if (o instanceof JSONObject) {
                    item = (JSONObject) o;
                } else {
                    item = (JSONObject) JSONObject.toJSON(o);
                }
                list.add(decode(item));
            }
        }

        return list;
    }

    public static JSONArray encode(Collection<ServiceTemplate> templates) {
        JSONArray list = new JSONArray();

        for (ServiceTemplate template : templates) {
            list.add(ServiceTemplateCodec.encode(template));
        }

        return new JSONArray(list);
    }

    public static ServiceTemplate decode(JSONObject o) {
        boolean required = FastJsonUtil.getBooleanWithDefault(o, Spec.X_REQUIRED, false);
        int iid = FastJsonUtil.getIntWithDefault(o, Spec.IID, 0);
        ServiceType type = ServiceType.parse(o.getString(Spec.TYPE));
        Map<String, String> description = DescriptionCodec.decode(o.get(Spec.DESCRIPTION));
        List<PropertyTemplate<Object>> properties = PropertyTemplateCodec.decode(o.getJSONArray(Spec.PROPERTIES));
        List<ActionTemplate> actions = ActionTemplateCodec.decode(o.getJSONArray(Spec.ACTIONS));
        List<EventTemplate> events = EventTemplateCodec.decode(o.getJSONArray(Spec.EVENTS));
        boolean propertyAddable = FastJsonUtil.getBooleanWithDefault(o, Spec.X_PROPERTY_ADDABLE, false);
        boolean actionAddable = FastJsonUtil.getBooleanWithDefault(o, Spec.X_ACTION_ADDABLE, false);
        boolean eventAddable = FastJsonUtil.getBooleanWithDefault(o, Spec.X_EVENT_ADDABLE, false);
        return new ServiceTemplate(required, iid, type, description, properties, actions, events, propertyAddable, actionAddable, eventAddable);
    }

    public static JSONObject encode(ServiceTemplate template) {
        JSONObject o = new JSONObject()
                .fluentPut(Spec.X_REQUIRED, template.required())
                .fluentPut(Spec.IID, template.iid())
                .fluentPut(Spec.TYPE, template.type().toString())
                .fluentPut(Spec.X_ACTION_ADDABLE, template.actionAddable())
                .fluentPut(Spec.X_EVENT_ADDABLE, template.eventAddable())
                .fluentPut(Spec.X_PROPERTY_ADDABLE, template.propertyAddable());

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
