package cn.geekcity.xiot.spec.codec.generic.template;

import cn.geekcity.xiot.spec.codec.generic.definition.DescriptionCodec;
import cn.geekcity.xiot.spec.codec.generic.instance.ArgumentCodec;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.urn.ActionType;
import cn.geekcity.xiot.spec.instance.Argument;
import cn.geekcity.xiot.spec.template.ActionTemplate;
import org.json.JSONArray;
import org.json.JSONObject;


import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * @author ouyang
 */
public final class ActionTemplateCodec {

    private ActionTemplateCodec() {
    }

    public static List<ActionTemplate> decode(JSONArray array) {
        List<ActionTemplate> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof JSONObject) {
                    list.add(decode((JSONObject)o));
                }
            }
        }

        return list;
    }

    public static JSONArray encode(Collection<ActionTemplate> templates) {
        List<JSONObject> list = new ArrayList<>();

        for (ActionTemplate template : templates) {
            list.add(ActionTemplateCodec.encode(template));
        }

        return new JSONArray(list);
    }

    public static ActionTemplate decode(JSONObject o) {
        boolean required = o.optBoolean(Spec.X_REQUIRED, false);
        int iid = o.optInt(Spec.IID, 0);
        ActionType type = ActionType.parse(o.getString(Spec.TYPE));
        Map<String, String> description = DescriptionCodec.decode(o.get(Spec.DESCRIPTION));
        List<Argument> in = ArgumentCodec.decode(o.optJSONArray(Spec.IN));
        List<Argument> out = ArgumentCodec.decode(o.optJSONArray(Spec.OUT));
        return new ActionTemplate(required, iid, type, description, in, out);
    }

    public static JSONObject encode(ActionTemplate template) {
        JSONObject o = new JSONObject()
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
