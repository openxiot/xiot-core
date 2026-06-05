package cn.geekcity.xiot.spec.codec.fastjson.template;

import cn.geekcity.xiot.spec.codec.fastjson.definition.DescriptionCodec;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.urn.DeviceType;
import cn.geekcity.xiot.spec.template.DeviceTemplate;
import cn.geekcity.xiot.spec.template.ServiceTemplate;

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

    public static JSONArray encode(Collection<DeviceTemplate> templates) {
        JSONArray list = new JSONArray();

        for (DeviceTemplate template : templates) {
            list.add(DeviceTemplateCodec.encode(template));
        }

        return new JSONArray(list);
    }

    public static DeviceTemplate decode(JSONObject o) {
        DeviceType type = DeviceType.parse(o.getString(Spec.TYPE));
        Map<String, String> description = DescriptionCodec.decode(o.get(Spec.DESCRIPTION));
        List<ServiceTemplate> services = ServiceTemplateCodec.decode(o.getJSONArray(Spec.SERVICES));
        return new DeviceTemplate(type, description, services);
    }

    public static JSONObject encode(DeviceTemplate template) {
        return new JSONObject()
                .fluentPut(Spec.TYPE, template.type().toString())
                .fluentPut(Spec.DESCRIPTION, DescriptionCodec.encode(template.description()))
                .fluentPut(Spec.SERVICES, ServiceTemplateCodec.encode(template.services().values()));
    }
}
