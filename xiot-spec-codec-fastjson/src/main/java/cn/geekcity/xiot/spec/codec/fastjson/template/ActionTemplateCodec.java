package cn.geekcity.xiot.spec.codec.fastjson.template;

import cn.geekcity.xiot.spec.codec.fastjson.definition.DescriptionCodec;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.instance.ArgumentCodec;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.urn.ActionType;
import cn.geekcity.xiot.spec.instance.Argument;
import cn.geekcity.xiot.spec.template.ActionTemplate;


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

    public static JSONArray encode(Collection<ActionTemplate> templates) {
        JSONArray list = new JSONArray();

        for (ActionTemplate template : templates) {
            list.add(ActionTemplateCodec.encode(template));
        }

        return new JSONArray(list);
    }

    public static ActionTemplate decode(JSONObject o) {
        boolean required = FastJsonUtil.getBooleanWithDefault(o, Spec.X_REQUIRED, false);
        int iid = FastJsonUtil.getIntWithDefault(o, Spec.IID, 0);
        ActionType type = ActionType.parse(o.getString(Spec.TYPE));
        Map<String, String> description = DescriptionCodec.decode(o.get(Spec.DESCRIPTION));
        List<Argument> in = ArgumentCodec.decode(o.getJSONArray(Spec.IN));
        List<Argument> out = ArgumentCodec.decode(o.getJSONArray(Spec.OUT));
        return new ActionTemplate(required, iid, type, description, in, out);
    }

    public static JSONObject encode(ActionTemplate template) {
        JSONObject o = new JSONObject()
                .fluentPut(Spec.X_REQUIRED, template.required())
                .fluentPut(Spec.IID, template.iid())
                .fluentPut(Spec.TYPE, template.type().toString())
                .fluentPut(Spec.DESCRIPTION, DescriptionCodec.encode(template.description()));

        if (template.in().size() > 0) {
            o.put(Spec.IN, ArgumentCodec.encode(template.in().values()));
        }

        if (template.out().size() > 0) {
            o.put(Spec.OUT, ArgumentCodec.encode(template.out().values()));
        }

        return o;
    }
}
