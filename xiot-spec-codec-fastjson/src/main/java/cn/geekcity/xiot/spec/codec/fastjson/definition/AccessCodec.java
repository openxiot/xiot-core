package cn.geekcity.xiot.spec.codec.fastjson.definition;

import com.alibaba.fastjson.JSONArray;
import cn.geekcity.xiot.spec.definition.property.Access;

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

        for (Object o : array) {
            if (o instanceof String) {
                accessList.add((String) o);
            }
        }

        return Access.valueOf(accessList);
    }
}