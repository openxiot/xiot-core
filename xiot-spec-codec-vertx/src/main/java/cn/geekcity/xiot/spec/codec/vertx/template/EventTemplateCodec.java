package cn.geekcity.xiot.spec.codec.vertx.template;

import cn.geekcity.xiot.spec.codec.vertx.definition.DescriptionCodec;
import cn.geekcity.xiot.spec.codec.vertx.instance.ArgumentCodec;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.urn.EventType;
import cn.geekcity.xiot.spec.instance.Argument;
import cn.geekcity.xiot.spec.template.EventTemplate;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public final class EventTemplateCodec {

    private EventTemplateCodec() {
    }

    public static List<EventTemplate> decode(JsonArray array) {
        List<EventTemplate> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof JsonObject) {
                    list.add(decode((JsonObject)o));
                }
            }
        }

        return list;
    }

    public static JsonArray encode(Collection<EventTemplate> templates) {
        return new JsonArray(templates.stream().map(EventTemplateCodec::encode).collect(Collectors.toList()));
    }

    public static EventTemplate decode(JsonObject o) {
        boolean required = o.getBoolean(Spec.X_REQUIRED, false);
        int iid = o.getInteger(Spec.IID, 0);
        EventType type = EventType.parse(o.getString(Spec.TYPE));
        Map<String, String> description = DescriptionCodec.decode(o.getValue(Spec.DESCRIPTION));
        List<Argument> arguments = ArgumentCodec.decode(o.getJsonArray(Spec.ARGUMENTS, null));
        return new EventTemplate(required, iid, type, description, arguments);
    }

    public static JsonObject encode(EventTemplate template) {
        JsonObject o = new JsonObject()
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
