package cn.geekcity.xiot.spec.codec.fastjson.definition.type;

import com.alibaba.fastjson.JSONArray;
import cn.geekcity.xiot.spec.definition.urn.ServiceType;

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
            array.add(type.toString());
        }

        return array;
    }
}