package cn.geekcity.xiot.spec.codec.generic.template;

import cn.geekcity.xiot.spec.codec.generic.definition.DescriptionCodec;
import cn.geekcity.xiot.spec.codec.generic.instance.ArgumentCodec;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.urn.EventType;
import cn.geekcity.xiot.spec.instance.Argument;
import cn.geekcity.xiot.spec.template.EventTemplate;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

public final class EventTemplateCodec {

    private EventTemplateCodec() {
    }

    public static List<EventTemplate> decode(JSONArray array) {
        List<EventTemplate> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof JSONObject) {
                    list.add(decode((JSONObject)o));
                }
            }
        }

        return list;
    }

    public static JSONArray encode(Collection<EventTemplate> templates) {
        List<JSONObject> list = new ArrayList<>();

        for (EventTemplate template : templates) {
            list.add(EventTemplateCodec.encode(template));
        }

        return new JSONArray(list);
    }

    public static EventTemplate decode(JSONObject o) {
        boolean required = o.optBoolean(Spec.X_REQUIRED, false);
        int iid = o.optInt(Spec.IID, 0);
        EventType type = EventType.parse(o.getString(Spec.TYPE));
        Map<String, String> description = DescriptionCodec.decode(o.get(Spec.DESCRIPTION));
        List<Argument> arguments = ArgumentCodec.decode(o.optJSONArray(Spec.ARGUMENTS));
        return new EventTemplate(required, iid, type, description, arguments);
    }

    public static JSONObject encode(EventTemplate template) {
        JSONObject o = new JSONObject()
                .put(Spec.X_REQUIRED, template.required())
                .put(Spec.IID, template.iid())
                .put(Spec.TYPE, template.type().toString())
                .put(Spec.DESCRIPTION, DescriptionCodec.encode(template.description()));

        if (template.arguments().size() > 0) {
            o.put(Spec.ARGUMENTS, ArgumentCodec.encode(template.arguments().values()));
        }

        return o;
    }
}
