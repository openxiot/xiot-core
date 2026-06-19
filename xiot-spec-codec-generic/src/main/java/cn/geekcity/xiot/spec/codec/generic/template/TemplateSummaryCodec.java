package cn.geekcity.xiot.spec.codec.generic.template;

import cn.geekcity.xiot.spec.codec.generic.definition.DescriptionCodec;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.urn.DeviceType;
import cn.geekcity.xiot.spec.lifecycle.Lifecycle;
import cn.geekcity.xiot.spec.template.TemplateSummary;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * @author ouyang
 */
public final class TemplateSummaryCodec {

    private TemplateSummaryCodec() {
    }

    public static List<TemplateSummary> decode(JSONArray array) {
        List<TemplateSummary> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof JSONObject) {
                    list.add(decode((JSONObject)o));
                }
            }
        }

        return list;
    }

    public static JSONArray encode(Collection<TemplateSummary> templates) {
        List<JSONObject> list = new ArrayList<>();

        for (TemplateSummary template : templates) {
            list.add(TemplateSummaryCodec.encode(template));
        }

        return new JSONArray(list);
    }

    public static TemplateSummary decode(JSONObject o) {
        Lifecycle lifecycle = Lifecycle.of(o.optString(Spec.LIFECYCLE, ""));
        DeviceType type = DeviceType.parse(o.getString(Spec.TYPE));
        Map<String, String> description = DescriptionCodec.decode(o.get(Spec.DESCRIPTION));
        TemplateSummary template = new TemplateSummary(type, description);
        template.lifecycle(lifecycle);
        return template;
    }

    public static JSONObject encode(TemplateSummary template) {
        JSONObject o = new JSONObject()
                .put(Spec.TYPE, template.type().toString())
                .put(Spec.DESCRIPTION, DescriptionCodec.encode(template.description()));

        if (template.lifecycle() != Lifecycle.UNDEFINED) {
            o.put(Spec.LIFECYCLE, template.lifecycle().toString());
        }

        return o;
    }
}
