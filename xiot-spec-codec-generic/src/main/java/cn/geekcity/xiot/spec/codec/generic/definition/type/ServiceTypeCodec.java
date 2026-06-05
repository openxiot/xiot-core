package cn.geekcity.xiot.spec.codec.generic.definition.type;

import cn.geekcity.xiot.spec.definition.urn.ServiceType;
import org.json.JSONArray;

import java.util.ArrayList;
import java.util.List;

/**
 * @author ouyang
 */
public final class ServiceTypeCodec {

    private ServiceTypeCodec() {

    }

    public static List<ServiceType> decode(JSONArray array) {
        List<ServiceType> types = new ArrayList<>();

        if (array == null) {
            return types;
        }

        for (Object o : array) {
            if (o instanceof String) {
                types.add(ServiceType.parse((String)o));
            }
        }

        return types;
    }

    public static JSONArray encode(List<ServiceType> list) {
        JSONArray array = new JSONArray();

        for (ServiceType type : list) {
            array.put(type.toString());
        }

        return array;
    }
}