package cn.geekcity.xiot.spec.codec.generic.definition;

import cn.geekcity.xiot.spec.definition.property.Access;
import org.json.JSONArray;

import java.util.ArrayList;
import java.util.List;

/**
 * @author ouyang
 */
public final class AccessCodec {

    private AccessCodec() {

    }

    public static Access decode(JSONArray array) {
        List<String> accessList = new ArrayList<>();

        for (int i = 0; i < array.length(); ++i) {
            Object o = array.get(i);
            if (o instanceof String) {
                accessList.add((String)o);
            }
        }

        return Access.valueOf(accessList);
    }
}