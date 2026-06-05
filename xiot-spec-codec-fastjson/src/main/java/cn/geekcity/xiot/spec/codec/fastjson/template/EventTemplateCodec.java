package cn.geekcity.xiot.spec.codec.fastjson.template;

import cn.geekcity.xiot.spec.codec.fastjson.definition.DescriptionCodec;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.instance.ArgumentCodec;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.urn.EventType;
import cn.geekcity.xiot.spec.instance.Argument;
import cn.geekcity.xiot.spec.template.EventTemplate;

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

    public static JSONArray encode(Collection<EventTemplate> templates) {
        JSONArray list = new JSONArray();

        for (EventTemplate template : templates) {
            list.add(EventTemplateCodec.encode(template));
        }

        return new JSONArray(list);
    }

    public static EventTemplate decode(JSONObject o) {
        boolean required = FastJsonUtil.getBooleanWithDefault(o, Spec.X_REQUIRED, false);
        int iid = FastJsonUtil.getIntWithDefault(o, Spec.IID, 0);
        EventType type = EventType.parse(o.getString(Spec.TYPE));
        Map<String, String> description = DescriptionCodec.decode(o.get(Spec.DESCRIPTION));
        List<Argument> arguments = ArgumentCodec.decode(o.getJSONArray(Spec.ARGUMENTS));
        return new EventTemplate(required, iid, type, description, arguments);
    }

    public static JSONObject encode(EventTemplate template) {
        JSONObject o = new JSONObject()
                .fluentPut(Spec.X_REQUIRED, template.required())
                .fluentPut(Spec.IID, template.iid())
                .fluentPut(Spec.TYPE, template.type().toString())
                .fluentPut(Spec.DESCRIPTION, DescriptionCodec.encode(template.description()));

        if (template.arguments().size() > 0) {
            o.put(Spec.ARGUMENTS, ArgumentCodec.encode(template.arguments().values()));
        }

        return o;
    }
}
