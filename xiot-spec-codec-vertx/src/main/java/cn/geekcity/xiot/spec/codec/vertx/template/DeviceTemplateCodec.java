package cn.geekcity.xiot.spec.codec.vertx.template;

import cn.geekcity.xiot.spec.codec.vertx.definition.DescriptionCodec;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.urn.DeviceType;
import cn.geekcity.xiot.spec.template.DeviceTemplate;
import cn.geekcity.xiot.spec.template.ServiceTemplate;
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
public final class DeviceTemplateCodec {

    private DeviceTemplateCodec() {
    }

    public static List<DeviceTemplate> decode(JsonArray array) {
        List<DeviceTemplate> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof JsonObject) {
                    list.add(decode((JsonObject)o));
                }
            }
        }

        return list;
    }

    public static JsonArray encode(Collection<DeviceTemplate> templates) {
        return new JsonArray(templates.stream().map(DeviceTemplateCodec::encode).collect(Collectors.toList()));
    }

    public static DeviceTemplate decode(JsonObject o) {
        DeviceType type = DeviceType.parse(o.getString(Spec.TYPE));
        Map<String, String> description = DescriptionCodec.decode(o.getValue(Spec.DESCRIPTION));
        List<ServiceTemplate> services = ServiceTemplateCodec.decode(o.getJsonArray(Spec.SERVICES, new JsonArray()));
        return new DeviceTemplate(type, description, services);
    }

    public static JsonObject encode(DeviceTemplate template) {
        return new JsonObject()
                .put(Spec.TYPE, template.type().toString())
                .put(Spec.DESCRIPTION, DescriptionCodec.encode(template.description()))
                .put(Spec.SERVICES, ServiceTemplateCodec.encode(template.services().values()));
    }
}
