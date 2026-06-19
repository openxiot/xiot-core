package cn.geekcity.xiot.spec.codec.vertx.template;

import cn.geekcity.xiot.spec.codec.vertx.definition.DescriptionCodec;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.urn.DeviceType;
import cn.geekcity.xiot.spec.lifecycle.Lifecycle;
import cn.geekcity.xiot.spec.template.TemplateSummary;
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
public final class TemplateSummaryCodec {

    private TemplateSummaryCodec() {
    }

    public static List<TemplateSummary> decode(JsonArray array) {
        List<TemplateSummary> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof JsonObject) {
                    list.add(decode((JsonObject)o));
                }
            }
        }

        return list;
    }

    public static JsonArray encode(Collection<TemplateSummary> templates) {
        return new JsonArray(templates.stream().map(TemplateSummaryCodec::encode).collect(Collectors.toList()));
    }

    public static TemplateSummary decode(JsonObject o) {
        Lifecycle lifecycle = Lifecycle.of(o.getString(Spec.LIFECYCLE, ""));
        DeviceType type = DeviceType.parse(o.getString(Spec.TYPE));
        Map<String, String> description = DescriptionCodec.decode(o.getValue(Spec.DESCRIPTION));

        TemplateSummary template = new TemplateSummary(type, description);
        template.lifecycle(lifecycle);

        return template;
    }

    public static JsonObject encode(TemplateSummary template) {
        JsonObject o = new JsonObject()
                .put(Spec.TYPE, template.type().toString())
                .put(Spec.DESCRIPTION, DescriptionCodec.encode(template.description()));

        if (template.lifecycle() != Lifecycle.UNDEFINED) {
            o.put(Spec.LIFECYCLE, template.lifecycle().toString());
        }

        return o;
    }
}
