package cn.geekcity.xiot.spec.codec.generic.template;

import cn.geekcity.xiot.spec.codec.generic.definition.DescriptionCodec;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.urn.DeviceType;
import cn.geekcity.xiot.spec.lifecycle.Lifecycle;
import cn.geekcity.xiot.spec.template.DeviceTemplate;
import cn.geekcity.xiot.spec.template.ServiceTemplate;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * @author ouyang
 */
public final class DeviceTemplateCodec {

    private DeviceTemplateCodec() {
    }

    public static List<DeviceTemplate> decode(JSONArray array) {
        List<DeviceTemplate> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof JSONObject) {
                    list.add(decode((JSONObject)o));
                }
            }
        }

        return list;
    }

    public static JSONArray encode(Collection<DeviceTemplate> templates) {
        List<JSONObject> list = new ArrayList<>();

        for (DeviceTemplate template : templates) {
            list.add(DeviceTemplateCodec.encode(template));
        }

        return new JSONArray(list);
    }

    public static DeviceTemplate decode(JSONObject o) {
        Lifecycle lifecycle = Lifecycle.fromString(o.optString(Spec.LIFECYCLE, ""));
        DeviceType type = DeviceType.parse(o.getString(Spec.TYPE));
        Map<String, String> description = DescriptionCodec.decode(o.get(Spec.DESCRIPTION));
        List<ServiceTemplate> services = ServiceTemplateCodec.decode(o.optJSONArray(Spec.SERVICES));
        DeviceTemplate template = new DeviceTemplate(type, description, services);
        template.lifecycle(lifecycle);
        return template;
    }

    public static JSONObject encode(DeviceTemplate template) {
        JSONObject o = new JSONObject()
                .put(Spec.TYPE, template.type().toString())
                .put(Spec.DESCRIPTION, DescriptionCodec.encode(template.description()))
                .put(Spec.SERVICES, ServiceTemplateCodec.encode(template.services().values()));

        if (template.lifecycle() != Lifecycle.UNDEFINED) {
            o.put(Spec.LIFECYCLE, template.lifecycle().toString());
        }

        return o;
    }
}
