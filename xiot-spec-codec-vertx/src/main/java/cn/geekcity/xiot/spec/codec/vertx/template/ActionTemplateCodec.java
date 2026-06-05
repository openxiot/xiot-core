package cn.geekcity.xiot.spec.codec.vertx.template;

import cn.geekcity.xiot.spec.codec.vertx.definition.DescriptionCodec;
import cn.geekcity.xiot.spec.codec.vertx.instance.ArgumentCodec;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.urn.ActionType;
import cn.geekcity.xiot.spec.instance.Argument;
import cn.geekcity.xiot.spec.template.ActionTemplate;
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
public final class ActionTemplateCodec {

    private ActionTemplateCodec() {
    }

    public static List<ActionTemplate> decode(JsonArray array) {
        List<ActionTemplate> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof JsonObject) {
                    list.add(decode((JsonObject)o));
                }
            }
        }

        return list;
    }

    public static JsonArray encode(Collection<ActionTemplate> templates) {
        return new JsonArray(templates.stream().map(ActionTemplateCodec::encode).collect(Collectors.toList()));
    }

    public static ActionTemplate decode(JsonObject o) {
        boolean required = o.getBoolean(Spec.X_REQUIRED, false);
        int iid = o.getInteger(Spec.IID, 0);
        ActionType type = ActionType.parse(o.getString(Spec.TYPE));
        Map<String, String> description = DescriptionCodec.decode(o.getValue(Spec.DESCRIPTION));
        List<Argument> in = ArgumentCodec.decode(o.getJsonArray(Spec.IN, null));
        List<Argument> out = ArgumentCodec.decode(o.getJsonArray(Spec.OUT, null));
        return new ActionTemplate(required, iid, type, description, in, out);
    }

    public static JsonObject encode(ActionTemplate template) {
        JsonObject o = new JsonObject()
                .put(Spec.X_REQUIRED, template.required())
                .put(Spec.IID, template.iid())
                .put(Spec.TYPE, template.type().toString())
                .put(Spec.DESCRIPTION, DescriptionCodec.encode(template.description()));

        if (template.in().size() > 0) {
            o.put(Spec.IN, ArgumentCodec.encode(template.in().values()));
        }

        if (template.out().size() > 0) {
            o.put(Spec.OUT, ArgumentCodec.encode(template.out().values()));
        }

        return o;
    }
}
